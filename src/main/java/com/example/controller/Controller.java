package com.example.controller;

import com.example.model.People;
import com.example.model.Result;
import com.example.model.request.UserRequest;
import com.example.model.response.UserResponse;
import com.example.service.PeopleService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 接口控制器
 */
@RestController
public class Controller {

    private final PeopleService service;

    public Controller(PeopleService service) {
        this.service = service;
    }

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    /**
     * 保留 ResponseEntity 写法作为演示：可显式控制状态码/响应头。
     * 固定返回 200 的接口直接返回 Result 即可（见 master/slave），无需 ResponseEntity 包装。
     */
    @PostMapping("/user")
    public ResponseEntity<Result<UserResponse>> createUser(@Valid @RequestBody UserRequest userRequest) {
        // 全局异常处理器会自动捕获校验错误并返回 400,无需手动处理
        // userName 的 trim 逻辑已在 UserRequest 构造函数中处理
        UserResponse response = new UserResponse(userRequest.userName(), userRequest.age());
        return ResponseEntity.ok(Result.success(response));
    }

    @GetMapping("/master")
    public Result<People> master() {
        return Result.success(service.master(1L));
    }

    @GetMapping("/slave")
    public Result<People> slave() {
        return Result.success(service.slave(1L));
    }
}
