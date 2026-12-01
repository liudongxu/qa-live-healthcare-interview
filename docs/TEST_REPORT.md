# API 测试报告

- 执行时间：2026-12-02 01:34:14 +0800
- 服务地址：`http://localhost:8080`
- 数据模式：`mysql`
- 生成方式：`docs/curl-tests.sh`

## 结果汇总

- 用例总数：14
- 通过：14
- 失败：0

## 测试明细

| # | 用例 | 接口 | 结果 | 说明 |
|---:|---|---|---|---|
| 1 | 健康检查 | `GET /actuator/health` | PASS | HTTP 200；服务状态=UP |
| 2 | 医生列表 | `GET /api/doctors` | PASS | HTTP 200；医生数量=5；首位医生=doc001；密码哈希 未泄露 |
| 3 | 在线医生列表 | `GET /api/doctors/active` | PASS | HTTP 200；在线医生数量=4 |
| 4 | 医生登录-成功 | `POST /api/doctors/login` | PASS | HTTP 200；医生 Token 已返回；医生用户名=dr-zhang-wei |
| 5 | 医生登录-错误密码 | `POST /api/doctors/login` | PASS | HTTP 401；错误状态码=401 |
| 6 | 患者注册-成功 | `POST /api/auth/register` | PASS | HTTP 200；注册 Token 已返回；注册用户名=apitest1796146442 |
| 7 | 患者注册-重复用户名 | `POST /api/auth/register` | PASS | HTTP 409；冲突状态码=409 |
| 8 | 患者登录-成功 | `POST /api/auth/login` | PASS | HTTP 200；患者 Token 已返回；患者用户名=patient_demo |
| 9 | 恢复会话-成功 | `GET /api/auth/me` | PASS | HTTP 200；当前用户=patient_demo |
| 10 | 恢复会话-缺少 Token | `GET /api/auth/me` | PASS | HTTP 401；鉴权状态码=401 |
| 11 | 患者登录-错误密码 | `POST /api/auth/login` | PASS | HTTP 401；错误状态码=401 |
| 12 | 注册账号登录 | `POST /api/auth/login` | PASS | HTTP 200；注册账号 Token 已返回 |
| 13 | 退出登录 | `POST /api/auth/logout` | PASS | HTTP 200；退出消息=已退出登录 |
| 14 | 退出后会话失效 | `GET /api/auth/me` | PASS | HTTP 401；失效状态码=401 |

## 覆盖范围

医生列表、在线医生列表、医生登录、患者注册、患者登录、恢复会话、退出登录，以及对应的鉴权/冲突/错误密码异常场景。

## 备注

本次使用 MySQL 数据模式，docker-compose 创建的数据库作为数据源。
