package com.todolist.Todolist_BE.models;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TaskEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tasks",
    indexes = {
        @Index(name = "idx_task_user_status", columnList = "user_id, status"),
        @Index(name = "idx_task_user_due", columnList = "user_id, due_date"),
        @Index(name = "idx_task_remind", columnList = "reminded, remind_at") // scheduler quét nhắc việc
    },
    // Job sinh task lặp chạy lại cũng không tạo trùng task cho cùng một ngày
    uniqueConstraints = @UniqueConstraint(
        name = "uk_task_rule_date",
        columnNames = {"recurrence_rule_id", "scheduled_date"})
)
@SQLRestriction("deleted_at is null") // mọi query tự bỏ qua task đã xóa mềm
@SQLDelete(sql = "UPDATE tasks SET deleted_at = now() WHERE id = ? AND version = ?")
@Getter 
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Task extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false, length = 255) 
    private String title;

    @Column(columnDefinition = "text") 
    private String description;

    @Enumerated(EnumType.STRING) 
    @Builder.Default
    private TaskEnum status = TaskEnum.TODO;
    
    @Enumerated(EnumType.STRING) 
    @Builder.Default
    private PriorityEnum priority = PriorityEnum.MEDIUM;

    private Instant dueDate;
    private LocalDate scheduledDate;               // ngày dự định làm (null = chưa xếp lịch)

    @Column(name = "scheduled_time")
    private LocalTime scheduledTime;               // giờ cụ thể, vd 09:00 (null = chỉ biết buổi hoặc cả ngày)

    private Instant completedAt;
    private Double position;          // kéo thả: dùng số thực để chèn giữa 2 task
    private Instant deletedAt;        // soft delete

    @Version private Long version;    // optimistic locking

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @Builder.Default
    private List<Subtask> subtasks = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "task_tags",
        joinColumns = @JoinColumn(name = "task_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id"))
    @Builder.Default
    private Set<Tag> tags = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "recurrence_rule_id")
    private RecurrenceRule recurrenceRule;   // null = task thường

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private Plan plan; // null = việc lẻ, khác null = thuộc một kế hoạch cụ thể
    
    private Instant remindAt;                 // thời điểm cần nhắc (đã tính sẵn), null = không nhắc

    private boolean reminded = false;         // đã nhắc chưa

    @Enumerated(EnumType.STRING)
    private TimeSlotEnum timeSlot;                     // buổi (null = cả ngày / chưa chọn)


    // Giữ hai chiều quan hệ đồng bộ
    public void addSubtask(Subtask subtask) {
        subtasks.add(subtask);
        subtask.setTask(this);
    }

    public void removeSubtask(Subtask subtask) {
        subtasks.remove(subtask);
        subtask.setTask(null);
    }

    
}
