package com.example.model.response;

/**
 * 用户创建响应（Record：不可变、只读） Java 21 Record 特性：自动生成构造函数、getter、equals、hashCode、toString 使用驼峰命名（Java 风格）
 */
public record UserResponse(String userName, Integer age) {
}
