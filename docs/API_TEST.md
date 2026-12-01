# API 测试说明

本文档描述如何使用 curl 测试本次需求的全部接口，并指导 AI 执行测试、生成测试报告。

## 1. 准备

依赖：`curl`、`python3`（或 `python`）、Java 17、Node.js 20+。MySQL 模式还需要 Docker。

### 方式 A：MySQL 模式（推荐）

```bash
docker compose up -d
cd server/qa-service-user
./mvnw spring-boot:run
```

服务默认监听 `http://localhost:8080`，phpMyAdmin 监听 `http://localhost:8082`（账号 `root`，密码 `rootpass`）。MySQL 容器对宿主机暴露 `3307` 端口（容器内仍为 3306），对应 `qa-service-user` 的 `qa.datasource.url` 默认端口。

### 方式 B：无 Docker 的内存模式

```bash
QA_DATA_MODE=memory ./server/qa-service-user/mvnw \
  -f server/qa-service-user/pom.xml spring-boot:run
```

该模式使用与 MySQL 相同的种子数据，仅用于验证接口行为，不写入数据库。

## 2. 执行 curl 测试

在项目根目录执行：

```bash
bash docs/curl-tests.sh
```

自定义服务地址或数据模式：

```bash
BASE_URL=http://localhost:8080 QA_DATA_MODE=memory bash docs/curl-tests.sh
```

脚本会自动：

1. 调用 14 个 curl 用例，覆盖所有业务接口和主要异常场景。
2. 校验 HTTP 状态码、关键响应字段、数组长度以及密码哈希是否泄露。
3. 生成或覆盖 `docs/TEST_REPORT.md`。
4. 存在失败用例时以非零状态退出。

## 3. 接口与用例对照

| 接口 | 正常用例 | 异常用例 |
|---|---|---|
| `GET /actuator/health` | 健康检查返回 UP | - |
| `GET /api/doctors` | 返回 5 名医生，且不含密码哈希 | - |
| `GET /api/doctors/active` | 返回 4 名在线医生 | - |
| `POST /api/doctors/login` | `dr-zhang-wei / 123456` 返回 Token | 错误密码返回 401 |
| `POST /api/auth/register` | 时间戳用户名注册成功并自动登录 | 重复用户名返回 409 |
| `POST /api/auth/login` | `patient_demo / 123456` 返回 Token；注册账号也能登录 | 错误密码返回 401 |
| `GET /api/auth/me` | 携带 Token 返回当前用户 | 无 Token / 退出后返回 401 |
| `POST /api/auth/logout` | 退出成功并返回提示 | - |

## 4. 手工 curl 示例

```bash
curl -sS http://localhost:8080/api/doctors

curl -sS -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"patient_demo","password":"123456"}'

TOKEN=$(curl -sS -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"patient_demo","password":"123456"}' | python3 -c 'import json,sys; print(json.load(sys.stdin)["token"])')

curl -sS http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer $TOKEN"
```

## 5. 指导 AI 执行测试并生成报告

可将以下提示词交给 AI：

```text
请阅读 docs/API_TEST.md。先确认 qa-service-user 已启动（优先 MySQL 模式，无 Docker 时用 QA_DATA_MODE=memory），
然后运行 docs/curl-tests.sh，检查 docs/TEST_REPORT.md 是否所有用例通过。
若有失败，请根据接口响应定位后端或脚本问题并修复，重新执行直到全部通过；
最后在回复中给出通过数/失败数、覆盖的接口清单和报告路径。
```

AI 完成标准：

- 脚本退出码为 0。
- `docs/TEST_REPORT.md` 中失败数为 0。
- 报告包含全部 7 个业务接口及异常场景。
- 未修改脚本以绕过失败断言；修复的是实现问题或环境问题。
