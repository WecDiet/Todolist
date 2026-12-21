package com.todolist.Todolist_BE.requests;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TaskEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dùng cho tạo mới (POST) và sửa (PUT).
 * PUT thay thế toàn bộ: categoryId, planId, tagIds, dueDate, ngày/buổi để trống nghĩa là gỡ bỏ.
 * status và priority để trống thì giữ nguyên (khi sửa) hoặc dùng mặc định TODO / MEDIUM (khi tạo).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề tối đa 255 ký tự")
    private String title;

    private String description;
    private TaskEnum status;
    private PriorityEnum priority;
    private Instant dueDate;
    private UUID categoryId;
    private UUID planId;
    private Set<UUID> tagIds;
    private LocalDate scheduledDate;

    /** Giờ cụ thể, ví dụ "09:00" (tùy chọn). Có giờ thì buổi tự suy ra; gửi cả buổi thì phải khớp. */
    private LocalTime scheduledTime;

    private TimeSlotEnum timeSlot;

    /** Tùy chọn: version đang xem, lệch với DB thì trả 409. */
    private Long version;
}
