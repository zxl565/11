package com.report.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 系统操作日志注解：标注在 Controller 方法上，由 OperLogAspect 自动记录（M8）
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
