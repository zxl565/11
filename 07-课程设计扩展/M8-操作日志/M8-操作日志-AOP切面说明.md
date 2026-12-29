> 用途：M8 系统操作日志模块的 AOP 切面、注解与后端接口设计说明
> 所属模块：M8 系统操作日志（功能负责人：王永康）
> 生成目的：提供可直接复制进 report-system-backend 的完整代码与接入位置，实现关键操作自动留痕、密码脱敏与管理员只读分页查询，支撑报告 4.4 节与第 5 章测试

# M8 操作日志 — AOP 切面后端说明

## 一、设计思路

1. 自定义注解 `@OperLog` 标注需要记录的方法（登录、填报提交、审核、改密、上传头像等）；
2. `OperLogAspect` 以 `@Around("@annotation(com.report.annotation.OperLog)")` 环绕拦截，记录操作人、操作描述、请求 URL、请求方式、脱敏参数、IP、状态、耗时、异常信息；
3. 业务方法正常返回则 `status=1`（若返回 `Result` 且业务码非 200 则记 `status=0` 并写入 `msg`），抛出异常则记 `status=0` 并继续向上抛出；
4. 日志入库失败不影响主业务（`try/catch` 吞掉日志插入异常）；
5. 日志表仅提供插入与查询，没有任何更新、删除接口，前端页面亦无删改按钮，保证日志只读审计。

## 二、接入位置（复制到 02-后端-backend 对应路径）

| 动作 | 文件 | 说明 |
| --- | --- | --- |
| 修改 | `pom.xml` | 增加 `spring-boot-starter-aop` 依赖 |
| 新增 | `src/main/java/com/report/annotation/OperLog.java` | 自定义日志注解 |
| 新增 | `src/main/java/com/report/entity/SysOperLog.java` | 日志实体（对应 `sys_oper_log` 表） |
| 新增 | `src/main/java/com/report/mapper/OperLogMapper.java` | 日志插入、分页查询、计数 |
| 新增 | `src/main/java/com/report/aspect/OperLogAspect.java` | AOP 切面 |
| 新增 | `src/main/java/com/report/controller/OperLogController.java` | 管理员只读日志分页接口 |
| 修改（可选） | `AuthController.java`、`ReportController.java` | 在需要留痕的方法上加 `@OperLog`（片段见第五节） |

## 三、完整代码

### 3.1 `pom.xml`（在 `<dependencies>` 中新增）

```xml
        <!-- AOP 切面：系统操作日志（M8） -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-aop</artifactId>
        </dependency>
```

### 3.2 `annotation/OperLog.java`（新增）

```java
package com.report.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 系统操作日志注解：标注在 Controller 方法上，由 OperLogAspect 自动记录
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /** 操作描述，例如：用户登录、提交填报、审核填报 */
    String value() default "";

    /** 是否记录请求参数（密码类字段会自动脱敏） */
    boolean saveParams() default true;
}
```

### 3.3 `entity/SysOperLog.java`（新增）

```java
package com.report.entity;

import lombok.Data;

import java.util.Date;

/**
 * 系统操作日志实体类，对应数据表 sys_oper_log
 */
@Data
public class SysOperLog {

    private Long id;
    private Integer userId;        // 操作人 ID，未登录可为空
    private String username;       // 操作人账号
    private String operation;      // 操作描述
    private String method;         // 类名.方法名
    private String requestUrl;     // 请求地址
    private String requestMethod;  // 请求方式
    private String params;         // 请求参数（已脱敏）
    private String ip;             // 客户端 IP
    private Integer status;        // 1 成功 0 失败
    private String errorMsg;       // 失败原因
    private Long costMs;           // 耗时（毫秒）
    private Date createTime;       // 操作时间
}
```

### 3.4 `mapper/OperLogMapper.java`（新增）

