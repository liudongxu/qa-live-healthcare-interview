# 设计文档

## 1. 架构

```text
浏览器 (Vue 3)
  ├─ Home.vue            首页中英文切换 + 医生卡片（来自 API）
  ├─ Doctors.vue         医生列表（来自 API）
  ├─ PatientLogin.vue    患者注册/登录
  ├─ DoctorLogin.vue     医生登录（来自 API）
  └─ src/api/*           fetch 客户端，自动附带患者 Bearer Token
        │ HTTP JSON
        ▼
qa-service-user (Spring Boot 3.5.7 / Java 17)
  ├─ DoctorController    /api/doctors/**
  ├─ AuthController      /api/auth/**
  ├─ Service             校验、密码校验、Token 签发
  └─ Store               JDBC（默认 MySQL） / 内存（QA_DATA_MODE=memory）
        │
        ▼
MySQL 8.4 (qa_healthcare)  +  phpMyAdmin 5.2
```

## 2. 数据库设计

### doctors

| 字段 | 类型 | 说明 |
|---|---|---|
| id | VARCHAR(64) PK | 医生 ID，如 doc001 |
| username | VARCHAR(64) UNIQUE | 登录名 |
| password_hash | VARCHAR(200) | PBKDF2 哈希，接口不返回 |
| name / name_en | VARCHAR(100) | 中英文姓名 |
| title / title_en | VARCHAR(100) | 中英文职称 |
| department / department_en | VARCHAR(100) | 中英文科室 |
| avatar | VARCHAR(500) | 头像 URL |
| experience / experience_en | VARCHAR(100) | 中英文经验描述 |
| specialties / specialties_en | VARCHAR(500) | 逗号分隔专长 |
| is_active | TINYINT(1) | 是否开放诊室 |

### patient_users

| 字段 | 类型 | 说明 |
|---|---|---|
| id | VARCHAR(64) PK | 患者 ID |
| username | VARCHAR(64) UNIQUE | 登录名 |
| password_hash | VARCHAR(200) | PBKDF2 哈希 |
| display_name | VARCHAR(100) | 页面展示名 |
| birthday / phone | VARCHAR | 可选资料 |
| created_at | DATETIME | 创建时间 |

### auth_tokens

| 字段 | 类型 | 说明 |
|---|---|---|
| token | VARCHAR(128) PK | Bearer Token |
| user_id / username | VARCHAR(64) | 关联患者 |
| expires_at | DATETIME | 过期时间 |
| created_at | DATETIME | 签发时间 |

初始化脚本：`server/qa-service-user/src/main/resources/db/init.sql`。服务启动时还会用 `CREATE TABLE IF NOT EXISTS` 保证表结构存在，并在空表时写入种子数据。

## 3. API 设计

| 方法 | 路径 | 请求体 | 成功响应 | 说明 |
|---|---|---|---|---|
| GET | `/api/doctors` | - | `DoctorDto[]` | 全部医生 |
| GET | `/api/doctors/active` | - | `DoctorDto[]` | 开放诊室医生 |
| POST | `/api/doctors/login` | `{username,password}` | `{token,doctor}` | 医生登录 |
| POST | `/api/auth/register` | `{username,password,displayName,birthday?,phone?}` | `{token,user}` | 注册并登录 |
| POST | `/api/auth/login` | `{username,password}` | `{token,user}` | 患者登录 |
| GET | `/api/auth/me` | Header `Authorization: Bearer <token>` | `PatientUserDto` | 恢复会话 |
| POST | `/api/auth/logout` | Header `Authorization: Bearer <token>` | `{message}` | 退出登录 |
| GET | `/actuator/health` | - | `{status:"UP"}` | 健康检查 |

错误响应统一格式：`{"status":400,"error":"Bad Request","message":"..."}`。

## 4. 关键流程

### 患者登录
1. 用户在 `/login` 提交用户名密码。
2. `AuthService.login` 查库并校验 PBKDF2 哈希。
3. 生成随机 Token，写入 `auth_tokens`，返回 Token 与用户信息。
4. 前端把 Token 写入 `localStorage`，把用户映射为 `Patient` 写入 store，跳转 `/consultation`。
5. 刷新页面时 `App.vue` 调用 `store.restoreSession()`，通过 `/api/auth/me` 恢复。

### 医生数据联调
1. `App.vue` 挂载时调用 `store.loadDoctors()`。
2. 医生页与首页读取 `store.state.doctors`，不再读取 `doctor-user-list.json`。
3. 首页英文模式下从医生 DTO 的 `nameEn` 等字段取值，缺失时回退中文。

## 5. 配置

```properties
qa.data.mode=mysql                 # 或 memory
qa.datasource.url=jdbc:mysql://localhost:3307/qa_healthcare?...   # 宿主机端口，容器内仍为 3306
qa.datasource.username=qa_user
qa.datasource.password=qa_pass
qa.auth.token-ttl-hours=24
```

前端 `.env`：

```env
VITE_API_BASE_URL=http://localhost:8080
```

## 6. 部署与验证

```bash
docker compose up -d
cd server/qa-service-user && ./mvnw spring-boot:run
cd web/qa-web && npm ci && npm run dev
```

无 Docker 环境可执行：

```bash
QA_DATA_MODE=memory ./server/qa-service-user/mvnw \
  -f server/qa-service-user/pom.xml spring-boot:run
bash docs/curl-tests.sh
```
