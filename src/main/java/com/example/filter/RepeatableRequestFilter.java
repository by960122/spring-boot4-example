package com.example.filter;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 请求体可重复读过滤器： 对 JSON 请求，将请求体缓存为可重复读的包装器后放行， 保证下游（拦截器验签、日志记录、@RequestBody 反序列化）都能读到完整请求体。
 * <p>
 * 注意：必须排在 Gzip 解压过滤器之后执行（见 FilterConfig 的 order 配置）， 这样缓存下来的才是解压后的明文。
 */
public class RepeatableRequestFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain) throws ServletException, IOException {
        // 仅包装 JSON 请求，避免无谓地缓存文件上传等其他类型请求体；
        // StringUtils.startsWithIgnoreCase 对 null contentType 安全返回 false
        String contentType = request.getContentType();
        if (StringUtils.startsWithIgnoreCase(contentType, MediaType.APPLICATION_JSON_VALUE)) {
            filterChain.doFilter(new RepeatableRequestWrapper(request), response);
        } else {
            filterChain.doFilter(request, response);
        }
    }
}