```java
package com.report.mapper;

import com.report.entity.SysOperLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作日志数据访问层：只提供插入与查询，保证日志只读不可篡改
 */
@Mapper
public interface OperLogMapper {

    /**
     * 插入一条操作日志（切面调用）
     */
    @Insert("INSERT INTO sys_oper_log " +
            "(user_id, username, operation, method, request_url, request_method, params, ip, status, error_msg, cost_ms, create_time) " +
            "VALUES (#{userId}, #{username}, #{operation}, #{method}, #{requestUrl}, #{requestMethod}, #{params}, #{ip}, #{status}, #{errorMsg}, #{costMs}, #{createTime})")
    int insert(SysOperLog log);

    /**
     * 分页查询日志：可按操作人、操作描述模糊筛选，按时间倒序
     */
    @Select("<script>" +
            "SELECT id, user_id, username, operation, method, request_url, request_method, params, ip, status, error_msg, cost_ms, create_time " +
            "FROM sys_oper_log " +
            "<where>" +
            "  <if test=\"username != null and username != ''\"> AND username LIKE CONCAT('%', #{username}, '%') </if>" +
            "  <if test=\"operation != null and operation != ''\"> AND operation LIKE CONCAT('%', #{operation}, '%') </if>" +
            "</where> " +
            "ORDER BY id DESC LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<SysOperLog> findByPage(@Param("username") String username,
                                @Param("operation") String operation,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    /**
     * 统计符合条件的日志总数（分页用）
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_oper_log " +
            "<where>" +
            "  <if test=\"username != null and username != ''\"> AND username LIKE CONCAT('%', #{username}, '%') </if>" +
            "  <if test=\"operation != null and operation != ''\"> AND operation LIKE CONCAT('%', #{operation}, '%') </if>" +
            "</where>" +
            "</script>")
    long count(@Param("username") String username,
               @Param("operation") String operation);
}
```

### 3.5 `aspect/OperLogAspect.java`（新增）

```java
package com.report.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.report.annotation.OperLog;
import com.report.common.Result;
import com.report.entity.SysOperLog;
import com.report.entity.User;
import com.report.mapper.OperLogMapper;
import com.report.mapper.UserMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 操作日志切面：拦截标注 @OperLog 的方法，自动记录操作人、参数、IP、耗时与结果
 */
@Aspect
@Component
public class OperLogAspect {

    @Resource
    private OperLogMapper operLogMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Around("@annotation(com.report.annotation.OperLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        // 解析方法上的注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog operLog = method.getAnnotation(OperLog.class);

        SysOperLog log = new SysOperLog();
        log.setOperation(operLog != null ? operLog.value() : "");
        log.setMethod(method.getDeclaringClass().getSimpleName() + "." + method.getName());

        // 当前请求：URL、方式、IP
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attrs == null ? null : attrs.getRequest();
        if (request != null) {
            log.setRequestUrl(request.getRequestURI());
            log.setRequestMethod(request.getMethod());
            log.setIp(getIp(request));
        }

        // 操作人：JwtInterceptor 已把 userId 放入请求属性
        Integer userId = request == null ? null : (Integer) request.getAttribute("userId");
        String username = null;
        if (userId != null) {
            log.setUserId(userId);
            User user = userMapper.findById(userId);
            if (user != null) {
                username = user.getUsername();
            }
        }
        // 登录接口没有 userId，从参数 Map 中提取 username
        Object[] args = joinPoint.getArgs();
        if (username == null) {
            for (Object arg : args) {
                if (arg instanceof Map) {
                    Object u = ((Map<?, ?>) arg).get("username");
                    if (u instanceof String) {
                        username = (String) u;
                        break;
                    }
                }
            }
        }
        log.setUsername(username == null ? "匿名" : username);
        log.setParams(operLog != null && operLog.saveParams() ? buildParams(args) : "");
        log.setStatus(1);

        try {
            Object result = joinPoint.proceed();
            // 业务返回失败码（如密码错误 400）也记为失败
            if (result instanceof Result) {
                Result<?> r = (Result<?>) result;
                if (r.getCode() != null && r.getCode() != 200) {
                    log.setStatus(0);
                    log.setErrorMsg(r.getMsg());
                }
            }
            return result;
        } catch (Throwable e) {
            log.setStatus(0);
            String msg = e.getMessage();
            log.setErrorMsg(msg != null && msg.length() > 500 ? msg.substring(0, 500) : msg);
            throw e;
        } finally {
            log.setCostMs(System.currentTimeMillis() - start);
            log.setCreateTime(new Date());
            try {
                operLogMapper.insert(log);
            } catch (Exception ignore) {
                // 日志写入失败不影响业务主流程
            }
        }
    }

    /**
     * 构造请求参数 JSON：跳过文件、请求/响应对象；对 key 含 password 的字段脱敏
     */
    private String buildParams(Object[] args) {
        List<Object> values = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null || arg instanceof MultipartFile
                    || arg instanceof HttpServletRequest
                    || arg instanceof HttpServletResponse) {
                continue;
            }
            values.add(arg);
        }
        try {
            String json = objectMapper.writeValueAsString(values);
            json = json.replaceAll("(\"[^\"]*[Pp]assword[^\"]*\"\\s*:\\s*)\"[^\"]*\"", "$1\"******\"");
            return json.length() > 2000 ? json.substring(0, 2000) + "...(已截断)" : json;
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 获取客户端 IP：优先 X-Forwarded-For 第一个地址
     */
    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int comma = ip.indexOf(',');
            return comma > 0 ? ip.substring(0, comma).trim() : ip.trim();
        }
        return request.getRemoteAddr();
    }
}
```

