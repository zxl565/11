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
 * 操作日志切面：拦截标注 @OperLog 的方法，自动记录操作人、参数、IP、耗时与结果（M8）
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
