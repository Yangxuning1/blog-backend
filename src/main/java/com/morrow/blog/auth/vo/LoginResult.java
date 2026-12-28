package com.morrow.blog.auth.vo;

public record LoginResult(LoginResponse response, String refreshToken) {
}