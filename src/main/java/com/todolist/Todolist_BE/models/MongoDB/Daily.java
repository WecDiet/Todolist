package com.todolist.Todolist_BE.models.MongoDB;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Thống kê mỗi user mỗi ngày. Job đêm tổng hợp từ PostgreSQL; dashboard chỉ đọc collection này. */
@Document("daily")
@CompoundIndex(name = "user_date", def = "{'userId': 1, 'date': 1}", unique = true)
@Getter
@Setter
@NoArgsConstructor
public class Daily {
    @Id
    private String id;
    private String userId;
    private LocalDate date;

    private int created;
    private int completed;
    private int overdue;

    /** {"HIGH": 3, "MEDIUM": 5} */
    private Map<String, Integer> completedByPriority = new HashMap<>();
    /** {"MORNING": 5, "EVENING": 1}: biết mình hiệu quả nhất vào buổi nào */
    private Map<String, Integer> completedBySlot = new HashMap<>();
}
