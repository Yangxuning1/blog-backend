package com.morrow.blog.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
//    保存错误码、提示信息和 HTTP 状态码

    BAD_REQUEST("BAD_REQUEST", "请求参数或请求体格式错误", HttpStatus.BAD_REQUEST),
    VALIDATION_FAILED("VALIDATION_FAILED", "参数校验失败", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED("UNAUTHORIZED", "未登录或登录已过期", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("FORBIDDEN", "没有权限执行此操作", HttpStatus.FORBIDDEN),
    NOT_FOUND("NOT_FOUND", "资源不存在", HttpStatus.NOT_FOUND),
    CONFLICT("CONFLICT", "数据冲突", HttpStatus.CONFLICT),
    INTERNAL_ERROR("INTERNAL_ERROR", "服务内部错误", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatus getStatus() {
        return status;
    }
}