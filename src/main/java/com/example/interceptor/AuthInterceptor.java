package com.example.interceptor;

import com.example.constant.GlobalResponseEnum;
import com.example.exception.CustomException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * 鉴权拦截器：校验 Authorization 请求头
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /**
     * 请求开始时间，存于 request 属性中，供 afterCompletion 计算耗时
     */
    private static final String START_TIME_ATTR = AuthInterceptor.class.getName() + ".START_TIME";

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response,
        @NonNull Object handler) {
        String authHeaderValue = request.getHeader("Authorization");
        if (authHeaderValue == null || authHeaderValue.isBlank()) {
            throw new CustomException(GlobalResponseEnum.AUTHORIZATION_FAIL, "authorization fail.");
        }
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    /**
     * postHandle：在 Controller 处理方法执行之后、视图渲染之前调用。 注意：handler 抛出异常时不会执行，因此不适合做"必须记录"的接口调用日志， 更适合做响应结果的补充处理（如追加统一的响应头、包装
     * ModelAndView）。
     */
    @Override
    public void postHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
        @NonNull Object handler, ModelAndView modelAndView) {
        log.debug("auth interceptor post handle.");
    }

    /**
     * afterCompletion：整个请求完成后必然执行（无论成功还是抛异常）， 接口调用记录（方法、路径、耗时、状态码）、ThreadLocal 清理等横切逻辑适合放在这里。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, @NonNull HttpServletResponse response,
        @NonNull Object handler, Exception ex) {
        if (request.getAttribute(START_TIME_ATTR) instanceof Long startTime) {
            log.debug("auth interceptor after completion. {} {} cost {}ms, status {}", request.getMethod(),
                request.getRequestURI(), System.currentTimeMillis() - startTime, response.getStatus());
        }
    }
}