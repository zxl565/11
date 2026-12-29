-- ============================================================
-- 用途：课程设计扩展数据库脚本（M1 个人中心 / M8 操作日志及全组预留表）
-- 所属模块：数据库 / 全局铺底（M1、M8 及全组模块共用）
-- 生成目的：在原有 init.sql 基础上补充 sys_user 扩展字段、sys_oper_log 表与组员预留表，
--           作为全组统一的建库脚本，并修正原脚本中“密码注释与实际 MD5 不一致”的问题
-- 说明：本脚本为完整可独立执行的初始化脚本（会重建 report_system 库）；
--       若已有库不想重建，可参考文件末尾“增量 ALTER 脚本”注释段手动升级
-- ============================================================
DROP DATABASE IF EXISTS report_system;
CREATE DATABASE report_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE report_system;

-- ------------------------------------------------------------
-- 1. 用户表：在原有基础上扩充个人中心字段（M1 使用）
-- ------------------------------------------------------------
CREATE TABLE sys_user (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '账号，唯一约束',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（MD5 加密存储）',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN 管理员 / USER 普通用户',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像相对路径，如 /uploads/avatar/xxx.png',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：1 启用 0 停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 填报数据表：补充分类、浏览量、逻辑删除字段（供 M2/M4 使用）
-- ------------------------------------------------------------
CREATE TABLE report_data (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
    title       VARCHAR(100) NOT NULL COMMENT '填报标题',
    content     VARCHAR(500) COMMENT '填报内容',
    image_url   VARCHAR(255) COMMENT '图片路径（文件上传后保存的相对路径）',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '审核状态：0 待审核 1 通过 2 驳回',
    category    VARCHAR(50)  DEFAULT '其他' COMMENT '填报分类（M2 多条件筛选使用）',
    view_count  INT          NOT NULL DEFAULT 0 COMMENT '浏览次数（详情页访问时自增）',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0 正常 1 已删除',
    user_id     INT          NOT NULL COMMENT '填报人ID',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '填报时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_report_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    INDEX idx_report_user (user_id),
    INDEX idx_report_time (create_time),
    INDEX idx_report_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='填报数据表';

-- ------------------------------------------------------------
-- 3. 系统操作日志表（M8 使用）
-- ------------------------------------------------------------
CREATE TABLE sys_oper_log (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
    user_id        INT          DEFAULT NULL COMMENT '操作人ID（未登录操作为空）',
    username       VARCHAR(50)  DEFAULT NULL COMMENT '操作人账号',
    operation      VARCHAR(100) NOT NULL COMMENT '操作描述，如 用户登录、提交填报、审核填报',
    method         VARCHAR(200) DEFAULT NULL COMMENT '目标方法：类名.方法名',
    request_url    VARCHAR(255) DEFAULT NULL COMMENT '请求 URL',
    request_method VARCHAR(10)  DEFAULT NULL COMMENT '请求方式：GET/POST/PUT/DELETE',
    params         TEXT         DEFAULT NULL COMMENT '请求参数（密码等敏感字段已脱敏）',
    ip             VARCHAR(64)  DEFAULT NULL COMMENT '客户端 IP',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '操作结果：1 成功 0 失败',
    error_msg      VARCHAR(500) DEFAULT NULL COMMENT '失败原因（异常信息）',
    cost_ms        BIGINT       DEFAULT 0 COMMENT '耗时（毫秒）',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_log_user (user_id),
    INDEX idx_log_time (create_time),
    INDEX idx_log_op (operation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- ------------------------------------------------------------
-- 4. 预留表：用户评价（M5 张子俊使用）
-- ------------------------------------------------------------
CREATE TABLE report_comment (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
    report_id   INT          NOT NULL COMMENT '填报数据ID',
    user_id     INT          NOT NULL COMMENT '评价人ID',
    username    VARCHAR(50)  DEFAULT NULL COMMENT '评价人账号（冗余便于展示）',
    rating      TINYINT      NOT NULL DEFAULT 5 COMMENT '评分：1-5 星',
    content     VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0 待审核 1 显示 2 已屏蔽',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    INDEX idx_comment_report (report_id),
    CONSTRAINT fk_comment_report FOREIGN KEY (report_id) REFERENCES report_data(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评价表（M5 预留）';

-- ------------------------------------------------------------
-- 5. 预留表：AI 对话历史（M6 吕金城使用）
-- ------------------------------------------------------------
CREATE TABLE ai_chat_log (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
    user_id     INT          NOT NULL COMMENT '提问用户ID',
    username    VARCHAR(50)  DEFAULT NULL COMMENT '提问用户账号',
    role        VARCHAR(20)  NOT NULL COMMENT '消息角色：user 用户 / assistant 助手',
    content     TEXT         NOT NULL COMMENT '对话内容',
    model       VARCHAR(50)  DEFAULT NULL COMMENT '调用模型名称，如 glm-4-flash',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '对话时间',
    INDEX idx_chat_user (user_id),
    INDEX idx_chat_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 对话历史表（M6 预留）';

-- ------------------------------------------------------------
-- 6. 初始化用户数据
--    密码明文均为 123456，对应 MD5：e10adc3949ba59abbe56e057f20f883e
--    （原脚本注释误写为“123456 的 MD5 值”，但该 MD5 实际对应 123456；本脚本与 README 已同步修正）
-- ------------------------------------------------------------
INSERT INTO sys_user (username, password, role, email, status) VALUES
('admin',    'e10adc3949ba59abbe56e057f20f883e', 'ADMIN', 'admin@example.com', 1),
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', 'USER',  'zhangsan@example.com', 1),
('lisi',     'e10adc3949ba59abbe56e057f20f883e', 'USER',  'lisi@example.com', 1);

-- ------------------------------------------------------------
-- 7. 初始化填报数据（覆盖三种审核状态，便于测试与可视化统计）
-- ------------------------------------------------------------
INSERT INTO report_data (title, content, status, category, user_id) VALUES
('一季度业务数据填报', '本季度业务量 128.5 万元', 1, '业务数据', 2),
('二季度业务数据填报', '本季度业务量 142.3 万元', 1, '业务数据', 2),
('三季度业务数据填报', '本季度业务量 136.8 万元', 1, '业务数据', 2),
('四季度业务数据填报', '本季度业务量 158.4 万元', 0, '业务数据', 2),
('设备巡检异常上报', '3 号产线设备温度异常', 0, '设备巡检', 3),
('物资采购申请', '申请采购办公耗材一批', 0, '物资采购', 3),
('会议纪要补报', '补充 11 月例会纪要', 2, '会议纪要', 3);

-- ------------------------------------------------------------
-- 8. 演示用操作日志（便于 M8 查询页首次截图；实际运行后由 AOP 切面自动写入）
-- ------------------------------------------------------------
INSERT INTO sys_oper_log (user_id, username, operation, method, request_url, request_method, params, ip, status, cost_ms) VALUES
(1, 'admin',    '用户登录', 'AuthController.login',        '/api/auth/login',       'POST', '[{"username":"admin","password":"******"}]', '127.0.0.1', 1, 18),
(2, 'zhangsan', '提交填报', 'ReportController.submit',     '/api/report/submit',    'POST', '[{"title":"一季度业务数据填报"}]',           '127.0.0.1', 1, 42),
(1, 'admin',    '审核填报', 'ReportController.audit',      '/api/report/audit/4',   'PUT',  '[{"status":1}]',                             '127.0.0.1', 1, 12);

-- ------------------------------------------------------------
-- 9. 验证查询
-- ------------------------------------------------------------
SELECT id, username, role, email, status FROM sys_user;
SELECT id, title, status, category, user_id FROM report_data ORDER BY id;
SELECT id, username, operation, request_url, status, create_time FROM sys_oper_log ORDER BY id;

-- ============================================================
-- 附：已有数据库不重建时的增量升级语句（按需取消注释执行）
-- ============================================================
-- USE report_system;
-- ALTER TABLE sys_user
--     ADD COLUMN avatar VARCHAR(255) DEFAULT NULL COMMENT '头像相对路径' AFTER role,
--     ADD COLUMN email VARCHAR(100) DEFAULT NULL COMMENT '邮箱' AFTER avatar,
--     ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：1 启用 0 停用' AFTER email,
--     ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER create_time;
-- ALTER TABLE report_data
--     ADD COLUMN category VARCHAR(50) DEFAULT '其他' COMMENT '填报分类' AFTER status,
--     ADD COLUMN view_count INT NOT NULL DEFAULT 0 COMMENT '浏览次数' AFTER category,
--     ADD COLUMN deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 正常 1 已删除' AFTER view_count,
--     ADD INDEX idx_report_user (user_id),
--     ADD INDEX idx_report_time (create_time),
--     ADD INDEX idx_report_status (status);
-- 其余新增表（sys_oper_log、report_comment、ai_chat_log）可直接执行上方对应 CREATE TABLE 语句。
