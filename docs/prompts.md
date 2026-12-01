# 提示词记录（项目全流程）

本文件按开发时间顺序记录从空仓库到最终交付所使用的 AI Coding 提示词，覆盖项目脚手架、工具集安装、需求定义、特性开发、运行联调、测试文档和最终修正全过程。

## 记录说明

- **原文**：来自本机 CodeBuddy 会话记录的用户输入，逐字保留（截图、超长报错以说明代替）。
- **还原**：早期阶段（2025-11 ~ 2026-04）的会话记录未随工作区留存，根据对应提交的产物还原等价提示词，仅用于重现流程。
- 原版本 `docs/prompts.md` 中按模块拆分的「现状梳理 / 分支与数据库编排 / 后端实现 / 前端实现」等十余条提示词是事后归纳，并非当时实际输入，已删除。特性开发实际只输入了 **一条** 主提示词，任务规划和拆分由 AI 在会话内部完成。

## 阶段 1：项目脚手架（2025-11-02 ~ 2025-11-03，还原）

对应提交：`bd06ffc Start repository`、`282e84e 重新构建项目结构`、`23bf43b 添加 .gitkeep`。

```text
使用 vite-vue-ts 模板创建 web 前端项目，包含首页、关于、问诊、医生列表、医生登录、医生诊室页面，
使用本地 JSON 文件存放医生、患者和问题数据，配置 Vue Router 和 Pinia store。
```

```text
把前端项目移动到 web/qa-web 目录，并在 web、server 下创建 qa-service-user、qa-service-question、qa-service-statistic 服务的占位目录。
```

对应提交：`18c4bbc 初始化 qa-service-user 模块`、`b1f9afa 将 spring-boot-starter 替换为 spring-boot-starter-web`、`e7f8c08 初始化 qa-service-question 模块`、`53c307d 添加 CORS 配置和 Actuator 支持到 qa-service-user`。

```text
根据 _TRAINING_ASSETS/qa-service-user.zip 初始化 server/qa-service-user Spring Boot 模块，
保留 Maven Wrapper、Java 17 和基础包结构，并把 spring-boot-starter 替换为 spring-boot-starter-web。
```

```text
根据 _TRAINING_ASSETS/qa-service-question.zip 初始化 server/qa-service-question Spring Boot 模块。
```

```text
在 qa-service-user 中添加 CORS 配置和 Actuator 支持，暴露 health、info、metrics 等端点，并配置应用信息。
```

## 阶段 2：AI 工程化工具集安装（2026-01-20，原文）

对应提交：`e92f18f 添加上下文构建工具包和任务规划执行工具包`、`9741310 添加基本工具集的安装文档和操作说明`、`6e3a2f9 Add PRD and task management templates for feature planning`。以下为各 `INSTALL.md` 中规定的标准安装提示词。

```text
Follow instructions in .asdm/toolsets/context-builder/INSTALL.md
```

```text
Follow the instructions in .asdm/toolsets/context-builder/actions/asdm-context-build.md
```

```text
Follow instructions in .asdm/toolsets/task-planner-executor/INSTALL.md
```

```text
Follow instructions in .asdm/toolsets/basic-tools/INSTALL.md
```

```text
根据 .asdm/toolsets/prd-builder/spec 中的 feature-prd-spec.md、task-prd-spec.md、feature-list.md、task-list.md 模板，
在仓库中落地 PRD 与任务管理模板，并将原 task-planner-executor 工具集重命名为 prd-builder。
```

## 阶段 3：需求定义（2026-02-03、2026-04-01，还原）

对应提交：`748e4db docs: 添加面试要求的README文件`、`4094c55 docs: 更新面试流程和需求列表`。

```text
在仓库根目录添加 README.md，写入面试要求：fork 项目到自己的 GitHub 账号，创建特性分支完成开发，
包含首页中英文切换、医生数据迁移到 MySQL 与 phpMyAdmin、curl 接口测试、api.md 文档，
并说明全部过程必须使用 AI Coding 提示词完成。
```

