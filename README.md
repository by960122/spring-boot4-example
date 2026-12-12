# spring-boot4-example

Spring Boot 4 示例项目,演示以下特性:

- **Spring Boot 4.2.0** + **Java 21**(Record、compact constructor 等新特性)
- **动态多数据源**(baomidou dynamic-datasource,主备切换)
- **MyBatis** 注解式 CRUD 与自定义 TypeHandler
- **全局异常处理** 与统一响应结构
- **参数校验**(Jakarta Validation)
- **HTTPS**(自签名证书)
- **请求处理链路**:Gzip 解压 → 请求体可重复读 → 鉴权拦截器
- **启动任务**:`ApplicationReadyEvent` 就绪回调
- **数据库驱动的动态定时任务**:sys_job 表配置 cron,ShedLock 分布式锁,Java 21 虚拟线程调度

## 技术栈

| 组件 | 版本 | 说明 |
|---|---|---|
| Spring Boot | 4.2.0 | 父 POM 管理 |
| Java | 21 | `maven.compiler.release=21` |
| MyBatis Starter | 4.1.0 | 注解式 Mapper |
| dynamic-datasource | 4.6.0 | `dynamic-datasource-spring-boot4-starter` |
| ShedLock | 7.12.0 | 分布式锁(`shedlock-spring` + `shedlock-provider-jdbc-template`) |
| MySQL Connector | 9.7.0 | |
| Lombok | - | 实体类简化 |

## 项目结构

```
spring-boot4-example
├── doc
│   ├── init.sql              # 建库建表脚本(mysql_master / mysql_slave,含 sys_job / shedlock)
│   └── http_test.http        # 接口测试请求(IDE HTTP Client)
├── src/main/java/com/example
│   ├── SpringBoot4ExampleApplication.java   # 启动类(@EnableScheduling)
│   ├── config
│   │   ├── FilterConfig.java                # Filter 注册与顺序控制
│   │   ├── SchedulerConfig.java             # ShedLock 锁提供者 / 锁执行器配置(调度器由虚拟线程配置自动装配)
│   │   └── WebMvcConfig.java                # 拦截器注册
│   ├── filter
│   │   ├── GzipRequestFilter.java           # Gzip 请求体解压(最先执行)
│   │   ├── UnGzipRequestWrapper.java        # 解压包装器(构造时解压 body)
│   │   ├── RepeatableRequestFilter.java     # JSON 请求体可重复读缓存
│   │   ├── RepeatableRequestWrapper.java    # 明文缓存包装器
│   │   └── CachedBodyRequestWrapper.java    # 公共基类:byte[] 缓存 + 可重复读流逻辑
│   ├── interceptor
│   │   └── AuthInterceptor.java             # Authorization 鉴权 + 耗时日志
│   ├── runner
│   │   └── ApplicationReadyRunner.java      # ApplicationReadyEvent 启动回调
│   ├── cron
│   │   ├── JobHandler.java                  # 任务处理器 SPI 接口
│   │   ├── DynamicJobScheduler.java         # 数据库驱动的动态任务调度器
│   │   ├── SyncUserJob.java                 # 示例任务:同步用户
│   │   └── ClearLogJob.java                 # 示例任务:清理日志
│   ├── controller
│   │   └── Controller.java                  # REST 接口
│   ├── service
│   │   └── PeopleService.java               # @DS 动态数据源切换
│   ├── mapper
│   │   ├── PeopleMapper.java                # MyBatis Mapper
│   │   └── JobMapper.java                   # sys_job 查询(@DS("master"))
│   ├── handler
│   │   └── StringListTypeHandler.java       # 逗号分隔字符串 <-> List<String>
│   ├── model
│   │   ├── People.java                      # 数据库实体
│   │   ├── SysJob.java                      # sys_job 实体
│   │   ├── Result.java                      # 统一响应(泛型 Record)
│   │   ├── request/UserRequest.java         # 请求 Record(含校验注解)
│   │   └── response/UserResponse.java       # 响应 Record
│   ├── exception
│   │   ├── CustomException.java             # 自定义业务异常
│   │   └── GlobalExceptionHandler.java      # @RestControllerAdvice 全局异常处理
│   └── constant
│       └── GlobalResponseEnum.java          # 响应码枚举
├── src/main/resources
│   ├── application.yaml     # 数据源 / MyBatis / Jackson / HTTPS 配置
│   ├── logback.xml          # 日志:控制台 + 滚动文件(./log/)
│   └── keystore.p12         # 自签名证书
└── src/test/java            # 上下文加载测试
```

