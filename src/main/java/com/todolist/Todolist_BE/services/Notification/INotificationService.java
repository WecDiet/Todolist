package com.todolist.Todolist_BE.services.Notification;

import java.util.UUID;

import com.todolist.Todolist_BE.models.MongoDB.Notification;
import com.todolist.Todolist_BE.responses.NotificationResponse;
import com.todolist.Todolist_BE.responses.PageResponse;

public interface INotificationService {
    PageResponse<NotificationResponse> list(UUID userId, boolean unreadOnly, int page, int size);
    long unreadCount(UUID userId);
    NotificationResponse markRead(UUID userId, String id);
    long markAllRead(UUID userId);
    Notification create(UUID userId, Notification.Type type, UUID taskId, UUID planId, String title, String message);
}
