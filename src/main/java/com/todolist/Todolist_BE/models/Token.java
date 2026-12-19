package com.todolist.Todolist_BE.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "tokens",
    indexes = {
        @Index(name = "idx_tokens_revoked_revoked_at", columnList = "revoked, revoked_at"),
        @Index(name = "idx_tokens_revoked_refresh_exp", columnList = "revoked, refresh_expiration_date"),
        @Index(name = "idx_tokens_user_device_revoked", columnList = "user_id, device_token, revoked") // dùng cho query login/refresh hiện có
    }
)

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Token extends BaseEntity {
        @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "refresh_token_hash", length = 255,  nullable = false) // refresh token khi access token token hết hạn sử dụng (refresh token)
    private String refreshTokenHash;

    @Column(name = "token_type", length = 50)
    private String tokenType; // kiểu token: Bearer, JWT, v.v.

    @Column(name = "expiration_date")
    private LocalDateTime expirationDate; // thời gian hết hạn của token

    @Column(name = "refresh_expiration_date")
    private LocalDateTime refreshExpirationDate; // thời gian hết hạn của refresh token

    @Column(name = "device_token")
    private String deviceToken;

    @Column(name = "device_name", length = 512)
    private String deviceName;

    // Phục vụ audit + màn hình "thiết bị đang đăng nhập" + phát hiện đăng nhập bất thường.
    @Column(name = "ip_address", length = 45) // đủ độ dài cho IPv6
    private String ipAddress;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;

    @Column(name = "revoked", nullable = false)
    @Builder.Default
    private boolean revoked = false;
 
    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;
 
    @Column(name = "revoked_reason", length = 50)
    private String revokedReason;
}