## 快速开始

### 1. 初始化数据库

执行 `doc/init.sql`,会创建 `mysql_master` 和 `mysql_slave` 两个库,各含一张 `people` 表并插入一条种子数据;主库中还会创建动态任务相关的 `sys_job` 表(含两条示例任务)与 ShedLock 的 `shedlock` 锁表。

> 数据库连接信息(地址、账号、密码)在 `src/main/resources/application.yaml` 的 `spring.datasource.dynamic` 下,按本地环境修改。样例工程为便于运行保留了明文密码,实际项目请通过环境变量或配置中心注入,勿将真实密码提交到仓库。

### 2. 启动应用

```bash
mvn spring-boot:run
```

应用以 **HTTPS** 运行在 **7443** 端口(自签名证书,客户端需信任或跳过校验)。

### 3. 接口列表

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/ping` | 否 | 健康检查,返回 `pong` |
| POST | `/user` | 是 | 创建用户,演示 `@Valid` 参数校验(失败返回 400 + 统一错误结构) |
| GET | `/master` | 是 | 从主库查询 people |
| GET | `/slave` | 是 | 从备库查询 people |

除 `/ping` 外均需携带 `Authorization` 请求头(值任意非空即可,拦截器只做存在性校验),否则返回 401 + 统一错误结构。

请求示例见 `doc/http_test.http`。注意 Jackson 配置了 `SNAKE_CASE` 命名策略,请求体字段需用蛇形命名(如 `user_name`)。

## 关键设计说明

### 统一响应结构

所有接口返回 `Result<T>`(Record 实现):

```json
{ "code": 200, "message": "OK", "data": null }
```

响应码定义在 `GlobalResponseEnum`:SUCCESS(200)、PARAMETER_ERROR(400)、AUTHORIZATION_FAIL(401)、SYSTEM_ERROR(500)。

### 全局异常处理

`GlobalExceptionHandler` 统一捕获:

- `CustomException` — 业务异常,按枚举中的状态码返回(`Result.of(枚举, message)`,保证 HTTP 状态与 body 中 code 一致)
- `BindException` / `ConstraintViolationException` — 参数校验失败,返回 400 并拼接字段错误信息。Spring 6 起 `MethodArgumentNotValidException` 继承 `BindException`,一个 `BindException` 处理器即可同时覆盖 `@RequestBody + @Valid` 与表单绑定两种场景
- `Exception` — 兜底,返回 500

### 动态数据源

`PeopleService` 的方法通过 `@DS("master")` / `@DS("slave")` 注解切换数据源,配置见 `application.yaml`(`primary: master`,`strict: false`)。

### TypeHandler

`StringListTypeHandler` 将数据库中逗号分隔的字符串(如 `master,master`)映射为 `List<String>`,在 `PeopleMapper.selectById` 的 `@Results` 中引用。

### 请求处理链路(Filter → Interceptor)

请求依次经过以下组件,顺序由 `FilterConfig` 中的 `order` 显式控制:

```
请求 → GzipRequestFilter(解压) → RepeatableRequestFilter(缓存 body)
     → AuthInterceptor(鉴权) → Controller
