package com.todolist.Todolist_BE.responses;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.FrequencyEnum;
import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.models.RecurrenceRule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecurrenceRuleResponse {

    private UUID id;
    private String title;
    private String description;
    private PriorityEnum priority;
    private CategoryResponse category;
    private TimeSlotEnum timeSlot;
    private LocalTime scheduledTime;
    private FrequencyEnum frequency;
    private int intervalValue;
    private Set<DayOfWeek> daysOfWeek;
    private Integer dayOfMonth;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate generatedUntil;
    private boolean active;

    public static RecurrenceRuleResponse from(RecurrenceRule r) {
        return RecurrenceRuleResponse.builder()
                .id(r.getId())
                .title(r.getTitle())
                .description(r.getDescription())
                .priority(r.getPriority())
                .category(r.getCategory() == null ? null : CategoryResponse.from(r.getCategory()))
                .timeSlot(r.getTimeSlot())
                .scheduledTime(r.getScheduledTime())
                .frequency(r.getFrequency())
                .intervalValue(r.getIntervalValue())
                .daysOfWeek(new TreeSet<>(r.getDaysOfWeek()))
                .dayOfMonth(r.getDayOfMonth())
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .generatedUntil(r.getGeneratedUntil())
                .active(r.isActive())
                .build();
    }
}
