package com.todolist.Todolist_BE.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class UserRequest {

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RegisterAccount{

        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        private String firstName;

        // middleName trong User.java là NOT NULL ở DB (nullable = false)
        @NotBlank(message = "Middle name is required")
        @Size(max = 50, message = "Middle name must not exceed 50 characters")
        private String middleName;

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        private String email;

        // Regex cho số điện thoại Việt Nam (bắt đầu bằng 0 hoặc +84, đầu số 3/5/7/8/9, đủ 10 số)
        // Nếu SĐT là optional (cho phép null/rỗng), bạn hãy bỏ @NotBlank và sửa regex cho phép chuỗi rỗng.
        @NotBlank(message = "Phone number is required")
        @Pattern(
            regexp = "^(0|\\+84)[35789][0-9]{8}$",
            message = "Invalid Vietnamese phone number format"
        )
        private String phoneNumber;

        // Nên cân nhắc đổi sang Enum (Gender) để an toàn kiểu dữ liệu hơn
        @NotBlank(message = "Gender is required")
        @Pattern(
            regexp = "^(MALE|FEMALE|OTHER)$",
            message = "Gender must be MALE, FEMALE, or OTHER"
        )
        private String gender;

        @NotBlank(message = "Username is required")
        @Size(min = 4, max = 30, message = "Username must be between 4 and 30 characters")
        @Pattern(
            regexp = "^[a-zA-Z0-9._-]+$",
            message = "Username can only contain letters, numbers, dots, underscores, and hyphens"
        )
        private String username;

        @ToString.Exclude // Tránh vô tình ghi log password ra console/file
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
        )
        private String password;

        @ToString.Exclude
        @NotBlank(message = "Please confirm your password")
        @Size(max = 72, message = "Confirm password must not exceed 72 characters")
        private String confirmPassword;
    }


    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ToString
    public static class LoginRequest {

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        private String email;

        // Login KHÔNG nên gắn @Pattern độ mạnh mật khẩu (chỉ check không rỗng và max size)
        // để tránh làm lộ rule mật khẩu hoặc lỗi với tài khoản cũ có policy khác.
        @ToString.Exclude
        @NotBlank(message = "Password is required")
        @Size(max = 72, message = "Password must not exceed 72 characters")
        private String password;

        // Optional: có thể null/rỗng khi login trên trình duyệt không bật thông báo (FCM token)
        @Size(max = 512, message = "Device token must not exceed 512 characters")
        private String deviceToken;

        // Optional: nếu client gửi lên thì giới hạn độ dài để tránh spam dữ liệu vào DB
        @Size(max = 100, message = "Device name must not exceed 100 characters")
        private String deviceName;
    }
}
