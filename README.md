# AI算命APP

第一阶段目标：构建 App 优先、前后端分离、第三方能力 Mock 的业务完整闭环。

## 技术栈

- Frontend: UniApp + Vue3 + Pinia
- Backend: Java 17 + Spring Boot 3 + Maven
- Database: MySQL 8
- Cache: Redis 7
- Runtime: Docker Compose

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

## 计划跟踪

所有任务状态维护在：

```text
docs/PROJECT_PLAN.md
```

执行任务前必须标记 `in_progress`，完成后标记 `completed` 并填写验证结果。
