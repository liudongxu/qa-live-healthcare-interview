# Feature PRD: 问诊用户用户名密码登录

**Feature ID**: FEAT-2026-1202-LOGIN
**Created Date**: 2026-12-02
**Status**: COMPLETED
**Language**: zh

## 1. 概述

### 1.1 功能摘要

当前问诊流程通过“姓名 + 生日”识别用户，无法区分真实账号，也没有凭据安全存储。本特性为问诊用户提供基于用户名和密码的注册、登录、会话恢复和退出能力，并提供演示账号供验收使用。医生登录保持独立入口，但医生凭据同时迁移到 MySQL，避免前端明文 JSON 存储密码。

受益用户：需要保存问诊身份、跨页面保持登录状态的患者；需要统一管理用户与医生数据的运营/开发人员。

### 1.2 目标

- 患者可使用用户名密码注册并登录，登录后进入问诊页面。
- 刷新页面后能凭 Token 恢复会话，退出后 Token 失效。
- 密码不明文存储，接口对非法输入和重复注册给出明确错误。
- 医生列表与医生凭据从 MySQL 读取，不再依赖前端 JSON。

## 2. 用户故事

### Story 1

**作为** 问诊患者
**我希望** 使用用户名和密码登录
**以便** 在不同页面和刷新后保持同一问诊身份

**验收标准**：
- 输入 `patient_demo / 123456` 可登录并进入问诊页。
- 错误密码返回 401，页面显示“用户名或密码错误”。
- 登录后导航栏显示患者姓名，可退出登录。

### Story 2

**作为** 新患者
**我希望** 用用户名注册账号
**以便** 获得可重复使用的问诊身份

**验收标准**：
- 用户名 3-30 位字母、数字或下划线，密码不少于 6 位。
- 注册成功后自动登录并返回 Token。
- 重复用户名返回 409。

### Story 3

**作为** 系统维护者
**我希望** 医生与患者账号存放在 MySQL
**以便** 通过 phpMyAdmin 管理且前端不再内置明文密码

**验收标准**：
- `docker compose up -d` 后自动创建三张表并初始化 5 名医生、1 名演示患者。
- `GET /api/doctors` 返回医生列表，响应中不含 `passwordHash`。

## 3. 功能需求

### REQ-001
- **描述**：提供 `POST /api/auth/register`，创建患者账号并自动签发 Token。
- **优先级**：High
- **关联故事**：Story 2

### REQ-002
- **描述**：提供 `POST /api/auth/login`，校验用户名密码并返回 Token 与用户信息。
- **优先级**：High
- **关联故事**：Story 1

### REQ-003
- **描述**：提供 `GET /api/auth/me` 与 `POST /api/auth/logout`，支持会话恢复和退出。
- **优先级**：High
- **关联故事**：Story 1

### REQ-004
- **描述**：密码使用 PBKDF2-HMAC-SHA256 + 随机盐 + 120000 次迭代存储，接口不返回哈希值。
- **优先级**：High
- **关联故事**：Story 1, Story 3

### REQ-005
- **描述**：提供 `GET /api/doctors`、`GET /api/doctors/active`、`POST /api/doctors/login`，前端医生页和医生登录改为调用接口。
- **优先级**：High
- **关联故事**：Story 3

### REQ-006
- **描述**：首页语言切换仅影响首页文案；英文状态下医生姓名、职称、科室、经验、专长使用接口返回的英文候选字段。
- **优先级**：Medium
- **关联故事**：Story 3

## 4. 非功能需求

### 4.1 性能
- 医生列表接口在单库查询下应一次性返回，不逐条查询医生详情。
- PBKDF2 迭代次数固定为 120000，避免弱哈希同时避免登录超过 1 秒。

### 4.2 安全
- 禁止明文密码入库；禁止接口响应包含密码哈希。
- Token 为随机字符串，服务端记录过期时间，默认 24 小时。
- 登录失败统一返回“用户名或密码错误”，不暴露用户是否存在。

### 4.3 可扩展性
- 存储层通过 `qa.data.mode` 切换 `mysql` / `memory`，便于本地验证与后续迁移。
- 医生数据模型预留中英文双字段，首页国际化不需要再改数据库结构。