### 3.6 `controller/OperLogController.java`（新增）

```java
package com.report.controller;

import com.report.common.PageResult;
import com.report.common.Result;
import com.report.entity.SysOperLog;
import com.report.mapper.OperLogMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 操作日志查询接口（仅管理员，只读）
 */
@RestController
@RequestMapping("/api/operlog")
public class OperLogController {

    @Resource
    private OperLogMapper operLogMapper;

    /**
     * 分页查询操作日志（仅 ADMIN）
     * 路径：GET /api/operlog/page?pageNum=1&pageSize=10&username=&operation=
     */
    @GetMapping("/page")
    public Result<PageResult<SysOperLog>> page(@RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize,
                                               @RequestParam(required = false) String username,
                                               @RequestParam(required = false) String operation,
                                               HttpServletRequest request) {
        // 权限校验：仅管理员可访问
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return Result.fail(403, "无权限访问操作日志");
        }
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        int offset = (pageNum - 1) * pageSize;

        List<SysOperLog> list = operLogMapper.findByPage(username, operation, offset, pageSize);
        long total = operLogMapper.count(username, operation);
        return Result.ok(new PageResult<>(total, list));
    }
}
```

## 四、技能点说明（答辩用）

- **为什么用 AOP**：日志属于横切关注点，若在每个 Controller 手写插入日志会重复代码、侵入业务；`@Around` 环绕通知可在不修改业务逻辑的前提下统一记录耗时、状态与异常。
- **只读审计**：`OperLogMapper` 只有 `insert` 与查询，没有 `update`/`delete`；Controller 只有 `GET /page`，从代码层面杜绝日志被篡改。
- **脱敏**：`buildParams` 用正则把 key 含 `password` 的字段值替换为 `******`，避免明文密码入库。
- **登录操作如何取到操作人**：登录接口在 `JwtInterceptor` 白名单内没有 `userId`，切面从方法参数 `Map` 中取 `username`；其他接口直接读 `request.getAttribute("userId")` 再查 `sys_user` 补账号。

## 五、给业务方法加注解（接入片段，可选但推荐）

`AuthController.java`：

```java
import com.report.annotation.OperLog;
// ...
@OperLog(value = "用户登录")
@PostMapping("/login")
public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
```

`ReportController.java`：

```java
import com.report.annotation.OperLog;
// ...
@OperLog(value = "提交填报")
@PostMapping(value = "/submit", ...)
public Result<Void> submit(...) { ... }

@OperLog(value = "审核填报")
@PutMapping("/audit/{id}")
public Result<Void> audit(...) { ... }
```

`UserProfileController.java`（M1）：

```java
@OperLog(value = "上传头像")
@PostMapping(value = "/avatar", ...)
public Result<Map<String, String>> uploadAvatar(...) { ... }

@OperLog(value = "修改密码", saveParams = false)
@PutMapping("/password")
public Result<Void> updatePassword(...) { ... }
```

> `修改密码` 建议 `saveParams = false`：即使切面有脱敏，也不把密码相关参数写进日志更稳妥。

## 六、调试与验收

1. 重新编译启动后端（`mvn spring-boot:run`）；
2. 登录一次 → 查询 `sys_oper_log` 应新增一条 `operation=用户登录`，`params` 中密码为 `******`；
3. 管理员调用 `GET /api/operlog/page` → 返回 `{ total, list }`；用 `zhangsan` 的 Token 调用 → `code=403, msg=无权限访问操作日志`；
4. 审核一条填报 → 日志新增 `operation=审核填报`，含 `requestUrl=/api/report/audit/{id}` 与耗时 `costMs`；
5. 按 `username=admin`、`operation=审核` 筛选 → 列表只返回匹配记录。
