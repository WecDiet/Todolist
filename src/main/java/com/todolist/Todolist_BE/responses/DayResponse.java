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

/** Một ngày: 4 buổi (luôn đủ key, có thể rỗng) và các việc xếp vào ngày nhưng chưa chọn buổi. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DayResponse {

    private LocalDate date;
    private Map<TimeSlotEnum, List<TaskResponse>> slots;
    private List<TaskResponse> anytime;
}
