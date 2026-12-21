package com.todolist.Todolist_BE.services.Plan;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.configurations.Components.ScheduleComponent;
import com.todolist.Todolist_BE.enums.PlanStatusEnum;
import com.todolist.Todolist_BE.exceptions.BadRequestException;
import com.todolist.Todolist_BE.exceptions.ConflictException;
import com.todolist.Todolist_BE.exceptions.ResourceNotFoundException;
import com.todolist.Todolist_BE.models.Plan;
import com.todolist.Todolist_BE.repositories.IPlanRepository;
import com.todolist.Todolist_BE.repositories.ITaskRepository;
import com.todolist.Todolist_BE.repositories.IUserRepository;
import com.todolist.Todolist_BE.requests.PlanRequest;
import com.todolist.Todolist_BE.responses.CarryOverResponse;
import com.todolist.Todolist_BE.responses.PlanResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanService implements IPlanService {
    
    private final IPlanRepository iPlanRepository;
    private final ITaskRepository iTaskRepository;
    private final IUserRepository iUserRepository;
    private final ScheduleComponent scheduleComponent;
    
    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> listPlan(UUID userId, PlanStatusEnum status) {
        List<Plan> plans = status == null
                ? iPlanRepository.findAllByUser(userId)
                : iPlanRepository.findAllByUserAndStatus(userId, status);
        Map<UUID, long[]> progress = progressOf(plans);
        LocalDate today = scheduleComponent.today();
        return plans.stream().map(p -> toResponse(p, progress, today)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponse geDetailPlan(UUID userId, UUID id) {
        Plan plan = iPlanRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kế hoạch"));
        return toResponse(plan, progressOf(List.of(plan)), scheduleComponent.today());
    }

    @Override
    @Transactional
    public PlanResponse createPlan(UUID userId, PlanRequest request) {
        if (request.getStartDate() != null && request.getTargetDate() != null && request.getTargetDate().isBefore(request.getTargetDate())) {
            throw new BadRequestException("Ngày dự kiến hoàn thành phải sau hoặc bằng ngày bắt đầu");
        }

        Plan plan = Plan.builder()
                .user(iUserRepository.getReferenceById(userId))
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .targetDate(request.getTargetDate())
                .status(request.getStatus() != null ? request.getStatus() : PlanStatusEnum.ACTIVE)
                .color(request.getColor())
                .build();
        iPlanRepository.save(plan);
        return PlanResponse.from(plan, 0, 0, scheduleComponent.today());
    }

    @Override
    @Transactional
    public PlanResponse updatePlan(UUID userId, UUID id, PlanRequest request) {
        Plan plan = iPlanRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kế hoạch"));

        if (request.getVersion() != null && !Objects.equals(request.getVersion(), plan.getVersion())) {
            throw new ConflictException("Kế hoạch đã được sửa ở nơi khác, hãy tải lại");
        }

        if (request.getStartDate() != null && request.getTargetDate() != null && request.getTargetDate().isBefore(request.getTargetDate())) {
            throw new BadRequestException("Ngày dự kiến hoàn thành phải sau hoặc bằng ngày bắt đầu");
        }

        plan.setTitle(request.getTitle().trim());
        plan.setDescription(request.getDescription());
        plan.setStartDate(request.getStartDate());
        plan.setTargetDate(request.getTargetDate());
        plan.setColor(request.getColor());
        if (request.getStatus() != null) {
            plan.setStatus(request.getStatus());
        }

        iPlanRepository.save(plan);
        return toResponse(plan, progressOf(List.of(plan)), scheduleComponent.today());
    }
    

    @Override
    @Transactional
    public PlanResponse changeStatus(UUID userId, UUID id, PlanStatusEnum status) {
        Plan plan = iPlanRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kế hoạch"));
        plan.setStatus(status);

        iPlanRepository.save(plan);

        return toResponse(plan, progressOf(List.of(plan)), scheduleComponent.today());
    }

    /** Xóa mềm kế hoạch (qua @SQLDelete). Các task của kế hoạch được giữ lại thành việc lẻ. */
    @Transactional
    public boolean delete(UUID userId, UUID id) {
        Plan plan = iPlanRepository.findByIdAndUserId(id, userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kế hoạch"));
        iTaskRepository.detachPlan(id);
        iPlanRepository.delete(plan);
        
        return true;
    }

    /** Chuyển các việc CHƯA xong sang kế hoạch khác (khi kế hoạch hết hạn mà còn việc dở). */
    @Override
    @Transactional
    public CarryOverResponse carryOver(UUID userId, UUID sourceId, UUID targetId) {
        if (sourceId.equals(targetId)) {
            throw new BadRequestException("Kế hoạch đích phải khác kế hoạch nguồn");
        }

        Plan source = iPlanRepository.findByIdAndUserId(sourceId, userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kế hoạch"));

        Plan target = iPlanRepository.findByIdAndUserId(targetId, userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kế hoạch"));

        int moved = iTaskRepository.moveUnfinished(source, target);

        return CarryOverResponse.builder().moved(moved).build();
    }
    

    /** planId -> [tổng, đã xong], một truy vấn cho cả danh sách. */
    private Map<UUID, long[]> progressOf(Collection<Plan> plans) {
        if (plans.isEmpty()) {
            return Map.of();
        }
        List<UUID> ids = plans.stream().map(Plan::getId).toList();
        Map<UUID, long[]> map = new HashMap<>();
        for (Object[] row : iTaskRepository.progressByPlanIds(ids)) {
            long total = ((Number) row[1]).longValue();
            long done = row[2] == null ? 0 : ((Number) row[2]).longValue();
            map.put((UUID) row[0], new long[] {total, done});
        }
        return map;
    }

    private PlanResponse toResponse(Plan plan, Map<UUID, long[]> progress, LocalDate today) {
        long[] p = progress.getOrDefault(plan.getId(), new long[] {0, 0});
        return PlanResponse.from(plan, p[0], p[1], today);
    }
}
