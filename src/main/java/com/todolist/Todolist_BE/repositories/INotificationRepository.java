package com.todolist.Todolist_BE.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.todolist.Todolist_BE.models.MongoDB.Notification;

public interface INotificationRepository extends MongoRepository<Notification, String> {
    
    /** Mọi thông báo của user, mới nhất trước. */
    @Query(value = "{ 'userId': ?0 }", sort = "{ 'createdAt': -1 }")
    Page<Notification> findAllByUser(String userId, Pageable pageable);

    /** Chỉ thông báo chưa đọc, mới nhất trước. */
    @Query(value = "{ 'userId': ?0, 'read': false }", sort = "{ 'createdAt': -1 }")
    Page<Notification> findUnreadByUser(String userId, Pageable pageable);

    /** Số thông báo chưa đọc (số hiện trên chuông). */
    @Query(value = "{ 'userId': ?0, 'read': false }", count = true)
    long countUnreadByUser(String userId);
}
