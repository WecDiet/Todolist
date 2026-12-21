package com.todolist.Todolist_BE.services.RecurrenceRule;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.configurations.Components.ScheduleComponent;
import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.exceptions.BadRequestException;
import com.todolist.Todolist_BE.exceptions.ResourceNotFoundException;
import com.todolist.Todolist_BE.models.Category;
import com.todolist.Todolist_BE.models.RecurrenceRule;
import com.todolist.Todolist_BE.models.Task;
import com.todolist.Todolist_BE.repositories.ICategoryRepository;
import com.todolist.Todolist_BE.repositories.IRecurrenceRuleRepository;
import com.todolist.Todolist_BE.repositories.ITaskRepository;
import com.todolist.Todolist_BE.repositories.IUserRepository;
import com.todolist.Todolist_BE.requests.RecurrenceRuleRequest;
import com.todolist.Todolist_BE.responses.RecurrenceRuleResponse;
import com.todolist.Todolist_BE.utils.RecurrenceRuleMatcher;
import com.todolist.Todolist_BE.utils.ScheduleCalculator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecurrenceRuleService implements IRecurrenceRuleService {

    private final IRecurrenceRuleRepository iRecurrenceRuleRepository;
    private final ITaskRepository iTaskRepository;
    private final ICategoryRepository iCategoryRepository;
    private final IUserRepository iUserRepository;
    private final ScheduleComponent scheduleComponent;

    @Value("${app.recurrence.horizon-days:14}")
    private int horizonDays;
    
    public LocalDate horizon() {
        return scheduleComponent.today().plusDays(horizonDays);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecurrenceRuleResponse> listRule(UUID userId) {
        return iRecurrenceRuleRepository.findAllByUser(userId).stream()
                .map(RecurrenceRuleResponse::from).toList();
    }

    @Override
    public RecurrenceRuleResponse getRuleDetail(UUID userId, UUID id) {
        RecurrenceRule recurrenceRule = iRecurrenceRuleRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy quy tắc lặp"));

        return RecurrenceRuleResponse.from(recurrenceRule);
    }

    @Override
    @Transactional
    public RecurrenceRuleResponse createRule(UUID userId, RecurrenceRuleRequest request) {
        validate(request);

        TimeSlotEnum slotOf = ScheduleCalculator.resolveSlot(request.getStartDate(), request.getTimeSlot(), request.getScheduledTime());

        Category category = request.getCategoryId() == null ? null
                : iCategoryRepository.findByIdAndUserId(request.getCategoryId(), userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

        RecurrenceRule rule = RecurrenceRule.builder()
                .user(iUserRepository.getReferenceById(userId))
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : PriorityEnum.MEDIUM)
                .category(category)
                .timeSlot(slotOf)
                .scheduledTime(request.getScheduledTime())
                .frequency(request.getFrequency())
                .intervalValue(request.getIntervalValue() != null ? request.getIntervalValue() : 1)
                .daysOfWeek(request.getDaysOfWeek() == null ? new HashSet<>() : new HashSet<>(request.getDaysOfWeek()))
                .dayOfMonth(request.getDayOfMonth())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .active(request.getActive() == null || request.getActive())
                .build();
        iRecurrenceRuleRepository.save(rule);
        if (rule.isActive()) {
            doGenerate(rule, horizon()); // sinh ngay để người dùng thấy kết quả liền
        }

        return RecurrenceRuleResponse.from(rule);
    }

    /**
     * Sửa "từ nay về sau": cập nhật rule, xóa các lần lặp tương lai chưa làm rồi sinh lại theo rule mới.
     * Các lần đã qua, đã làm, hoặc người dùng đã xóa tay đều được giữ nguyên.
     */
    @Override
    @Transactional
    public RecurrenceRuleResponse updateRule(UUID userId, UUID id, RecurrenceRuleRequest request) {
        validate(request);

        RecurrenceRule recurrenceRule = iRecurrenceRuleRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy quy tắc lặp"));

        TimeSlotEnum slotOf = ScheduleCalculator.resolveSlot(request.getStartDate(), request.getTimeSlot(), request.getScheduledTime());

        Category category = request.getCategoryId() == null ? null
                : iCategoryRepository.findByIdAndUserId(request.getCategoryId(), userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));   

        recurrenceRule.setTitle(request.getTitle().trim());
        recurrenceRule.setDescription(request.getDescription());

        if (request.getPriority() != null) {
            recurrenceRule.setPriority(request.getPriority());
        }

        recurrenceRule.setCategory(category);
        recurrenceRule.setTimeSlot(slotOf);
        recurrenceRule.setScheduledTime(request.getScheduledTime());
        recurrenceRule.setFrequency(request.getFrequency());
        recurrenceRule.setIntervalValue(request.getIntervalValue() != null ? request.getIntervalValue() : 1);
        recurrenceRule.getDaysOfWeek().clear();

        if (request.getDaysOfWeek() != null) {
            recurrenceRule.getDaysOfWeek().addAll(request.getDaysOfWeek());
        }

        recurrenceRule.setDayOfMonth(request.getDayOfMonth());
        recurrenceRule.setStartDate(request.getStartDate());
        recurrenceRule.setEndDate(request.getEndDate());

        if (request.getActive() != null) {
            recurrenceRule.setActive(request.getActive());
        }

        LocalDate today = scheduleComponent.today();
        iTaskRepository.purgeFutureSubtasks(recurrenceRule.getId(), today);
        iTaskRepository.purgeFutureTags(recurrenceRule.getId(), today);
        iTaskRepository.purgeFutureTasks(recurrenceRule.getId(), today);
        recurrenceRule.setGeneratedUntil(null);

        if (recurrenceRule.isActive()) {
            doGenerate(recurrenceRule, horizon());
        }

        return RecurrenceRuleResponse.from(recurrenceRule);
    }

    /** Tạm dừng: bỏ các lần lặp tương lai chưa làm. Bật lại: sinh lại. */
    @Override
    @Transactional
    public RecurrenceRuleResponse setActive(UUID userId, UUID id, boolean active) {
        RecurrenceRule recurrenceRule = iRecurrenceRuleRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy quy tắc lặp"));

        if (recurrenceRule.isActive() == active) {
            return RecurrenceRuleResponse.from(recurrenceRule);
        }
        recurrenceRule.setActive(active);

        LocalDate today = scheduleComponent.today();
        iTaskRepository.purgeFutureSubtasks(recurrenceRule.getId(), today);
        iTaskRepository.purgeFutureTags(recurrenceRule.getId(), today);
        iTaskRepository.purgeFutureTasks(recurrenceRule.getId(), today);

        recurrenceRule.setGeneratedUntil(null);
        if (active) {
            doGenerate(recurrenceRule, horizon());
        }
        return RecurrenceRuleResponse.from(recurrenceRule);
    }

    /** Xóa rule: bỏ các lần lặp tương lai chưa làm, các task cũ giữ lại làm lịch sử (thành việc thường). */
    @Override
    @Transactional
    public boolean deleteRule(UUID userId, UUID id) {
        RecurrenceRule recurrenceRule = iRecurrenceRuleRepository.findByIdAndUserId(id, userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy quy tắc lặp"));
        
        LocalDate today = scheduleComponent.today();
        iTaskRepository.purgeFutureSubtasks(recurrenceRule.getId(), today);
        iTaskRepository.purgeFutureTags(recurrenceRule.getId(), today);
        iTaskRepository.purgeFutureTasks(recurrenceRule.getId(), today);

        iTaskRepository.detachRule(id);
        iRecurrenceRuleRepository.delete(recurrenceRule);

        return true;
    }

    /** Dùng cho job hằng đêm. Mỗi rule một transaction riêng. */
    @Override
    @Transactional
    public void generateRule(UUID ruleId, LocalDate horizon) {
        iRecurrenceRuleRepository.findById(ruleId).ifPresent(rule -> {
            if (rule.isActive()) {
                doGenerate(rule, horizon);
            }
        });
    }


    private void doGenerate(RecurrenceRule rule, LocalDate horizon) {
        LocalDate from = max(rule.getStartDate(), scheduleComponent.today());   // không sinh việc cho quá khứ
        if (rule.getGeneratedUntil() != null) {
            from = max(from, rule.getGeneratedUntil().plusDays(1));
        }
        LocalDate to = rule.getEndDate() != null && rule.getEndDate().isBefore(horizon)
                ? rule.getEndDate() : horizon;
        if (from.isAfter(to)) {
            return;
        }

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (!RecurrenceRuleMatcher.matches(rule, d)) {
                continue;
            }
            // đã có (kể cả bản người dùng xóa mềm) thì bỏ qua: chạy lại không sinh trùng
            if (iTaskRepository.countOccurrences(rule.getId(), d) > 0) {
                continue;
            }
            Task task = Task.builder()
                    .user(rule.getUser())
                    .category(rule.getCategory())
                    .title(rule.getTitle())
                    .description(rule.getDescription())
                    .priority(rule.getPriority())
                    .recurrenceRule(rule)
                    .build();
            scheduleComponent.apply(task, d, rule.getTimeSlot(), rule.getScheduledTime());
            iTaskRepository.save(task);
        }
        rule.setGeneratedUntil(to);
    }

    private void validate(RecurrenceRuleRequest req) {
        if (req.getEndDate() != null && req.getEndDate().isBefore(req.getStartDate())) {
            throw new BadRequestException("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu");
        }
    }
    
    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? b : a;
    }
}
