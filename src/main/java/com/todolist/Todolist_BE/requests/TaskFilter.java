package com.todolist.Todolist_BE.requests;

import java.time.LocalDate;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TaskEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Bộ lọc + sắp xếp cho GET /api/tasks. Trường nào null thì không lọc. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskFilter {

    private TaskEnum status;
    private PriorityEnum priority;
    private UUID categoryId;
    private UUID planId;
    private UUID tagId;
    private String keyword;
    private LocalDate scheduledFrom;
    private LocalDate scheduledTo;
    private Boolean scheduled;   // true = đã xếp lịch, false = chưa (backlog)
    private Boolean overdue;     // true = quá hạn dueDate mà chưa xong
    private String sortBy;       // createdAt | dueDate | scheduledDate | priority | title
    private String direction;    // asc | desc
}