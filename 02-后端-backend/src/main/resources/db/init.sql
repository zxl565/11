-- ===========================================
-- 跨端数据填报与可视化统计系统 数据库初始化脚本
-- 数据库：MySQL 8.0
-- ===========================================
DROP DATABASE IF EXISTS report_system;
CREATE DATABASE report_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE report_system;

-- 用户表：存储账号与角色（ADMIN 管理员 / USER 普通用户）
CREATE TABLE sys_user (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '账号，唯一约束',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（MD5 加密存储）',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN/USER',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 填报数据表：存储业务填报数据与审核状态
CREATE TABLE report_data (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
    title       VARCHAR(100) NOT NULL COMMENT '填报标题',
    content     VARCHAR(500) COMMENT '填报内容',
    image_url   VARCHAR(255) COMMENT '图片路径（文件上传后保存的相对路径）',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '审核状态：0待审核 1通过 2驳回',
    user_id     INT          NOT NULL COMMENT '填报人ID',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '填报时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_report_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='填报数据表';

-- 初始化用户数据（密码均为 123456 的 MD5 值）
INSERT INTO sys_user (username, password, role) VALUES
('admin',    'e10adc3949ba59abbe56e057f20f883e', 'ADMIN'),
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', 'USER'),
('lisi',     'e10adc3949ba59abbe56e057f20f883e', 'USER');

-- 初始化填报数据（覆盖三种审核状态，便于测试与可视化统计）
INSERT INTO report_data (title, content, status, user_id) VALUES
('一季度业务数据填报', '本季度业务量 128.5 万元', 1, 2),
('二季度业务数据填报', '本季度业务量 142.3 万元', 1, 2),
('三季度业务数据填报', '本季度业务量 136.8 万元', 1, 2),
('四季度业务数据填报', '本季度业务量 158.4 万元', 0, 2),
('设备巡检异常上报', '3 号产线设备温度异常', 0, 3),
('物资采购申请', '申请采购办公耗材一批', 0, 3),
('会议纪要补报', '补充 11 月例会纪要', 2, 3);

-- 验证
SELECT id, username, role FROM sys_user;
SELECT id, title, status, user_id FROM report_data ORDER BY id;
