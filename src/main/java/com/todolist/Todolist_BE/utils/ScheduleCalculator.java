package com.todolist.Todolist_BE.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.exceptions.BadRequestException;

/**
 * Tính buổi và giờ nhắc từ (ngày, buổi, giờ). Không phụ thuộc Spring nên dễ kiểm thử.
 *
 * Quy tắc:
 *  - Có giờ: buổi được suy ra từ giờ (nếu người dùng gửi cả buổi thì phải khớp). Nhắc = giờ đó - leadMinutes.
 *  - Chỉ có buổi: nhắc = giờ bắt đầu buổi - leadMinutes.
 *  - Không có ngày thì không được có buổi hay giờ.
 */
public final class ScheduleCalculator {
    
    /** Mỗi giờ trong ngày thuộc đúng một buổi: trước 6h tính là sáng, từ 23h tính là tối. */
    public static TimeSlotEnum slotOf(LocalTime time) {
        int hour = time.getHour();
        for (TimeSlotEnum s : TimeSlotEnum.values()) {
            if (hour >= s.getStartHour() && hour < s.getEndHour()) {
                return s;
            }
        }
        return hour < TimeSlotEnum.MORNING.getStartHour() ? TimeSlotEnum.MORNING : TimeSlotEnum.EVENING;
    }

    /** Buổi thực sự dùng để lưu. Ném BadRequestException nếu dữ liệu mâu thuẫn. */
    public static TimeSlotEnum resolveSlot(LocalDate date, TimeSlotEnum slot, LocalTime time) {
        if (date == null) {
            if (slot != null || time != null) {
                throw new BadRequestException("Chọn buổi hoặc giờ thì phải chọn ngày");
            }
            return null;
        }
        if (time == null) {
            return slot;
        }
        TimeSlotEnum derived = slotOf(time);
        if (slot != null && slot != derived) {
            throw new BadRequestException(
                    "Giờ " + time + " thuộc buổi " + derived + ", không phải buổi " + slot);
        }
        return derived;
    }

    /** Thời điểm nhắc, hoặc null nếu chưa có ngày hoặc chưa có buổi/giờ. */
    public static Instant remindAt(LocalDate date, TimeSlotEnum slot, LocalTime time,
                                   ZoneId zone, int leadMinutes) {
        if (date == null) {
            return null;
        }
        LocalTime at = time != null ? time : (slot != null ? LocalTime.of(slot.getStartHour(), 0) : null);
        if (at == null) {
            return null;
        }
        return date.atTime(at).atZone(zone).toInstant().minus(leadMinutes, ChronoUnit.MINUTES);
    }
}
