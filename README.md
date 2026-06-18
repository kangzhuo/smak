# AI算命APP

第一阶段目标：构建 App 优先、前后端分离、第三方能力 Mock 的业务完整闭环。

## 技术栈

- Frontend: UniApp + Vue3 + Pinia
- Backend: Java 17 + Spring Boot 3 + Maven
- Database: MySQL 8
- Cache: Redis 7
- Runtime: Docker Compose

## 环境要求

- **Java**: 17+（当前环境：Java 1.8，不满足）
- **Maven**: 3.9+（当前环境：未安装）
- **Docker**: 20.10+（当前环境：未安装）
- **Node.js**: 16/18/20 LTS（当前环境：v24.14.0，与 UniApp 不兼容）

## 本地启动

复制环境变量：

```bash
cp .env.example .env
```

启动基础服务和后端：

```bash
docker compose up --build
```

后端默认地址：

```text
http://localhost:8080
```

前端 H5 调试：

```bash
cd frontend
npm install
npm run dev:h5
```

## 验收流程

1. `docker compose up --build`
2. `cd frontend && npm install && npm run dev:h5`
3. 注册手机号账号
4. 完成任一测算
5. 查看历史并收藏
6. 查看黄历和择吉
7. 发送 AI 问答
8. 退出登录

完整验收清单请参考：[docs/ACCEPTANCE.md](./docs/ACCEPTANCE.md)

## 已知问题

- Java 版本过低（1.8），需要 Java 17
- Maven 未安装
- Docker 未安装
- Node.js v24 与 UniApp 不兼容，建议使用 Node.js 16/18/20 LTS

## 计划跟踪

所有任务状态维护在：

```text
docs/PROJECT_PLAN.md
```

执行任务前必须标记 `in_progress`，完成后标记 `completed` 并填写验证结果。
