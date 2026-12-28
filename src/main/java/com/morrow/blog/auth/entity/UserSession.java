package com.morrow.blog.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName("user_sessions")
public class UserSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String refreshTokenHash;

    private LocalDateTime expiresAt;

    private LocalDateTime revokedAt;

    private String ip;

    private String userAgent;

    private LocalDateTime createdAt;
}