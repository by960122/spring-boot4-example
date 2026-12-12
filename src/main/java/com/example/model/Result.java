package com.example.model;

import com.example.constant.GlobalResponseEnum;

/**
 * 统一响应结果（泛型 Record） Java 21 Record 特性：自动生成构造函数、getter、equals、hashCode、toString
 */
public record Result<T>(int code,              // 响应码
                        String message,        // 响应消息
                        T data                 // 响应数据（可以是单个对象、List、Map 等）
) {
    /**
     * 按枚举构建响应（无数据）：响应码与消息均取自枚举，保证 HTTP 状态与 body 中 code 一致
     */
    public static <T> Result<T> of(GlobalResponseEnum responseEnum, String message) {
        return new Result<>(responseEnum.getHttpStatus(), message, null);
    }

    /**
     * 成功响应（有数据）
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(GlobalResponseEnum.SUCCESS.getHttpStatus(), GlobalResponseEnum.SUCCESS.getMessage(), data);
    }

    /**
     * 参数错误（400）
     */
    public static <T> Result<T> parameterError(String message) {
        return of(GlobalResponseEnum.PARAMETER_ERROR, message);
    }

    /**
     * 授权失败（401）
     */
    public static <T> Result<T> authorizationFail() {
        return of(GlobalResponseEnum.AUTHORIZATION_FAIL, GlobalResponseEnum.AUTHORIZATION_FAIL.getMessage());
    }

    /**
     * 系统错误（500）
     */
    public static <T> Result<T> systemError(String message) {
        return of(GlobalResponseEnum.SYSTEM_ERROR, message);
    }
}
