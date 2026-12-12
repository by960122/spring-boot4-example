package com.example.filter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Gzip 请求包装器： 构造时一次性读完并解压请求体，缓存为可重复读的 byte[]（流逻辑见 {@link CachedBodyRequestWrapper}）。
 */
class UnGzipRequestWrapper extends CachedBodyRequestWrapper {

    UnGzipRequestWrapper(HttpServletRequest request) throws IOException {
        super(request, gunzip(request));
    }

    private static byte[] gunzip(HttpServletRequest request) throws IOException {
        // Java 9+ readAllBytes() 替代手写 buffer 循环
        byte[] compressed = request.getInputStream().readAllBytes();
        if (compressed.length == 0) {
            return compressed;
        }
        try (GZIPInputStream gzipIn = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            return gzipIn.readAllBytes();
        }
    }
}
