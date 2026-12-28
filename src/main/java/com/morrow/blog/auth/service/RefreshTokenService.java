package com.morrow.blog.auth.service;

import com.morrow.blog.auth.entity.UserSession;
import com.morrow.blog.auth.mapper.UserSessionMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.morrow.blog.common.exception.BusinessException;
import com.morrow.blog.common.exception.ErrorCode;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserSessionMapper userSessionMapper;
    private final long refreshExpirationMs;

    public RefreshTokenService(
            UserSessionMapper userSessionMapper,
            @Value("${jwt.refresh-token-expiration}") long refreshExpirationMs) {
        this.userSessionMapper = userSessionMapper;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    // 生成原始 Refresh Token，把哈希存数据库，返回原始值给 Controller 放进 Cookie
    public String create(Long userId, String ip, String userAgent) {
        byte[] randomBytes = new byte[48];
        SECURE_RANDOM.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        UserSession session = new UserSession();
        session.setUserId(userId);
        session.setRefreshTokenHash(hashToken(rawToken));
        session.setExpiresAt(LocalDateTime.now()
                .plus(Duration.ofMillis(refreshExpirationMs)));
        session.setIp(ip);
        session.setUserAgent(truncate(userAgent, 255));

        userSessionMapper.insert(session);

        return rawToken;
    }

//    使用 SHA-256 对原始 Token 做单向哈希
    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 不可用", ex);
        }
    }

//    处理 null、长度不足直接返回、超长才截取。用来保护数据库字段长度约束。
    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

//    查询
    public UserSession findActive(String rawToken) {
//        空值放防御
        if (rawToken == null || rawToken.isBlank()) {
            return null;
        }

//        按token哈希进行查询比对
        UserSession session = userSessionMapper.selectOne(
                new LambdaQueryWrapper<UserSession>()
                        .eq(UserSession::getRefreshTokenHash, hashToken(rawToken))
        );

//        为空
        if (session == null) {
            return null;
        }

//        被吊销
        if (session.getRevokedAt() != null) {
            return null;
        }

        if (session.getExpiresAt() == null
                || !session.getExpiresAt().isAfter(LocalDateTime.now())) {
            return null;
        }

        return session;
    }

//    轮换
    @Transactional
    public String rotate(UserSession session, String ip, String userAgent) {
        int updated = userSessionMapper.update(
                null,
                new LambdaUpdateWrapper<UserSession>()
                        .eq(UserSession::getId, session.getId())
                        .isNull(UserSession::getRevokedAt)
                        .set(UserSession::getRevokedAt, LocalDateTime.now())
        );

        if (updated == 0) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "登录已过期，请重新登录");
        }

        return create(session.getUserId(), ip, userAgent);
    }

//    吊销
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        UserSession session = userSessionMapper.selectOne(
                new LambdaQueryWrapper<UserSession>()
                        .eq(UserSession::getRefreshTokenHash, hashToken(rawToken))
        );

        if (session != null && session.getRevokedAt() == null) {
            session.setRevokedAt(LocalDateTime.now());
            userSessionMapper.updateById(session);
        }
    }
}