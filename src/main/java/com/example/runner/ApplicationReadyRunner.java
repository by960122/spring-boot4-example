package com.example.runner;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 应用就绪事件监听 Demo： 监听 {@link ApplicationReadyEvent}，在应用完全启动后执行一次初始化逻辑。
 * <p>
 * 触发时机：容器刷新完成 → ApplicationRunner/CommandLineRunner 执行完毕 → 发布 ApplicationReadyEvent。 即此回调触发时，所有 Bean 已初始化、Web
 * 服务器已开始接收请求，是"最晚"的启动回调点。
 * <p>
 * 典型使用场景：
 * <ol>
 *     <li>缓存预热：启动后主动加载热点数据到本地缓存/Redis，避免首批请求穿透到数据库；</li>
 *     <li>自检与健康检查：校验数据库连接、外部依赖（MQ、注册中心）可用性，失败可快速暴露问题；</li>
 *     <li>向外部系统注册：如注册到服务发现、上报启动信息、通知运维系统；</li>
 *     <li>延迟初始化：加载依赖运行时环境的配置（如动态规则、开关平台数据）；</li>
 *     <li>启动通知：发送"服务已启动"消息（钉钉/邮件），便于部署后确认。</li>
 * </ol>
 * <p>
 * 与 ApplicationRunner/CommandLineRunner 的取舍：
 * <ul>
 *     <li>需要解析启动参数（--key=value）→ 用 ApplicationRunner；</li>
 *     <li>只需"应用就绪后做点事" → 用本事件监听，语义更清晰，且天然支持多监听器按 @Order 排序；</li>
 *     <li>注意：监听器中抛异常不会中断启动流程（与 Runner 不同），需自行处理失败场景。</li>
 * </ul>
 */
@Slf4j
@Component
public class ApplicationReadyRunner {

    /**
     * 应用就绪回调：多个监听器之间可用 @Order 控制执行顺序（值越小越先执行）
     */
    @Order(1)
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("application ready: 应用已完全启动，可在此执行缓存预热、自检、外部注册等初始化逻辑");
    }
}