package com.todolist.Todolist_BE.responses;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.todolist.Todolist_BE.enums.TimeSlotEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Thống kê một khoảng ngày: từng ngày + tổng hợp cho phần đầu dashboard. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStatsResponse {

    private LocalDate from;

    private LocalDate to;

    private List<DailyResponse> days;

    private int totalCreated;

    private int totalCompleted;

    private double averageCompletedPerDay;

    /** Số việc đang trễ hạn ở ngày cuối của khoảng (không cộng dồn các ngày). */
    private int overdueNow;

    private Map<String, Integer> completedByPriority;

    private Map<String, Integer> completedBySlot;
    
    /** Buổi hoàn thành được nhiều việc nhất, null nếu chưa hoàn thành việc nào. */
    private TimeSlotEnum bestSlot;
}
