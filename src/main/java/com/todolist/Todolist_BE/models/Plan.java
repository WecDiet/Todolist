package com.todolist.Todolist_BE.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.todolist.Todolist_BE.enums.PlanStatusEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "plans", indexes = {
    @Index(name = "idx_plan_user_status", columnList = "user_id, status")
})
@SQLRestriction("deleted_at IS NULL")
@SQLDelete(sql = "UPDATE plans SET deleted_at = now() WHERE id = ? AND version = ?")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Plan extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String title; // VD: "Học Spring Boot & Microservices"

    @Column(columnDefinition = "text")
    private String description; // Mục tiêu chi tiết của kế hoạch

    @Column(name = "start_date")
    private LocalDate startDate; // Ngày bắt đầu kế hoạch

    @Column(name = "target_date")
    private LocalDate targetDate; // Ngày dự kiến hoàn thành mục tiêu

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PlanStatusEnum status = PlanStatusEnum.ACTIVE;

    @Column(length = 20)
    private String color; // Mã màu hiển thị trên giao diện ("#3B82F6")

    private java.time.Instant deletedAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "plan")
    @Builder.Default
    private List<Task> tasks = new ArrayList<>();
}
