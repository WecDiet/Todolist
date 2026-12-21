package com.todolist.Todolist_BE.requests;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.FrequencyEnum;
import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecurrenceRuleRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề tối đa 255 ký tự")
    private String title;

    private String description;
    private PriorityEnum priority;
    private UUID categoryId;
    private TimeSlotEnum timeSlot;

    /** Giờ cụ thể mỗi lần lặp, ví dụ "09:00" (tùy chọn). Có giờ thì buổi tự suy ra; gửi cả buổi thì phải khớp. */
    private LocalTime scheduledTime;

    @NotNull(message = "Thiếu tần suất")
    private FrequencyEnum frequency;

    @Min(value = 1, message = "Chu kỳ tối thiểu là 1")
    private Integer intervalValue;

    /** Cho WEEKLY: MONDAY...SUNDAY. Để trống = thứ của ngày bắt đầu. */
    private Set<DayOfWeek> daysOfWeek;

    @Min(value = 1, message = "Ngày trong tháng từ 1 đến 31")
    @Max(value = 31, message = "Ngày trong tháng từ 1 đến 31")
    private Integer dayOfMonth;

    @NotNull(message = "Thiếu ngày bắt đầu")
    private LocalDate startDate;

    /** null = lặp mãi. */
    private LocalDate endDate;

    private Boolean active;
}
