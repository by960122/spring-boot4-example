package com.example.constant;

import org.springframework.http.HttpStatus;

/**
 * 全局响应状态枚举
 */
public enum GlobalResponseEnum {
    SUCCESS(HttpStatus.OK.value(), HttpStatus.OK.getReasonPhrase()),
    PARAMETER_ERROR(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase()),
    SYSTEM_ERROR(HttpStatus.INTERNAL_SERVER_ERROR.value(), HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()),
    AUTHORIZATION_FAIL(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase());

    private final int httpStatus;
    private final String message;

    GlobalResponseEnum(int httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getMessage() {
        return message;
    }
}
