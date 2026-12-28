package com.morrow.blog.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

// 用于映射数据表
@Data
@TableName("users")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id; // 用户Id
    private String username; // 登录的用户名
    private String email; // 邮箱
    @ToString.Exclude
    private String passwordHash; // 密码的哈希
    private String nickname; // 页面展示的昵称
    private String avatarUrl; // 头像的地址
    private String bio; // 个人简介
    private String gender; // 性别
    private String ipRegion; // ip属地
    private String role; // User普通用户，Admin管理员
    private String status; // 账号状态
    private LocalDateTime lastLoginAt; // 最后一次登录时间
    private LocalDateTime createdAt; // 账号的注册时间
    private LocalDateTime updatedAt; // 资料最后的更新时间

}
