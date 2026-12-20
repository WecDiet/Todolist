package com.todolist.Todolist_BE.models;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import com.todolist.Todolist_BE.enums.DayOfWeekEnum;
import com.todolist.Todolist_BE.enums.FrequencyEnum;
import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table( name = "recurrence_rules")
@Getter 
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecurrenceRule extends BaseEntity {
    // @OneToOne(fetch = FetchType.LAZY, optional = false) 
    // private Task task;  // task "mẫu"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // --- nội dung mẫu (task sinh ra sẽ sao chép từ đây) ---
    @Column(nullable = false) 
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PriorityEnum priority = PriorityEnum.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Enumerated(EnumType.STRING) 
    private TimeSlotEnum timeSlot;
    
    @Column(name = "scheduled_time")
    private LocalTime scheduledTime; // giờ cụ thể mỗi lần lặp, vd 09:00 (null = chỉ có buổi hoặc cả ngày)

    // --- quy tắc lặp ---
    @Enumerated(EnumType.STRING) 
    @Column(nullable = false, length = 20)
    private FrequencyEnum frequency;

    @Builder.Default
    private int intervalValue = 1; // mỗi N ngày/tuần/tháng

    @ElementCollection
    @CollectionTable(name = "recurrence_rule_days", joinColumns = @JoinColumn(name = "rule_id"))
    @Column(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<DayOfWeek> daysOfWeek = new HashSet<>(); // cho WEEKLY

    private Integer dayOfMonth;                    // cho MONTHLY

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    private LocalDate endDate;                     // null = lặp mãi

    // --- trạng thái sinh task ---
    private LocalDate generatedUntil;              // đã sinh đến ngày nào

    @Builder.Default
    private boolean active = true;                 // tạm dừng/tắt lặp
}
