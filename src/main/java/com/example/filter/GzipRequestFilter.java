package com.example.filter;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Gzip 请求解压过滤器： 请求头 Content-Encoding: gzip 时，将请求体解压后包装为可重复读的 request 放行， 下游（如 @RequestBody 反序列化）读到的即解压后的明文。
 */
public class GzipRequestFilter extends OncePerRequestFilter {

    private static final String CONTENT_ENCODING = "Content-Encoding";
    private static final String GZIP = "gzip";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain) throws ServletException, IOException {
        // 大小写不敏感比较，避免 GZip/GZIP 漏判
        String encoding = request.getHeader(CONTENT_ENCODING);
        if (encoding != null && encoding.equalsIgnoreCase(GZIP)) {
            filterChain.doFilter(new UnGzipRequestWrapper(request), response);
        } else {
            filterChain.doFilter(request, response);
        }
    }
}