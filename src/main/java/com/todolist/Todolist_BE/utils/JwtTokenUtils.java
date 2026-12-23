package com.todolist.Todolist_BE.utils;

import java.security.InvalidParameterException;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.todolist.Todolist_BE.models.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtTokenUtils {

    public static final String CLAIM_ACCOUNT_TYPE = "accountType";
    public static final String CLAIM_SESSION_ID = "sid";
    public static final String ACCOUNT_TYPE_USER = "USER";

    @Value("${jwt.expiration}")
    private Long expiration; // thời gian sống của access token (giây)
 
    @Value("${jwt.secret_key}")
    private String secretKey; // khoá bí mật để ký token (base64)
 
    @Value("${jwt.refresh_expiration}")
    private Long jwtRefreshExpiration; // thời gian sống của refresh token (giờ)
 
    private Key signingKey;

    @PostConstruct
    private void init() {
        if (secretKey == null || secretKey.trim().isEmpty()) {
            throw new IllegalStateException("JWT secret key is not configured");
        }
        if (expiration == null || expiration <= 0) {
            throw new IllegalStateException("JWT expiration time is not configured or invalid: " + expiration);
        }
        if (jwtRefreshExpiration == null || jwtRefreshExpiration <= 0) {
            throw new IllegalStateException(
                    "JWT refresh expiration time is not configured or invalid: " + jwtRefreshExpiration);
        }
        try {
            byte[] secretKeyBytes = Decoders.BASE64.decode(secretKey);
            if (secretKeyBytes.length < 32) {
                throw new IllegalStateException("JWT secret key is too short (minimum 32 bytes required)");
            }
            this.signingKey = Keys.hmacShaKeyFor(secretKeyBytes);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Invalid JWT secret key format: " + e.getMessage());
        }
    }


    public Long getExpiration() {
        return expiration;
    }
 
    public Long getJwtRefreshExpiration() {
        return jwtRefreshExpiration;
    }
 
    // sessionId = id của bản ghi Token tương ứng ở DB — dùng để blacklist trên
    // Redis khi revoke, cho phép vô hiệu hoá access token TRƯỚC khi nó tự hết hạn.
    public String generateToken(User user, UUID sessionId) {
        return buildToken(user, sessionId, expiration);
    }
 
    public String generateRefreshToken(User user, UUID sessionId) {
        return buildToken(user, sessionId, jwtRefreshExpiration);
    }
 
private String buildToken(User user, UUID sessionId, long expirationHours) {
        if (user.getId() == null) {
            throw new InvalidParameterException("User id is missing");
        }

        if (sessionId == null) {
            throw new InvalidParameterException("Session id is missing");
        }
 
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", ACCOUNT_TYPE_USER);
        // claims.put("email", user.getEmail());
        claims.put(CLAIM_SESSION_ID, sessionId.toString());
 
        String subject = user.getId().toString();
 
        try {
            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(subject)
                    .setIssuedAt(Date.from(Instant.now()))
                    .setExpiration(Date.from(Instant.now().plus(expirationHours, ChronoUnit.SECONDS)))
                    .signWith(signingKey, SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            log.error("Cannot create JWT token for user {}", user.getId(), e);
            throw new InvalidParameterException("Cannot create jwt token, error: " + e.getMessage());
        }
    }
 
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }


        /**
     * Expose công khai để nơi gọi (vd AuthTokenService.refreshTokens) có thể tự
     * bắt riêng ExpiredJwtException — trường hợp token HẾT HẠN TỰ NHIÊN cần xử
     * lý khác với token SAI CHỮ KÝ/GIẢ MẠO hoàn toàn (không đọc được userId
     * đáng tin từ token giả mạo, nhưng ExpiredJwtException của jjwt vẫn cho
     * đọc được claims qua e.getClaims() dù token đã hết hạn).
     */
    public Claims parseClaims(String token) {
        return extractAllClaims(token);
    }
 
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = this.extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * parseClaimsJws() tự ném ExpiredJwtException khi token đã hết hạn
     * — nghĩa là code cũ (không bắt riêng exception này) sẽ crash đúng vào lúc
     * cần trả `true`, không bao giờ chạy tới được dòng so sánh ngày. Bắt riêng
     * ExpiredJwtException và coi đó chính là bằng chứng "đã hết hạn".
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expirationDate = this.extractClaim(token, Claims::getExpiration);
            return expirationDate.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
 
    public String extractSubject(String token) {
        return extractClaim(token, Claims::getSubject);
    }
 
    public UUID extractUserId(String token) {
        return UUID.fromString(extractSubject(token));
    }


    public UUID extractSessionId(String token) {
        String sid = extractClaim(token, c -> c.get(CLAIM_SESSION_ID, String.class));
        return sid == null ? null : UUID.fromString(sid);
    }
 
    public String extractAccountType(String token) {
        return extractClaim(token, c -> c.get(CLAIM_ACCOUNT_TYPE, String.class));
    }
 
    public boolean isUserToken(String token) {
        return ACCOUNT_TYPE_USER.equals(extractAccountType(token));
    }

    public boolean isValidToken(String token, User user) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token);
 
            if (user != null) {
                UUID subjectId = extractUserId(token);
                return subjectId.equals(user.getId()) && !isTokenExpired(token);
            }
 
            return !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}
