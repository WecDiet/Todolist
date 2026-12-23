package com.todolist.Todolist_BE.responses;

import java.time.LocalDate;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Số liệu của MỘT ngày. Ngày chưa có dữ liệu vẫn được trả về với toàn số 0 để biểu đồ liền mạch. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyResponse {
    
    private LocalDate date;

    private int created;      // số việc người dùng tạo trong ngày

    private int completed;    // số việc hoàn thành trong ngày

    private int overdue;      // số việc đang trễ hạn vào cuối ngày (tồn kho, không cộng dồn)

    private Map<String, Integer> completedByPriority;   // luôn đủ LOW, MEDIUM, HIGH
    
    private Map<String, Integer> completedBySlot;       // luôn đủ 4 buổi
}
