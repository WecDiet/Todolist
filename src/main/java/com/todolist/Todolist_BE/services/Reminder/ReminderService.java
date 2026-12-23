package com.todolist.Todolist_BE.services.Reminder;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.models.Task;
import com.todolist.Todolist_BE.repositories.ITaskRepository;
import com.todolist.Todolist_BE.services.Notification.INotificationService;
import com.todolist.Todolist_BE.models.MongoDB.Notification;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReminderService implements IReminderService {
    
    private static final int BATCH = 200;

    private final ITaskRepository iTaskRepository;

    private final INotificationService iNotificationService;

    /**
     * Tạo thông báo cho các việc đến giờ nhắc rồi đánh dấu reminded.
     * Nếu ghi Mongo lỗi thì transaction rollback và phút sau thử lại.
     */
    @Override
    @Transactional
    public int dispatchDue() {
        List<Task> due = iTaskRepository.findDueReminders(Instant.now(), PageRequest.of(0, BATCH));
        for (Task t : due) {
            t.setReminded(true);
            iNotificationService.create(
                    t.getUser().getId(),
                    Notification.Type.REMINDER,
                    t.getId(),
                    t.getPlan() == null ? null : t.getPlan().getId(),
                    "Nhắc việc",
                    "Sắp đến giờ làm" + whenLabel(t) + ": " + t.getTitle());
        }
        return due.size();
    }

    /** " lúc 09:00" nếu có giờ cụ thể, nếu không thì " (buổi sáng)"... */
    private static String whenLabel(Task t) {
        if (t.getScheduledTime() != null) {
            return " lúc " + t.getScheduledTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        }
        return slotLabel(t.getTimeSlot());
    }

    private static String slotLabel(TimeSlotEnum slot) {
        if (slot == null) {
            return "";
        }
        return switch (slot) {
            case MORNING -> " (buổi sáng)";
            case NOON -> " (buổi trưa)";
            case AFTERNOON -> " (buổi chiều)";
            case EVENING -> " (buổi tối)";
        };
    }
    
}
