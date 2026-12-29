> 用途：项目资料包总览、目录结构、技术栈与快速开始说明
> 所属模块：项目管理 / 全局
> 生成目的：反映清理与 M1/M8 合入后的真实状态，保持目录说明、启动命令与实际文件一致

# 跨端数据填报与可视化统计系统

《数字化系统开发课程设计》项目资料包。原整理时间：2026-12-19；清理、M1/M8 合入与实测：2026-12-28。

## 目录结构

```
跨端数据填报与可视化统计系统/
├── 01-报告/                  空目录，用于存放本次课程设计新报告
├── 02-后端-backend/          Spring Boot 2.7 + MyBatis 2.3 + MySQL 后端（已合入 M1/M8 代码）
├── 03-管理后台-admin-web/    Vue3 + Element Plus + ECharts PC 管理后台（已合入 M1/M8 页面）
├── 04-移动端-mobile-app/     UniApp + Vue3 移动端填报端（底盘，未改动）
├── 05-数据库-database/       空目录（建库脚本见 07 扩展脚本与后端 resources/db）
├── 06-文档/                  接口、数据库、运行与联调指南、扩展方向
├── 07-课程设计扩展/          扩展脚本、M1/M8 说明、截图、测试用例、报告增补章节
├── _清理前备份_20261228/     2026-12-28 清理前的旧报告与文档备份（只读）
├── README.md                 本总览
└── 文件清单.md               全量文件索引与归档规范
```

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 移动端 | UniApp + Vue3（Vue3 组合式 API） |
| PC 管理后台 | Vue3 + Vite + Vue Router 4 + Pinia + Element Plus + ECharts 5 + axios |
| 后端 | Spring Boot 2.7.18 + MyBatis 2.3.1 + JJWT 0.9.1 + Spring Validation + Spring AOP（M8 新增） |
| 数据库 | MySQL 8.0 |
| 认证 | JWT（请求头 `Authorization: Bearer <token>`） |

## 功能与业务闭环

1. 移动端登录后填报标题、内容并可选上传图片（`POST /api/report/submit`）。
2. PC 后台按审核状态分页查询填报数据（`GET /api/report/page`），管理员审核"通过/驳回"（`PUT /api/report/audit/{id}`）。
3. 统计面板用 ECharts 呈现：填报总量、待审核/已通过/已驳回、月度填报量柱状图、审核状态占比饼图、月度趋势折线图（`GET /api/report/stats`）。
4. **M1 个人中心**：右上角下拉进入「个人中心」，维护邮箱、上传头像（≤5MB 图片）、校验原密码后改密、退出登录清状态。
5. **M8 操作日志**：AOP 自动记录登录/填报/审核/头像/改密操作，管理员在「操作日志」页按操作人、操作描述筛选分页查看，只读不可删改。

## 快速开始

```bash
# 1) 初始化数据库（MySQL 8.0）：使用课程设计扩展脚本（含 M1/M8 新表与字段）
mysql -uroot -p < "07-课程设计扩展/数据库/数据库-课程设计扩展-init.sql"

# 2) 启动后端（后端代码已合入 M1/M8，直接启动即可）
cd 02-后端-backend && mvn spring-boot:run     # 默认 http://localhost:8080

# 3) 启动 PC 管理后台（依赖已安装可直接 npm run dev）
cd 03-管理后台-admin-web && npm install && npm run dev   # http://localhost:5173
```

> 若 8080 被其他程序占用（如本机 Steam 客户端），可换端口启动：
> 后端 `mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"`，
> 前端 `VITE_API_TARGET=http://localhost:8081 npm run dev`。数据库连接为 `application.yml` 中的 `root/123456`。

移动端：用 HBuilderX 打开 `04-移动端-mobile-app/`，运行到 H5 或微信开发者工具；
真机调试时把 `utils/request.js` 里的 `BASE_URL` 改为电脑局域网 IP。

默认测试账号（`07-课程设计扩展/数据库/数据库-课程设计扩展-init.sql` 初始化）：

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| admin | 123456 | ADMIN 管理员（可审核、可查看操作日志） |
| zhangsan | 123456 | USER 普通用户 |
| lisi | 123456 | USER 普通用户 |

> 原 README 写的 `123456` 与库中 MD5 实际对应的 `123456` 不符，已按 `AuthController` 校验逻辑更正；
> 如需重置：`UPDATE sys_user SET password = MD5('123456');`

## 当前状态与已知事项

- 上一门课《智能数据可视化技术》的旧报告及配套评分对照已于 2026-12-28 清理（原件备份在 `_清理前备份_20261228/`，并已移入系统回收站）；本次报告按《数字化系统开发课程设计》模板新写。
- **M1 个人中心与 M8 操作日志已合入 `02-后端-backend` 与 `03-管理后台-admin-web`**：后端 `mvn compile` 通过，前端 `npm run build` 通过；接口（curl）与页面（无头浏览器截图）均已实测，14 条测试用例全部通过，详见 `07-课程设计扩展/测试与截图/测试-M1与M8测试用例.md`。
- 报告增补素材（数据库章节、4.4 节 M1/M8、第 5 章测试）见 `07-课程设计扩展/文档与分工/报告增补-数据库与M1M8章节.md`；模块说明文档仍保留于 `07-课程设计扩展/M1-个人中心/`、`M8-操作日志/` 作为设计留档。
- `02-后端-backend/target/`、`02-后端-backend/uploads/`、`03-管理后台-admin-web/node_modules/`、`dist/` 为构建与运行产物，不纳入文件清单统计。
- 旧 Servlet 教学项目（原 `uniapp-edu-server`、`report-app/server`）与新架构冲突，未放入本资料包。
