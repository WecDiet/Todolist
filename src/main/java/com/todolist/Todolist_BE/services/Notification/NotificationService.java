package com.todolist.Todolist_BE.services.Notification;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.todolist.Todolist_BE.exceptions.ResourceNotFoundException;
import com.todolist.Todolist_BE.models.MongoDB.Notification;
import com.todolist.Todolist_BE.models.MongoDB.Notification.Type;
import com.todolist.Todolist_BE.repositories.INotificationRepository;
import com.todolist.Todolist_BE.responses.NotificationResponse;
import com.todolist.Todolist_BE.responses.PageResponse;
import org.springframework.data.domain.Pageable;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService implements INotificationService {

    private final INotificationRepository iNotificationRepository;
    private final MongoTemplate mongo;
    
    @Override
    public PageResponse<NotificationResponse> list(UUID userId, boolean unreadOnly, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<Notification> result = unreadOnly
                ? iNotificationRepository.findUnreadByUser(userId.toString(), pageable)
                : iNotificationRepository.findAllByUser(userId.toString(), pageable);
        return PageResponse.from(result.map(NotificationResponse::from));
    }

    @Override
    public long unreadCount(UUID userId) {
        return iNotificationRepository.countUnreadByUser(userId.toString());
    }

    @Override
    public NotificationResponse markRead(UUID userId, String id) {
        Notification notification = iNotificationRepository.findById(id).filter(x -> userId.toString().equals(x.getUserId()))
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo"));
        if (!notification.isRead()) {
            notification.setRead(true);
            iNotificationRepository.save(notification);
        }
        return NotificationResponse.from(notification);
    }

    /** @return số thông báo vừa được đánh dấu đã đọc. */
    @Override
    public long markAllRead(UUID userId) {
        Query query = Query.query(Criteria.where("userId").is(userId.toString()).and("read").is(false));
        return mongo.updateMulti(query, new Update().set("read", true), Notification.class).getModifiedCount();
    }

    /** Dùng cho các job (nhắc việc, báo hạn kế hoạch...). */
    @Override
    public Notification create(UUID userId, Type type, UUID taskId, UUID planId, String title, String message) {
        Notification n = new Notification();
        n.setUserId(userId.toString());
        n.setType(type);
        n.setTaskId(taskId == null ? null : taskId.toString());
        n.setPlanId(planId == null ? null : planId.toString());
        n.setTitle(title);
        n.setMessage(message);
        return iNotificationRepository.save(n);
    }
    
}