```text
更新 README.md 的需求列表：新增「为问诊用户提供用户名密码登录方式」需求，
要求编写 PRD 模板与 PRD 文档并指导 AI 完成开发；
测试要求改为覆盖所有接口，交付物增加 /docs/prompts.md，面试时间改为 1 天。
```

## 阶段 4：特性开发（2026-12-02，原文）

对应提交：`72074ac feat: implement i18n, mysql doctors and patient auth`。本次三项需求（首页中英文切换、医生数据 MySQL 化、患者用户名密码登录）以及全部代码、文档、curl 测试，均由下面**一条**提示词驱动完成：

```text
@"c:/Users/liudongxu/Desktop/qa-live-healthcare-interview/README.md"  参考这个需求完成这个功能开发
```

AI 在该会话内部自行完成仓库现状分析、分支 `feature/i18n-doctors-mysql-auth` 创建、任务拆分、前后端实现、文档编写和 curl 测试脚本编写；期间用户未再逐条输入子提示词。

## 阶段 5：运行、联调与排错（2026-12-02，原文）

按会话顺序记录。

```text
@"c:/Users/liudongxu/Desktop/qa-live-healthcare-interview/server"  把这个放在一个父工程里面，一下可以打开多个项目
```

```text
@"c:/Users/liudongxu/Desktop/qa-live-healthcare-interview/web/qa-web"  启动这个项目
```


贴入 Spring Boot 启动失败日志（`UnsatisfiedDependencyException`，根因为 `database` Bean 初始化失败，MySQL 未连接），要求定位并修复。

```text
按 docker-compose.yml 来跑，需要先安装 Docker Desktop，然后在仓库根目录执行 docker compose up -d
```

```text
如果端口占用，可以改docker下面的MySQL端口
```

贴入 PowerShell 报错：`docker : 无法将"docker"项识别为 cmdlet、函数、脚本文件或可运行程序的名称`。

```text
直接安装Docker Desktop
```

贴入 `docker compose up -d` 报错：`failed to resolve reference "docker.io/library/mysql:8.4" ... EOF`（镜像拉取失败）。


贴入 `docker info | Select-String "Registry Mirrors"` 报错：`failed to connect to the docker API at npipe:////./pipe/docker_engine`（Docker 守护进程未运行）。另附两张截图反馈 Docker Desktop 镜像源配置界面，要求给出可照做的操作步骤。



## 阶段 6：测试与文档核对（2026-12-02，原文）

```text
@"c:/Users/liudongxu/Desktop/qa-live-healthcare-interview/docs/API_TEST.md" @README.md:25-26
```

查看 `docs/API_TEST.md` 与 README 第 25-26 行测试要求的对应关系，确认文档覆盖「使用 curl 构建所有接口的测试」和「提供 API_TEST.md 指导 AI 完成测试并生成报告」。

`docs/API_TEST.md` 第 5 节内置的、用于指导 AI 执行测试并生成报告的提示词：

```text
请阅读 docs/API_TEST.md。先确认 qa-service-user 已启动（优先 MySQL 模式，无 Docker 时用 QA_DATA_MODE=memory），
然后运行 docs/curl-tests.sh，检查 docs/TEST_REPORT.md 是否所有用例通过。
若有失败，请根据接口响应定位后端或脚本问题并修复，重新执行直到全部通过；
最后在回复中给出通过数/失败数、覆盖的接口清单和报告路径。
```

## 阶段 7：本文件修正（原文）

```text
@README.md   @"c:/Users/liudongxu/Desktop/qa-live-healthcare-interview/docs/prompts.md"  现在的提示出不准确，是要重头开发这个项目的所有流程提示词
```

据此将原版本（仅覆盖最终特性开发、且含有未实际输入的归纳提示词）替换为上述覆盖项目全生命周期的记录。
