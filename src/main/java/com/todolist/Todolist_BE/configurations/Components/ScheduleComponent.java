package com.todolist.Todolist_BE.configurations.Components;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.models.Task;
import com.todolist.Todolist_BE.utils.ScheduleCalculator;


/**
 * Xếp task vào (ngày, buổi, giờ) và tính sẵn giờ nhắc.
 * User chưa có cột timezone nên dùng một múi giờ mặc định trong cấu hình (app.default-zone).
 */
@Component
public class ScheduleComponent {
    
    private final ZoneId zone;
    private final int leadMinutes;

    public ScheduleComponent(@Value("${app.default-zone:Asia/Ho_Chi_Minh}") String zone,
                          @Value("${app.reminder.lead-minutes:15}") int leadMinutes) {
        this.zone = ZoneId.of(zone);
        this.leadMinutes = leadMinutes;
    }

    public ZoneId zone() {
        return zone;
    }

    public LocalDate today() {
        return LocalDate.now(zone);
    }

    /**
     * @param time giờ cụ thể (có thể null). Có giờ thì buổi tự suy ra từ giờ.
     * @return true nếu ngày, buổi hoặc giờ thật sự đổi (khi đó giờ nhắc được tính lại).
     *         Chỉ kéo đổi thứ tự trong cùng một ô thì trả false và không động tới giờ nhắc.
     */
    public boolean apply(Task task, LocalDate date, TimeSlotEnum slot, LocalTime time) {
        TimeSlotEnum effectiveSlot = ScheduleCalculator.resolveSlot(date, slot, time);

        boolean moved = !Objects.equals(task.getScheduledDate(), date)
                || task.getTimeSlot() != effectiveSlot
                || !Objects.equals(task.getScheduledTime(), time);

        task.setScheduledDate(date);
        task.setTimeSlot(effectiveSlot);
        task.setScheduledTime(time);
        if (!moved) {
            return false;
        }

        Instant remindAt = ScheduleCalculator.remindAt(date, effectiveSlot, time, zone, leadMinutes);
        task.setRemindAt(remindAt);
        // xếp vào thời điểm đã qua thì không nhắc ngay lập tức
        task.setReminded(remindAt != null && remindAt.isBefore(Instant.now()));
        return true;
    }
}
