package com.morrow.blog.auth.vo;

import com.morrow.blog.user.vo.UserVO;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {

    private String accessToken; // 生成的 JWT 字符串
    private String tokenType; // token的类型
    private long expiresIn;  // token的有效期
    private UserVO user;  // 当前登录用户的基本信息
}
