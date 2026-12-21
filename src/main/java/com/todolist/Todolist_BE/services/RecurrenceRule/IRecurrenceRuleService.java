package com.todolist.Todolist_BE.services.RecurrenceRule;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.todolist.Todolist_BE.requests.RecurrenceRuleRequest;
import com.todolist.Todolist_BE.responses.RecurrenceRuleResponse;

public interface IRecurrenceRuleService {
    List<RecurrenceRuleResponse> listRule(UUID userId);
    RecurrenceRuleResponse getRuleDetail(UUID userId, UUID id);
    RecurrenceRuleResponse createRule(UUID userId, RecurrenceRuleRequest request);
    RecurrenceRuleResponse updateRule(UUID userId, UUID id, RecurrenceRuleRequest request);
    RecurrenceRuleResponse setActive(UUID userId, UUID id, boolean active);
    boolean deleteRule(UUID userId, UUID id);
    void generateRule(UUID ruleId, LocalDate horizon);
}
