package com.todolist.Todolist_BE.models.MongoDB;

import java.time.Instant;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Thông báo trong app (chuông). Mongo tự xóa sau 30 ngày nhờ TTL index. */
@Document("notifications")
@CompoundIndex(name = "user_read_created", def = "{'userId': 1, 'read': 1, 'createdAt': -1}")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    public enum Type { REMINDER, OVERDUE, PLAN_DEADLINE }

    @Id
    private String id;
    private String userId;
    private Type type;
    private String taskId;
    private String planId;
    private String title;
    private String message;
    private boolean read;

    @Indexed(expireAfterSeconds = 2_592_000)   // 30 ngày
    private Instant createdAt = Instant.now();
}
