package com.todolist.Todolist_BE.services.Plan;

import java.util.List;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.PlanStatusEnum;
import com.todolist.Todolist_BE.requests.PlanRequest;
import com.todolist.Todolist_BE.responses.CarryOverResponse;
import com.todolist.Todolist_BE.responses.PlanResponse;

public interface IPlanService {
    List<PlanResponse> listPlan(UUID userId, PlanStatusEnum status);
    PlanResponse geDetailPlan(UUID userId, UUID id);
    PlanResponse createPlan(UUID userId, PlanRequest request);
    PlanResponse updatePlan(UUID userId, UUID id, PlanRequest request);
    PlanResponse changeStatus(UUID userId, UUID id, PlanStatusEnum status);
    boolean delete(UUID userId, UUID id);
    CarryOverResponse carryOver(UUID userId, UUID sourceId, UUID targetId);
}
