package com.todolist.Todolist_BE.repositories.Specifications;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TaskEnum;
import com.todolist.Todolist_BE.exceptions.BadRequestException;
import com.todolist.Todolist_BE.models.Tag;
import com.todolist.Todolist_BE.models.Task;
import com.todolist.Todolist_BE.requests.TaskFilter;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;

public final class TaskSpecification {
    
    public static Specification<Task> build(UUID userId, TaskFilter f) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("user").get("id"), userId));

            if (f.getStatus() != null) {
                ps.add(cb.equal(root.get("status"), f.getStatus()));
            }
            if (f.getPriority() != null) {
                ps.add(cb.equal(root.get("priority"), f.getPriority()));
            }
            if (f.getCategoryId() != null) {
                ps.add(cb.equal(root.get("category").get("id"), f.getCategoryId()));
            }
            if (f.getPlanId() != null) {
                ps.add(cb.equal(root.get("plan").get("id"), f.getPlanId()));
            }
            if (f.getTagId() != null) {
                Join<Task, Tag> tag = root.join("tags");
                ps.add(cb.equal(tag.get("id"), f.getTagId()));
            }
            if (f.getKeyword() != null && !f.getKeyword().isBlank()) {
                String pattern = "%" + escapeLike(f.getKeyword().trim().toLowerCase()) + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern, '\\'),
                        cb.like(cb.lower(root.get("description")), pattern, '\\')));
            }
            if (f.getScheduledFrom() != null) {
                ps.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("scheduledDate"), f.getScheduledFrom()));
            }
            if (f.getScheduledTo() != null) {
                ps.add(cb.lessThanOrEqualTo(root.<LocalDate>get("scheduledDate"), f.getScheduledTo()));
            }
            if (f.getScheduled() != null) {
                ps.add(f.getScheduled() ? cb.isNotNull(root.get("scheduledDate")) : cb.isNull(root.get("scheduledDate")));
            }
            if (Boolean.TRUE.equals(f.getOverdue())) {
                ps.add(cb.lessThan(root.<Instant>get("dueDate"), Instant.now()));
                ps.add(cb.notEqual(root.get("status"), TaskEnum.DONE));
            }

            // câu COUNT của phân trang không được có ORDER BY
            Class<?> type = query.getResultType();
            if (type != Long.class && type != long.class) {
                query.orderBy(orders(root, cb, f));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    private static List<Order> orders(jakarta.persistence.criteria.Root<Task> root,
                                      jakarta.persistence.criteria.CriteriaBuilder cb,
                                      TaskFilter f) {
        boolean asc = f.getDirection() == null || !f.getDirection().equalsIgnoreCase("desc");
        String sortBy = f.getSortBy() == null || f.getSortBy().isBlank() ? "createdAt" : f.getSortBy();
        // mặc định: mới tạo nằm trên cùng
        if (f.getSortBy() == null || f.getSortBy().isBlank()) {
            asc = f.getDirection() != null && f.getDirection().equalsIgnoreCase("asc");
        }

        Expression<?> key;
        switch (sortBy) {
            case "createdAt", "dueDate", "scheduledDate", "title" -> key = root.get(sortBy);
            case "priority" -> key = cb.<Integer>selectCase()
                    .when(cb.equal(root.get("priority"), PriorityEnum.HIGH), 3)
                    .when(cb.equal(root.get("priority"), PriorityEnum.MEDIUM), 2)
                    .otherwise(1);
            default -> throw new BadRequestException(
                    "sortBy không hợp lệ (createdAt, dueDate, scheduledDate, priority, title)");
        }

        List<Order> result = new ArrayList<>();
        result.add(asc ? cb.asc(key) : cb.desc(key));
        if ("scheduledDate".equals(sortBy)) {
            // cùng một ngày thì việc có giờ sớm hơn đứng trước
            result.add(asc ? cb.asc(root.get("scheduledTime")) : cb.desc(root.get("scheduledTime")));
        }
        if (!"createdAt".equals(sortBy)) {
            result.add(cb.desc(root.get("createdAt")));
        }
        result.add(cb.asc(root.get("id"))); // ổn định thứ tự giữa các trang
        return result;
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
