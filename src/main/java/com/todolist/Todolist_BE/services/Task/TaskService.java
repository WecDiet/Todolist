package com.todolist.Todolist_BE.services.Task;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.configurations.Components.ScheduleComponent;
import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TaskEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.exceptions.ConflictException;
import com.todolist.Todolist_BE.exceptions.ResourceNotFoundException;
import com.todolist.Todolist_BE.models.Tag;
import com.todolist.Todolist_BE.models.Task;
import com.todolist.Todolist_BE.repositories.ICategoryRepository;
import com.todolist.Todolist_BE.repositories.IPlanRepository;
import com.todolist.Todolist_BE.repositories.ITagRepository;
import com.todolist.Todolist_BE.repositories.ITaskRepository;
import com.todolist.Todolist_BE.repositories.IUserRepository;
import com.todolist.Todolist_BE.repositories.Specifications.TaskSpecification;
import com.todolist.Todolist_BE.requests.ScheduleRequest;
import com.todolist.Todolist_BE.requests.TaskFilter;
import com.todolist.Todolist_BE.requests.TaskRequest;
import com.todolist.Todolist_BE.responses.DayResponse;
import com.todolist.Todolist_BE.responses.PageResponse;
import com.todolist.Todolist_BE.responses.TaskResponse;
import com.todolist.Todolist_BE.responses.WeekResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TaskService implements ITaskService {
    
    /** Trong một ô: việc có giờ xếp trước (theo giờ), rồi tới việc không giờ (theo thứ tự kéo thả). */
    private static final Comparator<Task> CELL_ORDER = Comparator
            .comparing(Task::getScheduledTime, Comparator.nullsLast(Comparator.<LocalTime>naturalOrder()))
            .thenComparing(Task::getPosition, Comparator.nullsLast(Comparator.<Double>naturalOrder()))
            .thenComparing(Task::getCreatedAt, Comparator.nullsLast(Comparator.<Instant>naturalOrder()));


    private final ITaskRepository iTaskRepository;
    private final ICategoryRepository iCategoryRepository;
    private final IPlanRepository iPlanRepository;
    private final ITagRepository iTagRepository;
    private final IUserRepository iUserRepository;
    private final ScheduleComponent scheduleComponent;


    @Override
    @Transactional(readOnly = true)
    public TaskResponse getDetailTask(UUID userId, UUID id) {
        Task task = iTaskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc"));
        
        return TaskResponse.from(task, Instant.now(), scheduleComponent.today());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> searchTask(UUID userId, TaskFilter filter, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<Task> result = iTaskRepository.findAll(TaskSpecification.build(userId, filter), pageable);
        Instant now = Instant.now();
        LocalDate today = scheduleComponent.today();
        return PageResponse.from(result.map(t -> TaskResponse.from(t, now, today)));
    }

    /** Lưới 7 ngày x 4 buổi. Dựng sẵn ô rỗng nên frontend luôn nhận đủ khung. */
    @Override
    @Transactional(readOnly = true)
    public WeekResponse weekTask(UUID userId, LocalDate anyDayInWeek) {
        LocalDate today = scheduleComponent.today();
        LocalDate base = anyDayInWeek != null ? anyDayInWeek : today;
        LocalDate monday = base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);
        Instant now = Instant.now();

        Map<LocalDate, List<Task>> byDay = iTaskRepository.findWeek(userId, monday, sunday).stream()
                .collect(Collectors.groupingBy(Task::getScheduledDate));

        List<DayResponse> days = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            Map<TimeSlotEnum, List<TaskResponse>> slots = new EnumMap<>(TimeSlotEnum.class);
            for (TimeSlotEnum s : TimeSlotEnum.values()) {
                slots.put(s, new ArrayList<>());
            }
            List<TaskResponse> anytime = new ArrayList<>();

            for (Task t : byDay.getOrDefault(date, List.of()).stream().sorted(CELL_ORDER).toList()) {
                TaskResponse r = TaskResponse.from(t, now, today);
                if (t.getTimeSlot() == null) {
                    anytime.add(r);
                } else {
                    slots.get(t.getTimeSlot()).add(r);
                }
            }
            days.add(DayResponse.builder().date(date).slots(slots).anytime(anytime).build());
        }
        return WeekResponse.builder().weekStart(monday).weekEnd(sunday).days(days).build();
    }

    @Override
    @Transactional
    public TaskResponse createTask(UUID userId, TaskRequest request) {
        Task task = Task.builder()
                    .user(iUserRepository.getReferenceById(userId))
                    .title(request.getTitle().trim())
                    .description(request.getDescription())
                    .status(request.getStatus() != null ? request.getStatus() : TaskEnum.TODO)
                    .priority(request.getPriority() != null ? request.getPriority() : PriorityEnum.MEDIUM)
                    .dueDate(request.getDueDate())
                    .build();
        if (task.getStatus() == TaskEnum.DONE) {
            task.setCompletedAt(Instant.now());
        }
        applyRelations(task, userId, request);

        boolean moved = scheduleComponent.apply(task, request.getScheduledDate(), request.getTimeSlot(), request.getScheduledTime());
        if (moved && task.getScheduledDate() != null) {
            task.setPosition(nextPosition(userId, task.getScheduledDate(), task.getTimeSlot()));
        }

        return TaskResponse.from(iTaskRepository.save(task), Instant.now(), scheduleComponent.today());
    }


    @Override
    @Transactional
    public TaskResponse updateTask(UUID userId, UUID id, TaskRequest request) {
        Task task = iTaskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc"));

        if (request.getVersion() != null && !Objects.equals(request.getVersion(), task.getVersion())) {
            throw new ConflictException("Công việc đã được sửa ở nơi khác, hãy tải lại");
        }

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getStatus() != null) {
            applyStatus(task, request.getStatus());
        }
        applyRelations(task, userId, request);

        boolean moved = scheduleComponent.apply(task, request.getScheduledDate(), request.getTimeSlot(), request.getScheduledTime());
        if (task.getScheduledDate() == null) {
            task.setPosition(null);
        } else if (moved) {
            task.setPosition(nextPosition(userId, task.getScheduledDate(), task.getTimeSlot()));
        }

        return TaskResponse.from(iTaskRepository.save(task), Instant.now(), scheduleComponent.today());
    }

    @Override
    @Transactional
    public boolean deleteTask(UUID userId, UUID id) {
        iTaskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc"));

        iTaskRepository.softDelete(id, userId);

        return true;
    }

    @Override
    @Transactional
    public TaskResponse restoreTask(UUID userId, UUID id) {

        if (iTaskRepository.restore(id, userId) == 0) {
            throw new ResourceNotFoundException("Không có công việc nào đã xóa để khôi phục");
        }

        Task task = iTaskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc"));

        return TaskResponse.from(iTaskRepository.save(task), Instant.now(), scheduleComponent.today());
    }

    @Override
    @Transactional
    public TaskResponse changeStatus(UUID userId, UUID id, TaskEnum status) {
        Task task = iTaskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc"));
        applyStatus(task, status);

        return TaskResponse.from(iTaskRepository.save(task), Instant.now(), scheduleComponent.today());
    }

    /** Kéo thả: đổi ngày/buổi/thứ tự, hoặc bỏ lịch (scheduledDate = null) để về backlog. */
    @Override
    @Transactional
    public TaskResponse schedule(UUID userId, UUID id, ScheduleRequest request) {
        Task task = iTaskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc"));
        boolean moved = scheduleComponent.apply(task, request.getScheduledDate(), request.getTimeSlot(), request.getScheduledTime());

        if (task.getScheduledDate() == null) {
            task.setPosition(null);
        } else if (request.getPosition() != null) {
            task.setPosition(request.getPosition());
        } else if (moved || task.getPosition() == null) {
            task.setPosition(nextPosition(userId, task.getScheduledDate(), task.getTimeSlot()));
        }

        return TaskResponse.from(iTaskRepository.save(task), Instant.now(), scheduleComponent.today());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> backlogTask(UUID userId) {
        Instant now = Instant.now();
        LocalDate today = scheduleComponent.today();

        return iTaskRepository.findBacklog(userId).stream().map(t -> TaskResponse.from(t, now, today)).toList();
    }


    /** Kiểm tra danh mục, kế hoạch, thẻ có thuộc về user rồi mới gán. */
    private void applyRelations(Task task, UUID userId, TaskRequest req) {
        task.setCategory(req.getCategoryId() == null ? null
                : iCategoryRepository.findByIdAndUserId(req.getCategoryId(), userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục")));

        task.setPlan(req.getPlanId() == null ? null
                : iPlanRepository.findByIdAndUserId(req.getPlanId(), userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kế hoạch")));

        Set<UUID> tagIds = req.getTagIds() == null ? Set.of() : req.getTagIds();
        task.getTags().clear();
        if (!tagIds.isEmpty()) {
            List<Tag> tags = iTagRepository.findAllByIds(userId, tagIds);
            if (tags.size() != tagIds.size()) {
                throw new ResourceNotFoundException("Có thẻ không tồn tại");
            }
            task.getTags().addAll(tags);
        }
    }


    /** Thêm vào cuối ô (ngày, buổi). */
    private double nextPosition(UUID userId, LocalDate date, TimeSlotEnum slot) {
        Double max = slot == null
                ? iTaskRepository.maxPositionNoSlot(userId, date)
                : iTaskRepository.maxPosition(userId, date, slot);
        return (max == null ? 0 : max) + 1;
    }

    /** Thêm vào cuối ô (ngày, buổi). */
    private void applyStatus(Task task, TaskEnum status) {
        if (task.getStatus() == status) {
            return;
        }
        task.setStatus(status);
        task.setCompletedAt(status == TaskEnum.DONE ? Instant.now() : null);
    }

}
