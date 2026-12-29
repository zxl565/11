package com.report.entity;

import lombok.Data;

import java.util.Date;

/**
 * 系统操作日志实体类，对应数据表 sys_oper_log（M8）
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
