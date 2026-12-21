package com.todolist.Todolist_BE.responses;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.PlanStatusEnum;
import com.todolist.Todolist_BE.models.Plan;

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
public class PlanResponse {

    private UUID id;
    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate targetDate;
    private PlanStatusEnum status;
    private String color;
    private long totalTasks;
    private long doneTasks;
    private int progressPercent;
    private Long daysLeft;
    private boolean overdue;
    private Long version;
    private Instant createdAt;

    /** Tiến độ tính khi truy vấn từ các task thuộc plan, không lưu cột. */
    public static PlanResponse from(Plan p, long total, long done, LocalDate today) {
        int percent = total == 0 ? 0 : (int) (done * 100 / total);
        Long daysLeft = p.getTargetDate() == null ? null : ChronoUnit.DAYS.between(today, p.getTargetDate());
        boolean overdue = p.getTargetDate() != null
                && today.isAfter(p.getTargetDate())
                && p.getStatus() == PlanStatusEnum.ACTIVE;

        return PlanResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .startDate(p.getStartDate())
                .targetDate(p.getTargetDate())
                .status(p.getStatus())
                .color(p.getColor())
                .totalTasks(total)
                .doneTasks(done)
                .progressPercent(percent)
                .daysLeft(daysLeft)
                .overdue(overdue)
                .version(p.getVersion())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
