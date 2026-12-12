package com.example.filter;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 可重复读请求包装器： Servlet 规范中请求体 InputStream 只能消费一次， 若拦截器/过滤器提前读取 body（如验签、日志记录），下游 @RequestBody 将读到空内容。
 * <p>
 * 构造时一次性读完请求体并缓存为 byte[]（流逻辑见 {@link CachedBodyRequestWrapper}），使请求体可被多次读取。
 */
class RepeatableRequestWrapper extends CachedBodyRequestWrapper {

    RepeatableRequestWrapper(HttpServletRequest request) throws IOException {
        // Java 9+ readAllBytes() 一次性读完请求体并缓存
        super(request, request.getInputStream().readAllBytes());
    }
}