```

1. **Gzip 解压**(`GzipRequestFilter` + `UnGzipRequestWrapper`):请求头 `Content-Encoding: gzip` 时,将请求体解压为明文并缓存为可重复读的包装器。order 最高,保证后续组件拿到的是解压后的明文。
2. **请求体可重复读**(`RepeatableRequestFilter` + `RepeatableRequestWrapper`):Servlet 请求体 InputStream 只能消费一次,若拦截器提前读 body(验签、日志),下游 `@RequestBody` 将读到空内容。该过滤器对 JSON 请求把 body 缓存为 `byte[]`,`getInputStream()` 每次基于缓存新建流,实现多次读取。两个包装器的流逻辑统一在公共基类 `CachedBodyRequestWrapper` 中实现,子类只负责算出 body(明文 / Gzip 解压)。
3. **鉴权拦截器**(`AuthInterceptor`):校验 `Authorization` 头是否存在,缺失则抛 `CustomException`(401);`afterCompletion` 中记录请求耗时。`WebMvcConfig` 中注册,排除 `/ping`、`/error`。

### 启动任务(ApplicationReadyEvent)

`ApplicationReadyRunner` 监听 `ApplicationReadyEvent`,在应用完全启动后(所有 Bean 初始化、Web 服务器就绪)执行一次初始化逻辑,适用于缓存预热、自检、外部系统注册等场景。与 `ApplicationRunner` 的取舍:需要解析启动参数用 `ApplicationRunner`,否则用事件监听,语义更清晰。

### 数据库驱动的动态定时任务

任务定义存放在主库 `sys_job` 表中(`job_name` 唯一),无需重启应用即可增删改任务、调整 cron。整体由三部分组成:

| 组件 | 职责 |
|---|---|
| `DynamicJobScheduler` | 每 30 秒扫描 `sys_job`,与内存中已注册任务做 diff:新增则调度、cron 变化则重建、删除或 `enable=0` 则取消 |
| `JobHandler` | 任务处理器 SPI,业务方实现 `execute()` 并以 `@Component("任务名")` 注册,Bean 名即 `sys_job.job_name` |
| ShedLock | 集群环境下保证同一任务同一时刻只有一个实例执行(锁表 `shedlock`,锁名 `job:{jobName}`) |

**调度与执行链路:**

```
@Scheduled(fixedDelay=30s) reload()
  → JobMapper.findAllCrons()(@DS("master") 固定读主库)
  → diff:新增 schedule / cron 变更重建 / 删除或禁用 cancel
  → taskScheduler.schedule(task, new CronTrigger(cron))
  → 触发时 lockingTaskExecutor.executeWithLock(lockedTask, ...)(lockedTask 为 Runnable 局部变量)
```

**关键设计点:**

- **虚拟线程调度**:无需手动声明调度器 Bean,`application.yaml` 中一行 `spring.threads.virtual.enabled: true`(Boot 3.2+)即自动装配基于虚拟线程的 `SimpleAsyncTaskScheduler`,Tomcat 请求处理也同步切换到虚拟线程;每个任务每次执行都在虚拟线程上运行,无池大小限制,任务内阻塞 IO 不占用平台线程。代价是失去自定义线程名前缀,如需保留可放开 `SchedulerConfig` 中注释掉的 `jobTaskScheduler` Bean。
- **避免 synchronized pinning**:`reload()` 用 `ReentrantLock` 而非 `synchronized`——Java 21 上虚拟线程进入 `synchronized` 后执行阻塞 IO(此处为 JDBC 查询)会钉住载体线程,JEP 491 到 JDK 24 才解决。
- **数据源固定主库**:`JobMapper` 标注 `@DS("master")`,任务配置只读主库,避免主从延迟导致刚插入的任务定义读不到。
- **锁参数**:`lockAtMostFor = 2min`(锁最长持有时间,任务超时后锁自动释放,需大于任务最长执行时间)、`lockAtMostForUpdate = 5s`(数据库更新锁的语句超时)。本工程手动调用 `executeWithLock` 加锁,不使用 `@SchedulerLock` 注解,因此无需 `@EnableSchedulerLock`。
- **异常处理**:任务执行异常在调度器内捕获并记录日志,不会中断后续调度(虚拟线程中未捕获异常会静默丢失,必须显式 catch);`sys_job` 配置了不存在的处理器名时只跳过该任务并记录错误,不影响其他任务的调度。
- **ShedLock 重载歧义**:ShedLock 7.x 的 `executeWithLock` 同时有 `Runnable` 与 `Task` 重载,且 `Task` 也是 `void call()`,lambda 与方法引用都同时兼容两者、无法直接消除歧义。先赋值给 `Runnable` 局部变量(目标类型确定重载)再传入即可,无需 `(Runnable)` 强转。

**新增一个任务只需两步:**

1. 实现 `JobHandler` 并注册为 Spring Bean,Bean 名即任务名:

   ```java
   @Component("myJob")
   public class MyJob implements JobHandler {
       @Override
       public void execute() {  }
   }
   ```

2. 向 `sys_job` 插入配置(或修改现有行):

   ```sql
   insert into mysql_master.sys_job (job_name, cron, enable) values ('myJob', '0/30 * * * * ?', 1);
   ```

最多 30 秒后任务自动生效;将 `enable` 置 0 或修改 `cron` 同样会自动生效,删除行则取消任务。示例见 `SyncUserJob`、`ClearLogJob` 及 `doc/init.sql` 中的种子数据。
