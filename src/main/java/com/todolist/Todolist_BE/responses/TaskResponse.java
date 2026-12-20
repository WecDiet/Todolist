package com.todolist.Todolist_BE.responses;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TaskEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.models.Plan;
import com.todolist.Todolist_BE.models.Subtask;
import com.todolist.Todolist_BE.models.Task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResponse {
    private UUID id;
    private String title;
    private String description;
    private TaskEnum status;
    private PriorityEnum priority;
    private Instant dueDate;
    private LocalDate scheduledDate;
    private LocalTime scheduledTime;   // giờ cụ thể, null nếu chỉ biết buổi
    private TimeSlotEnum timeSlot;
    private Double position;
    private Instant remindAt;
    private Instant completedAt;
    private boolean overdue;          // quá hạn dueDate mà chưa xong
    private boolean missedSchedule;   // đã qua ngày dự định mà chưa xong
    private CategoryResponse category;
    private PlanSummary plan;
    private List<TagResponse> tags;
    private List<SubtaskResponse> subtasks;
    private int subtaskTotal;
    private int subtaskDone;
    private int subtaskProgress;      // % bước đã xong, tính khi trả API
    private UUID recurrenceRuleId;
    private Long version;
    private Instant createdAt;
    private Instant updatedAt;


    /** Thông tin tóm tắt của kế hoạch chứa task (đủ để vẽ màu và cảnh báo xếp lịch ngoài khoảng kế hoạch). */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanSummary {
        private UUID id;
        private String title;
        private String color;
        private LocalDate startDate;
        private LocalDate targetDate;

        static PlanSummary from(Plan p) {
            return PlanSummary.builder()
                    .id(p.getId())
                    .title(p.getTitle())
                    .color(p.getColor())
                    .startDate(p.getStartDate())
                    .targetDate(p.getTargetDate())
                    .build();
        }
    }


        public static TaskResponse from(Task t, Instant now, LocalDate today) {
        boolean notDone = t.getStatus() != TaskEnum.DONE;
        boolean overdue = notDone && t.getDueDate() != null && t.getDueDate().isBefore(now);
        boolean missed = notDone && t.getScheduledDate() != null && t.getScheduledDate().isBefore(today);

        List<SubtaskResponse> subtasks = t.getSubtasks().stream().map(SubtaskResponse::from).toList();
        int total = subtasks.size();
        int done = (int) t.getSubtasks().stream().filter(Subtask::isDone).count();
        int progress = total == 0 ? 0 : done * 100 / total;

        return TaskResponse.builder()
                .id(t.getId())
                .title(t.getTitle())
                .description(t.getDescription())
                .status(t.getStatus())
                .priority(t.getPriority())
                .dueDate(t.getDueDate())
                .scheduledDate(t.getScheduledDate())
                .scheduledTime(t.getScheduledTime())
                .timeSlot(t.getTimeSlot())
                .position(t.getPosition())
                .remindAt(t.getRemindAt())
                .completedAt(t.getCompletedAt())
                .overdue(overdue)
                .missedSchedule(missed)
                .category(t.getCategory() == null ? null : CategoryResponse.from(t.getCategory()))
                .plan(t.getPlan() == null ? null : PlanSummary.from(t.getPlan()))
                .tags(t.getTags().stream().map(TagResponse::from).toList())
                .subtasks(subtasks)
                .subtaskTotal(total)
                .subtaskDone(done)
                .subtaskProgress(progress)
                .recurrenceRuleId(t.getRecurrenceRule() == null ? null : t.getRecurrenceRule().getId())
                .version(t.getVersion())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
