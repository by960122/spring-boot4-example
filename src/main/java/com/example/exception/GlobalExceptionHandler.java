package com.example.exception;

import java.util.stream.Collectors;

import com.example.model.Result;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * 处理自定义业务异常：响应码取自异常携带的枚举，保证 HTTP 状态与 body 中 code 一致
     */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<Result<?>> handleBusinessException(CustomException exception) {
        log.error("global business exception err: {}", exception.getMessage());
        return ResponseEntity.status(exception.getResponseStatusEnum().getHttpStatus())
            .body(Result.of(exception.getResponseStatusEnum(), exception.getMessage()));
    }

    /**
     * 处理参数校验异常（Hibernate Validator）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<?>> handleConstraintViolationException(ConstraintViolationException exception) {
        String errorMessage = exception.getMessage();
        log.error("global constraint violation err: {}", errorMessage);
        return ResponseEntity.badRequest().body(Result.parameterError(errorMessage));
    }

    /**
     * 处理参数绑定/校验异常：Spring 6 起 MethodArgumentNotValidException 继承 BindException，
     * 一个处理器即可同时覆盖 @RequestBody + @Valid 与表单绑定 + @Validated 两种场景
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<?>> handleBindException(BindException exception) {
        String errorMessage = exception.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage()).collect(Collectors.joining("; "));
        log.error("global bind exception err: {}", errorMessage);
        return ResponseEntity.badRequest().body(Result.parameterError(errorMessage));
    }

    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> handleException(Exception exception) {
        log.error("global exception err: {}", exception.getMessage(), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.systemError(exception.getMessage()));
    }
}
