package com.example.cron;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.example.mapper.JobMapper;
import com.example.model.SysJob;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

/**
 * 基于数据库配置的动态定时任务调度器
 * <p>
 * 定期扫描 sys_job 表, 与内存中已注册的任务做 diff: 新增则调度, cron 变化则重建, 数据库删除或禁用则取消。 每次执行通过 ShedLock 保证集群环境下同一任务只有一个实例在跑。
 *
 * @author: BYDylan
 * @date: 2026-12-13 00:40:10
 */
@Slf4j
@Component
@RequiredArgsConstructor
class DynamicJobScheduler {

    private static final Duration LOCK_AT_MOST_FOR = Duration.ofMinutes(2);
    private static final Duration LOCK_AT_MOST_FOR_UPDATE = Duration.ofSeconds(5);

    private final TaskScheduler taskScheduler;
    private final JobMapper jobMapper;
    private final LockingTaskExecutor lockingTaskExecutor;
    private final Map<String, JobHandler> handlers;

    /** 已调度任务: jobName -> (当前生效 cron, Future), 用于变更检测与取消 */
    private final Map<String, ScheduledJob> scheduled = new ConcurrentHashMap<>();

    /**
     * Java 21 上虚拟线程进入 synchronized 后执行阻塞 IO 会钉住载体线程（JEP 491 到 JDK 24 才解决）,
     * reload 内含阻塞 JDBC 查询且运行在虚拟线程调度器上, 故用 ReentrantLock 替代 synchronized。
     */
    private final Lock reloadLock = new ReentrantLock();

    /** 已调度任务的快照: cron 用于检测变更, future 用于取消 */
    private record ScheduledJob(String cron, ScheduledFuture<?> future) {
    }

    /**
     * 每 30 秒扫描一次数据库, 同步任务定义
     */
    @Scheduled(fixedDelay = 30_000)
    public void reload() {
        reloadLock.lock();
        try {
            List<SysJob> dbJobs = jobMapper.findAllCrons();
            Map<String, SysJob> dbJobMap =
                dbJobs.stream().collect(Collectors.toMap(SysJob::getJobName, Function.identity()));

            /* 1. 取消数据库中已不存在的任务（toList 先快照, 避免遍历中修改） */
            scheduled.keySet().stream().filter(name -> !dbJobMap.containsKey(name)).toList().forEach(this::cancel);

            /* 2. 新增或更新任务 */
            for (SysJob job : dbJobs) {
                String jobName = job.getJobName();
                if (job.getEnable() == 0) {
                    cancel(jobName);
                    continue;
                }
                ScheduledJob current = scheduled.get(jobName);
                if (current == null) {
                    schedule(job);
                } else if (!current.cron().equals(job.getCron())) {
                    log.info("dynamic cron: {}, old: {}", job.getCron(), current.cron());
                    cancel(jobName);
                    schedule(job);
                }
            }
        } finally {
            reloadLock.unlock();
        }
    }

    /**
     * 注册任务: 包装 ShedLock 分布式锁后交给 TaskScheduler 按 cron 调度
     */
    private void schedule(SysJob job) {
        JobHandler handler = handlers.get(job.getJobName());
        if (handler == null) {
            // 单个任务配置错误只跳过该任务, 不能中断整轮 reload 影响其他任务
            log.error("任务处理器不存在, 跳过调度: {}", job.getJobName());
            return;
        }
        Runnable task = () -> {
            try {
                // ShedLock 7.x 的 Task 也是 void call(), lambda/方法引用同时兼容 Runnable 与 Task 两个重载,
                // 先赋值给 Runnable 局部变量由目标类型确定重载, 无需 (Runnable) 强转
                Runnable lockedTask = handler::execute;
                lockingTaskExecutor.executeWithLock(lockedTask, lockConfiguration(job.getJobName()));
            } catch (Exception e) {
                log.error("任务执行失败: {}", job.getJobName(), e);
            }
        };
        ScheduledFuture<?> future = taskScheduler.schedule(task, new CronTrigger(job.getCron()));
        scheduled.put(job.getJobName(), new ScheduledJob(job.getCron(), future));
        log.info("任务已调度: {} cron: {}", job.getJobName(), job.getCron());
    }

    /**
     * 取消任务: 停止后续调度并清理缓存; 未调度的任务静默跳过, 避免每轮 reload 刷无效日志
     */
    private void cancel(String jobName) {
        ScheduledJob job = scheduled.remove(jobName);
        if (job != null) {
            job.future().cancel(false);
            log.info("任务已取消: {}", jobName);
        }
    }

    private LockConfiguration lockConfiguration(String jobName) {
        return new LockConfiguration(Instant.now(), "job:" + jobName, LOCK_AT_MOST_FOR, LOCK_AT_MOST_FOR_UPDATE);
    }
}