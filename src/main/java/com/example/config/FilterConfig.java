package com.example.config;

import com.example.filter.GzipRequestFilter;
import com.example.filter.RepeatableRequestFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Filter 注册配置： 显式注册并控制顺序，Gzip 解压必须最先执行， 保证后续过滤器（如可重复读缓存）拿到的是解压后的明文。
 */
@Configuration
public class FilterConfig {

    /**
     * Gzip 解压过滤器：最先执行，将 gzip 请求体解压为明文
     */
    @Bean
    public FilterRegistrationBean<GzipRequestFilter> gzipRequestFilter() {
        FilterRegistrationBean<GzipRequestFilter> registration = new FilterRegistrationBean<>(new GzipRequestFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    /**
     * 请求体可重复读过滤器： 必须排在 Gzip 解压之后，缓存的才是解压后的明文； 后续拦截器/过滤器/Controller 均可重复读取请求体。
     */
    @Bean
    public FilterRegistrationBean<RepeatableRequestFilter> repeatableRequestFilter() {
        FilterRegistrationBean<RepeatableRequestFilter> registration =
            new FilterRegistrationBean<>(new RepeatableRequestFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}