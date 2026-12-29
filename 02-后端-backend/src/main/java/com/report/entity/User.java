package com.report.entity;

import lombok.Data;

import java.util.Date;

/**
 * 用户实体类，对应数据表 sys_user
 */
@Data
public class User {

    private Integer id;
    private String username;
    private String password;
    private String role;        // ADMIN / USER
    private String avatar;      // 头像相对路径 /uploads/avatar/xxx.png
    private String email;       // 邮箱
    private Integer status;     // 1 启用 0 停用
    private Date createTime;
    private Date updateTime;
}
