package com.example.config;

import javax.sql.DataSource;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.DefaultLockingTaskExecutor;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * @author: BYDylan
 * @date: 2026-12-13 00:36:50
 * @description: ShedLock 锁提供者 / 锁执行器配置
 */
@Slf4j
@Configuration
public class SchedulerConfig {

    @Bean
    public LockProvider lockProvider(DataSource dataSource) {
        return new JdbcTemplateLockProvider(
            JdbcTemplateLockProvider.Configuration.builder().withJdbcTemplate(new JdbcTemplate(dataSource))
                .usingDbTime().build());
    }

    /**
     * 本工程不使用 @SchedulerLock 注解（因此无需 @EnableSchedulerLock）， 而是在 DynamicJobScheduler 中手动调用 executeWithLock
     * 加锁，便于对动态注册的任务统一包装。
     */
    @Bean
    public LockingTaskExecutor lockingTaskExecutor(LockProvider lockProvider) {
        return new DefaultLockingTaskExecutor(lockProvider);
    }

    /*
     * 调度器无需手动声明：Spring Boot 3.2+ 只需在 application.yaml 配置
     * spring.threads.virtual.enabled: true
     * 即自动装配基于虚拟线程的 SimpleAsyncTaskScheduler（同时 Tomcat 请求处理也切换到虚拟线程）。
     * 代价是失去自定义线程名前缀（dynamic-job-），如需保留名称可放开以下 Bean：
     */
    // @Bean("jobTaskScheduler")
    // public TaskScheduler jobTaskScheduler() {
    //     // ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
    //     // scheduler.setPoolSize(10);
    //     // scheduler.setThreadNamePrefix("dynamic-job-");
    //     // scheduler.initialize();
    //     // return scheduler;
    //     SimpleAsyncTaskScheduler scheduler = new SimpleAsyncTaskScheduler();
    //     scheduler.setThreadNamePrefix("dynamic-job-");
    //     scheduler.setVirtualThreads(true);
    //     return scheduler;
    // }
}
