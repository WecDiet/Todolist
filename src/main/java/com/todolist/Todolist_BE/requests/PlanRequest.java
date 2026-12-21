package com.todolist.Todolist_BE.requests;

import java.time.LocalDate;

import com.todolist.Todolist_BE.enums.PlanStatusEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Dùng cho cả tạo mới và cập nhật (PUT). status = null thì giữ nguyên (khi sửa) hoặc ACTIVE (khi tạo). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlanRequest {

    @NotBlank(message = "Tên kế hoạch không được để trống")
    @Size(max = 200, message = "Tên tối đa 200 ký tự")
    private String title;

    private String description;
    private LocalDate startDate;
    private LocalDate targetDate;
    private PlanStatusEnum status;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Màu phải có dạng #RRGGBB")
    private String color;

    /** Tùy chọn: gửi version đang xem để phát hiện sửa đồng thời (lệch thì trả 409). */
    private Long version;
}
