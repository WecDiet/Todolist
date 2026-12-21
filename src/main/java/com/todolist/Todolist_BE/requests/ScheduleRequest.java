package com.todolist.Todolist_BE.requests;

import java.time.LocalDate;
import java.time.LocalTime;

import com.todolist.Todolist_BE.enums.TimeSlotEnum;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Kéo thả trên lưới tuần.
 * scheduledDate = null  -> đưa về backlog (bỏ lịch).
 * timeSlot = null       -> xếp vào "cả ngày" của scheduledDate (nếu cũng không có scheduledTime).
 * scheduledTime         -> giờ cụ thể (vd "09:00"); có giờ thì buổi tự suy ra. null = không có giờ cụ thể.
 * Lưu ý: đây là thay thế toàn bộ (ngày, buổi, giờ). Chỉ đổi thứ tự trong ô mà vẫn muốn giữ giờ thì phải gửi lại giờ hiện tại.
 * position = null       -> tự thêm vào cuối ô; có giá trị -> dùng làm thứ tự (trung bình hai task kề bên).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRequest {

    private LocalDate scheduledDate;
    private TimeSlotEnum timeSlot;
    private LocalTime scheduledTime;
    private Double position;
}
