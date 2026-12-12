package com.example.filter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.jspecify.annotations.NonNull;

/**
 * 请求体缓存包装器公共基类： 持有已缓存的请求体 byte[]，getInputStream()/getReader() 每次基于缓存新建流，使请求体可重复读。
 * <p>
 * 子类只负责在构造时算出 body（明文缓存 / Gzip 解压），流相关逻辑统一在此实现。
 */
class CachedBodyRequestWrapper extends HttpServletRequestWrapper {

    private final byte[] body;

    CachedBodyRequestWrapper(HttpServletRequest request, byte[] body) {
        super(request);
        this.body = body;
    }

    @Override
    public ServletInputStream getInputStream() {
        // 每次调用基于缓存新建流，实现"重复读"
        ByteArrayInputStream bais = new ByteArrayInputStream(body);
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                // 缓存流读尽即结束（不能恒返回 false，否则不符合契约）
                return bais.available() == 0;
            }

            @Override
            public boolean isReady() {
                // 数据已全部在内存中，始终可读
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
                throw new UnsupportedOperationException("不支持异步读取");
            }

            @Override
            public int read() {
                return bais.read();
            }

            @Override
            public int read(byte @NonNull [] b, int off, int len) {
                // 批量读，避免逐字节调用 read()
                return bais.read(b, off, len);
            }

            @Override
            public int available() {
                // 返回剩余可读字节数，而非缓存总量
                return bais.available();
            }
        };
    }

    @Override
    public BufferedReader getReader() {
        // 使用请求声明的字符集，未声明时默认 UTF-8，
        // 避免依赖平台默认字符集（如 Windows 中文环境 GBK）导致乱码
        String enc = getCharacterEncoding();
        Charset charset = (enc != null) ? Charset.forName(enc) : StandardCharsets.UTF_8;
        return new BufferedReader(new InputStreamReader(getInputStream(), charset));
    }
}
