package com.todolist.Todolist_BE.configurations.Jobs;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.todolist.Todolist_BE.repositories.IRecurrenceRuleRepository;
import com.todolist.Todolist_BE.services.RecurrenceRule.IRecurrenceRuleService;
import com.todolist.Todolist_BE.services.RecurrenceRule.RecurrenceRuleService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecurrenceJob {
    private final IRecurrenceRuleRepository iRecurrenceRuleRepository;
    private final RecurrenceRuleService service;

    /** 1h sáng mỗi ngày: sinh thêm việc lặp để cửa sổ luôn đủ 14 ngày tới. */
    @Scheduled(cron = "0 0 1 * * *", zone = "${app.default-zone:Asia/Ho_Chi_Minh}")
    public void run() {
        LocalDate horizon = service.horizon();
        for (UUID id : iRecurrenceRuleRepository.findIdsToGenerate(horizon)) {
            try {
                service.generateRule(id, horizon); // mỗi rule một transaction: một rule lỗi không kéo theo rule khác
            } catch (Exception e) {
                log.error("Không sinh được việc lặp cho rule {}", id, e);
            }
        }
    }
}
