package com.todolist.Todolist_BE.configurations.Jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.todolist.Todolist_BE.services.Reminder.IReminderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderJob {

    private final IReminderService iReminderService;

    /** Mỗi phút quét các task đến giờ nhắc. */
    @Scheduled(fixedDelay = 60_000)
    public void run() {
        try {
            int n = iReminderService.dispatchDue();
            if (n > 0) {
                log.info("Đã tạo {} thông báo nhắc việc", n);
            }
        } catch (Exception e) {
            log.error("Job nhắc việc lỗi", e);
        }
    }
}
