package com.example.exception;

import com.example.constant.GlobalResponseEnum;

/**
 * 自定义业务异常
 */
public class CustomException extends RuntimeException {
    private final GlobalResponseEnum responseStatusEnum;

    public CustomException(GlobalResponseEnum responseStatusEnum) {
        super(responseStatusEnum.getMessage());
        this.responseStatusEnum = responseStatusEnum;
    }

    public CustomException(GlobalResponseEnum responseStatusEnum, String customMessage) {
        super(customMessage != null && !customMessage.isEmpty() ? customMessage : responseStatusEnum.getMessage());
        this.responseStatusEnum = responseStatusEnum;
    }

    GlobalResponseEnum getResponseStatusEnum() {
        return responseStatusEnum;
    }
}