### 4.4 可靠性
- 数据库未启动时接口返回统一 500 错误信息，前端提示加载失败并允许重试。
- 过期 Token 自动清理，退出后再次访问 `/api/auth/me` 返回 401。

## 5. 技术要求

### 5.1 架构约束
- 后端沿用 Spring Boot 3.5.7 / Java 17，新增 JDBC 直连，不引入 JPA 以减少依赖。
- 前端沿用 Vue 3 + TypeScript + Ant Design Vue，不新增状态管理库。

### 5.2 依赖
- MySQL 8.4 与 phpMyAdmin 5.2（docker-compose）。
- MySQL JDBC Driver 8.3.0。
- JDK 17、Node.js 20+、curl、python3（仅测试脚本使用）。

### 5.3 限制
- 本特性只做首页国际化；其他页面保持中文。
- Token 存储在服务端表 `auth_tokens`，未使用分布式缓存或多实例共享会话之外的方案。

## 6. 成功标准

- `mvn compile` 与 `npm run build` 均成功。
- curl 脚本覆盖 7 个业务接口，全部用例通过并生成 `docs/TEST_REPORT.md`。
- 首页切换英文后标题、按钮、统计标签、诊室文案和医生信息全部变为英文，切回中文恢复。
- phpMyAdmin 可见 `doctors`、`patient_users`、`auth_tokens` 三张表。

## 7. 任务拆分步骤

| 任务 ID | 名称 | 输入 | 输出 | 验收标准 | 依赖 |
|---|---|---|---|---|---|
| T1 | 环境编排 | README 需求 | `docker-compose.yml`、`init.sql` | 能创建 MySQL/phpMyAdmin 与三张表 | 无 |
| T2 | 数据模型与种子数据 | 现有 `doctor-user-list.json` | `model/*`、`SeedData` | 5 名医生含中英文字段，密码为哈希 | T1 |
| T3 | 医生接口 | 数据模型 | `DoctorController` 等 | 列表/活跃列表/登录接口可访问 | T2 |
| T4 | 患者认证接口 | 数据模型 | `AuthController` 等 | 注册/登录/me/logout 可访问 | T2 |
| T5 | 前端 API 与 store | 接口定义 | `src/api/*`、`store/index.ts` | 医生与患者状态来自接口 | T3,T4 |
| T6 | 首页国际化 | 语言资源 | `src/locales/*`、`Home.vue` | 右上角下拉切换即时生效 | T5 |
| T7 | 登录页面 | PRD | `PatientLogin.vue`、路由、导航 | 可注册/登录/退出 | T4,T5 |
| T8 | 测试与报告 | 接口清单 | `curl-tests.sh`、`TEST_REPORT.md` | 全部接口有用例且报告生成 | T3,T4 |

## 8. 实现备注

- `QA_DATA_MODE=memory` 时不连接 MySQL，使用同一份种子数据，便于无 Docker 环境执行自动化测试；默认 `mysql`。
- 医生登录原有本地明文校验已删除，避免医生数据迁库后前端仍保留旧密码副本。
- 首页医生卡片的英文文本优先使用 `nameEn/titleEn/departmentEn/experienceEn/specialtiesEn`，为空时回退中文。

## 9. 风险与缓解

### 风险 1
- **描述**：本机没有 Docker，无法验证真实 MySQL 容器。
- **影响**：Medium
- **缓解措施**：提供 `memory` 模式跑完整接口测试，并在报告中明确说明；MySQL DDL 与 compose 文件按标准写法交付，需在有 Docker 环境执行。

### 风险 2
- **描述**：PBKDF2 计算造成登录延迟。
- **影响**：Low
- **缓解措施**：固定 120000 次迭代，实测单次校验在百毫秒级。

### 风险 3
- **描述**：测试重复注册导致用户名冲突。
- **影响**：Low
- **缓解措施**：脚本使用时间戳生成唯一用户名，并额外验证重复注册返回 409。

## 10. 附录

### 10.1 参考
- `README.md` 技术要求与测试要求
- `.asdm/toolsets/prd-builder/spec/feature-prd-spec.md`

### 10.2 术语
- Token：服务端签发并存储的 Bearer 凭据。
- memory 模式：不依赖 MySQL 的本地验收数据模式。
