package com.todolist.Todolist_BE.configurations.Jobs;

import java.time.LocalDate;
import java.time.ZonedDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.todolist.Todolist_BE.configurations.Components.ScheduleComponent;
import com.todolist.Todolist_BE.models.User;
import com.todolist.Todolist_BE.repositories.IUserRepository;
import com.todolist.Todolist_BE.services.Daily.DailyService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Chạy mỗi giờ (phút thứ 5):
 *  - tính lại HÔM NAY cho từng user, nên số liệu trong ngày trễ tối đa 1 giờ;
 *  - khi giờ địa phương là 0h hoặc 1h thì tính lại HÔM QUA để chốt số cuối ngày
 *    (hai khung giờ để lỡ một lần chạy vẫn còn lần dự phòng).
 * Ghi là upsert đặt giá trị nên chạy trùng chỉ tốn công, không sai số.
 * User chưa có múi giờ riêng nên mọi người dùng chung app.default-zone.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DailyJob {
    private static final int PAGE_SIZE = 200;

    private final IUserRepository iUserRepository;
    private final DailyService dailyService;
    private final ScheduleComponent schedule;

    @Scheduled(cron = "0 5 * * * *", zone = "${app.default-zone:Asia/Ho_Chi_Minh}")
    public void run() {
        ZonedDateTime now = ZonedDateTime.now(schedule.zone());
        LocalDate today = now.toLocalDate();
        boolean closeYesterday = now.getHour() <= 1;

        int page = 0;
        Page<User> users;
        do {
            users = iUserRepository.findAll(PageRequest.of(page++, PAGE_SIZE, Sort.by("id")));
            for (User user : users) {
                try {
                    dailyService.refreshDaily(user.getId(), today);
                    if (closeYesterday) {
                        dailyService.refreshDaily(user.getId(), today.minusDays(1));
                    }
                } catch (Exception e) {
                    // một user lỗi không được làm hỏng cả lượt chạy
                    log.error("Không cập nhật được thống kê cho user {}", user.getId(), e);
                }
            }
        } while (users.hasNext());
    }
}
