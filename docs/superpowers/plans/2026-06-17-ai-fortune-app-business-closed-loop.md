# AI算命APP业务完整闭环 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一个 App 优先、前后端分离、后端模块化单体、第三方能力 Mock 的 AI 算命 APP 第一阶段业务完整闭环。

**Architecture:** 前端使用 UniApp + Vue3 提供 App 优先体验，并保留 H5 调试能力。后端使用 Spring Boot 3 模块化单体，按 auth、user、calc、lunar、chat、favorite、adapter、common 划分，外部 AI/OCR/语音能力通过 Adapter 接口隔离并使用 Mock 实现。MySQL 8 持久化用户、测算记录、收藏和问答记录，Redis 7 作为后续缓存、限流和 token 失效扩展基础。

**Tech Stack:** Java 17、Spring Boot 3、Maven、Spring Web、Spring Security、Spring Validation、Spring Data JPA、Flyway、MySQL 8、Redis 7、JWT、BCrypt、Docker Compose、UniApp、Vue3、Vite、Pinia。

## Global Constraints

- 第一阶段不接入真实 Qwen 或其他大模型调用。
- 第一阶段不接入真实 RAG 向量检索。
- 第一阶段不接入真实 OCR 识别。
- 第一阶段不接入真实语音识别、语音合成、语音唤醒。
- 第一阶段不实现短信验证码登录。
- 认证方式为手机号 + 密码登录。
- 外部智能能力全部通过 Adapter 接口隔离，并提供 Mock 实现。
- 后端采用模块化单体，不采用微服务。
- 测算记录统一保存到 `calc_records` 表，不为每种测算单独建表。
- 前端以 App 体验优先，保留 H5 调试能力。
- 黄历第一阶段使用稳定 Mock/规则数据，不承诺真实历法精确性。
- 每个开发任务开始前必须更新 `docs/PROJECT_PLAN.md` 中对应任务状态为 `in_progress`。
- 每个开发任务完成后必须更新 `docs/PROJECT_PLAN.md` 中对应任务状态为 `completed`，并填写完成情况、验证方式和接手提示。
- 开发中发现的新任务、缺陷、阻塞项必须追加到 `docs/PROJECT_PLAN.md` 的“新增任务”或“待解决问题 / 阻塞项”。
- 当前目录初始化时不是 git 仓库；执行 Task 1 时创建 git 仓库后，后续任务按计划提交 commit。

---

## File Structure Map

### Repository root

- Create: `README.md` — 项目说明、启动方式、验收流程。
- Create: `.env.example` — Docker Compose 和后端本地运行环境变量示例。
- Create: `.gitignore` — Java、Node、UniApp、IDE、构建产物忽略规则。
- Create: `docker-compose.yml` — MySQL、Redis、后端服务编排。
- Modify: `docs/PROJECT_PLAN.md` — 实时计划跟踪，所有任务必须持续更新。
- Existing: `docs/superpowers/specs/2026-06-17-ai-fortune-app-business-closed-loop-design.md` — 已确认设计规格。
- Create: `docs/superpowers/plans/2026-06-17-ai-fortune-app-business-closed-loop.md` — 本实施计划。

### Backend

- Create: `backend/pom.xml` — Maven 依赖和构建配置。
- Create: `backend/Dockerfile` — 后端容器构建。
- Create: `backend/src/main/resources/application.yml` — Spring 配置。
- Create: `backend/src/main/resources/db/migration/V1__init_schema.sql` — 初始数据库结构。
- Create: `backend/src/main/java/com/smak/app/SmakApplication.java` — 后端启动类。
- Create: `backend/src/main/java/com/smak/app/common/api/ApiResponse.java` — 统一响应。
- Create: `backend/src/main/java/com/smak/app/common/api/ErrorCode.java` — 统一错误码。
- Create: `backend/src/main/java/com/smak/app/common/exception/BusinessException.java` — 业务异常。
- Create: `backend/src/main/java/com/smak/app/common/exception/GlobalExceptionHandler.java` — 全局异常处理。
- Create: `backend/src/main/java/com/smak/app/common/security/JwtTokenProvider.java` — JWT 签发与解析。
- Create: `backend/src/main/java/com/smak/app/common/security/JwtAuthenticationFilter.java` — JWT 过滤器。
- Create: `backend/src/main/java/com/smak/app/common/security/SecurityConfig.java` — Spring Security 配置。
- Create: `backend/src/main/java/com/smak/app/common/security/CurrentUser.java` — Controller 当前用户参数注解。
- Create: `backend/src/main/java/com/smak/app/common/security/CurrentUserArgumentResolver.java` — 当前用户注入实现。
- Create: `backend/src/main/java/com/smak/app/user/*` — 用户实体、仓库、服务、控制器、DTO。
- Create: `backend/src/main/java/com/smak/app/auth/*` — 注册、登录、退出、当前用户接口。
- Create: `backend/src/main/java/com/smak/app/adapter/*` — AI/OCR/语音 Adapter 接口与 Mock 实现。
- Create: `backend/src/main/java/com/smak/app/calc/*` — 六类测算、历史记录、结果结构。
- Create: `backend/src/main/java/com/smak/app/favorite/*` — 收藏业务。
- Create: `backend/src/main/java/com/smak/app/lunar/*` — 黄历业务。
- Create: `backend/src/main/java/com/smak/app/chat/*` — AI 问答业务。
- Create: `backend/src/test/java/com/smak/app/**` — 后端单元测试和 WebMvc 测试。

### Frontend

- Create: `frontend/package.json` — 前端依赖和脚本。
- Create: `frontend/vite.config.js` — UniApp/Vite 配置。
- Create: `frontend/src/App.vue` — App 根组件。
- Create: `frontend/src/main.js` — 应用启动和 Pinia 注册。
- Create: `frontend/src/pages.json` — UniApp 页面与 tabBar 配置。
- Create: `frontend/src/manifest.json` — UniApp App 配置。
- Create: `frontend/src/styles/theme.scss` — 传统中国风主题变量和基础样式。
- Create: `frontend/src/api/request.js` — 请求封装、Token 注入、401 跳转。
- Create: `frontend/src/api/auth.js`、`calc.js`、`lunar.js`、`chat.js`、`favorite.js`、`user.js` — API 模块。
- Create: `frontend/src/stores/user.js` — 用户登录态。
- Create: `frontend/src/stores/settings.js` — 字体、语音、深色模式设置。
- Create: `frontend/src/utils/validators.js` — 手机号、密码、表单校验。
- Create: `frontend/src/components/BaseCard.vue`、`BaseButton.vue`、`ResultSection.vue`、`EmptyState.vue` — 通用组件。
- Create: `frontend/src/pages/auth/login.vue`、`register.vue` — 登录注册。
- Create: `frontend/src/pages/home/index.vue` — 首页。
- Create: `frontend/src/pages/calc/*.vue` — 六类测算、结果页、历史页。
- Create: `frontend/src/pages/lunar/index.vue`、`jiri.vue` — 黄历。
- Create: `frontend/src/pages/chat/index.vue` — 问答。
- Create: `frontend/src/pages/profile/*.vue` — 我的、收藏、设置。

---

## Task 1: Initialize Repository, Runtime, and Tracking

**Files:**
- Create: `.gitignore`
- Create: `.env.example`
- Create: `README.md`
- Create: `docker-compose.yml`
- Modify: `docs/PROJECT_PLAN.md`
- Create: `backend/pom.xml`
- Create: `backend/Dockerfile`
- Create: `backend/src/main/java/com/smak/app/SmakApplication.java`
- Create: `backend/src/main/resources/application.yml`
- Create: `frontend/package.json`
- Create: `frontend/vite.config.js`
- Create: `frontend/src/main.js`
- Create: `frontend/src/App.vue`
- Create: `frontend/src/pages.json`
- Create: `frontend/src/manifest.json`

**Interfaces:**
- Consumes: confirmed spec at `docs/superpowers/specs/2026-06-17-ai-fortune-app-business-closed-loop-design.md`.
- Produces: runnable backend skeleton on port `8080`, frontend skeleton with `npm run dev:h5`, Docker Compose foundation for MySQL, Redis, and backend.

- [ ] **Step 1: Mark task in progress in project plan**

Edit `docs/PROJECT_PLAN.md`:

```markdown
| T-001 | in_progress | 工程基础 | 初始化仓库、运行环境、后端和前端骨架 | 正在创建根目录配置、后端骨架、前端骨架和 Docker Compose | 先确认本地 Java、Maven、Node、Docker 可用 |
```

Move `T-001` into “实施中任务”:

```markdown
| T-001 | 2026-06-17 | `.gitignore`, `.env.example`, `README.md`, `docker-compose.yml`, `backend/`, `frontend/` | 当前任务只建立可启动骨架，不实现业务接口 |
```

- [ ] **Step 2: Initialize git if absent**

Run:

```bash
git status
```

Expected if absent:

```text
fatal: not a git repository (or any of the parent directories): .git
```

Then run:

```bash
git init
git status --short
```

Expected:

```text
?? AI算命APP_PRD.md
?? UI设计文档_测字功能.md
?? docs/
?? 平台架构设计文档.md
```

- [ ] **Step 3: Create `.gitignore`**

Create `.gitignore`:

```gitignore
# OS
.DS_Store
Thumbs.db

# IDE
.idea/
.vscode/
*.iml

# Logs
*.log
logs/

# Java / Maven
backend/target/
backend/.mvn/wrapper/maven-wrapper.jar

# Node / UniApp
frontend/node_modules/
frontend/dist/
frontend/unpackage/
frontend/.hbuilderx/

# Env
.env
*.local

# Docker data
data/
```

- [ ] **Step 4: Create `.env.example`**

Create `.env.example`:

```dotenv
MYSQL_DATABASE=smak
MYSQL_USER=smak
MYSQL_PASSWORD=smak_password
MYSQL_ROOT_PASSWORD=root_password
REDIS_PASSWORD=redis_password
JWT_SECRET=replace-with-at-least-32-characters-secret
SPRING_PROFILES_ACTIVE=dev
BACKEND_PORT=8080
```

- [ ] **Step 5: Create root `docker-compose.yml`**

Create `docker-compose.yml`:

```yaml
services:
  mysql:
    image: mysql:8.4
    container_name: smak-mysql
    environment:
      MYSQL_DATABASE: ${MYSQL_DATABASE:-smak}
      MYSQL_USER: ${MYSQL_USER:-smak}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD:-smak_password}
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD:-root_password}
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
    command: ["--character-set-server=utf8mb4", "--collation-server=utf8mb4_unicode_ci"]
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 10

  redis:
    image: redis:7.2
    container_name: smak-redis
    command: ["redis-server", "--requirepass", "${REDIS_PASSWORD:-redis_password}"]
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "-a", "${REDIS_PASSWORD:-redis_password}", "ping"]
      interval: 10s
      timeout: 5s
      retries: 10

  backend:
    build:
      context: ./backend
    container_name: smak-backend
    environment:
      SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-dev}
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/${MYSQL_DATABASE:-smak}?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
      SPRING_DATASOURCE_USERNAME: ${MYSQL_USER:-smak}
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_PASSWORD:-smak_password}
      SPRING_DATA_REDIS_HOST: redis
      SPRING_DATA_REDIS_PORT: 6379
      SPRING_DATA_REDIS_PASSWORD: ${REDIS_PASSWORD:-redis_password}
      APP_JWT_SECRET: ${JWT_SECRET:-replace-with-at-least-32-characters-secret}
    ports:
      - "${BACKEND_PORT:-8080}:8080"
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy

volumes:
  mysql-data:
  redis-data:
```

- [ ] **Step 6: Create backend Maven project**

Create `backend/pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
        <relativePath/>
    </parent>

    <groupId>com.smak</groupId>
    <artifactId>ai-fortune-app</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <name>ai-fortune-app</name>
    <description>AI fortune app business closed loop backend</description>

    <properties>
        <java.version>17</java.version>
        <jjwt.version>0.12.6</jjwt.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-mysql</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 7: Create backend entrypoint and config**

Create `backend/src/main/java/com/smak/app/SmakApplication.java`:

```java
package com.smak.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmakApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmakApplication.class, args);
    }
}
```

Create `backend/src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: ai-fortune-app
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/smak?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai}
    username: ${SPRING_DATASOURCE_USERNAME:smak}
    password: ${SPRING_DATASOURCE_PASSWORD:smak_password}
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false
    properties:
      hibernate:
        format_sql: true
  flyway:
    enabled: true
    locations: classpath:db/migration
  data:
    redis:
      host: ${SPRING_DATA_REDIS_HOST:localhost}
      port: ${SPRING_DATA_REDIS_PORT:6379}
      password: ${SPRING_DATA_REDIS_PASSWORD:redis_password}

app:
  jwt:
    secret: ${APP_JWT_SECRET:replace-with-at-least-32-characters-secret}
    expires-in-seconds: 604800
```

Create `backend/Dockerfile`:

```dockerfile
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/ai-fortune-app-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

- [ ] **Step 8: Create frontend skeleton**

Create `frontend/package.json`:

```json
{
  "name": "smak-ai-fortune-app",
  "version": "0.1.0",
  "private": true,
  "scripts": {
    "dev:h5": "uni -p h5",
    "build:h5": "uni build -p h5"
  },
  "dependencies": {
    "@dcloudio/uni-app": "latest",
    "@dcloudio/uni-components": "latest",
    "@dcloudio/uni-h5": "latest",
    "@dcloudio/uni-ui": "latest",
    "pinia": "latest",
    "vue": "^3.4.0"
  },
  "devDependencies": {
    "@dcloudio/vite-plugin-uni": "latest",
    "vite": "^6.0.0"
  }
}
```

Create `frontend/vite.config.js`:

```javascript
import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

export default defineConfig({
  plugins: [uni()],
  server: {
    host: '0.0.0.0',
    port: 5173
  }
})
```

Create `frontend/src/main.js`:

```javascript
import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import './styles/theme.scss'

export function createApp() {
  const app = createSSRApp(App)
  app.use(createPinia())
  return { app }
}
```

Create `frontend/src/App.vue`:

```vue
<script setup>
</script>

<style lang="scss">
page {
  background: #FDF5E6;
  color: #2C1810;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
}
</style>
```

Create `frontend/src/pages.json`:

```json
{
  "pages": [
    { "path": "pages/home/index", "style": { "navigationBarTitleText": "AI算命" } },
    { "path": "pages/auth/login", "style": { "navigationBarTitleText": "登录" } },
    { "path": "pages/auth/register", "style": { "navigationBarTitleText": "注册" } }
  ],
  "tabBar": {
    "color": "#8B7355",
    "selectedColor": "#8B4513",
    "backgroundColor": "#FFF8DC",
    "list": [
      { "pagePath": "pages/home/index", "text": "首页" }
    ]
  }
}
```

Create `frontend/src/manifest.json`:

```json
{
  "name": "AI算命APP",
  "appid": "__UNI__SMAK",
  "description": "AI fortune app first-stage closed loop",
  "versionName": "0.1.0",
  "versionCode": "1",
  "app-plus": {
    "usingComponents": true
  },
  "h5": {
    "title": "AI算命APP"
  }
}
```

Create `frontend/src/pages/home/index.vue`:

```vue
<template>
  <view class="home-page">
    <view class="hero-card">
      <text class="title">AI算命APP</text>
      <text class="subtitle">传统文化与现代技术结合，测算结果仅供参考</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #FDF5E6;
}
.hero-card {
  padding: 40rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 24rpx;
  background: #FFF8DC;
}
.title {
  display: block;
  color: #8B4513;
  font-size: 44rpx;
  font-weight: 700;
}
.subtitle {
  display: block;
  margin-top: 16rpx;
  color: #8B7355;
  font-size: 28rpx;
}
</style>
```

- [ ] **Step 9: Create initial README**

Create `README.md`:

```markdown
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
```

- [ ] **Step 10: Run backend skeleton tests**

Run:

```bash
cd backend
mvn test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 11: Run frontend dependency installation and H5 build**

Run:

```bash
cd frontend
npm install
npm run build:h5
```

Expected:

```text
DONE  Build complete.
```

If UniApp CLI prints a different success line, record the exact successful output in `docs/PROJECT_PLAN.md`.

- [ ] **Step 12: Update project plan and commit**

Update `docs/PROJECT_PLAN.md`:

```markdown
| T-001 | completed | 工程基础 | 初始化仓库、运行环境、后端和前端骨架 | 已创建根目录配置、Docker Compose、后端 Spring Boot 骨架、前端 UniApp 骨架；后端 `mvn test` 通过；前端 `npm run build:h5` 通过 | 下一步实现后端通用响应、异常、校验和安全基础 |
```

Add completed record:

```markdown
| T-001 | 2026-06-17 | 创建工程基础骨架和运行环境 | `cd backend && mvn test`；`cd frontend && npm run build:h5` | 业务接口尚未实现 |
```

Run:

```bash
git add .gitignore .env.example README.md docker-compose.yml backend frontend docs/PROJECT_PLAN.md
git commit -m "chore: initialize project skeleton"
```

Expected:

```text
[main ...] chore: initialize project skeleton
```

---

## Task 2: Backend Common API, Errors, Validation, and Security Shell

**Files:**
- Create: `backend/src/main/java/com/smak/app/common/api/ApiResponse.java`
- Create: `backend/src/main/java/com/smak/app/common/api/ErrorCode.java`
- Create: `backend/src/main/java/com/smak/app/common/exception/BusinessException.java`
- Create: `backend/src/main/java/com/smak/app/common/exception/GlobalExceptionHandler.java`
- Create: `backend/src/main/java/com/smak/app/common/security/JwtProperties.java`
- Create: `backend/src/main/java/com/smak/app/common/security/JwtTokenProvider.java`
- Create: `backend/src/main/java/com/smak/app/common/security/SecurityConfig.java`
- Create: `backend/src/test/java/com/smak/app/common/api/ApiResponseTest.java`
- Create: `backend/src/test/java/com/smak/app/common/security/JwtTokenProviderTest.java`

**Interfaces:**
- Consumes: Spring Boot skeleton from Task 1.
- Produces: `ApiResponse<T>`, `ErrorCode`, `BusinessException`, `JwtTokenProvider.createToken(Long userId, String phone)`, `JwtTokenProvider.parseUserId(String token)`, permissive security shell for public endpoints and future JWT filter.

- [ ] **Step 1: Mark task in progress**

Update `docs/PROJECT_PLAN.md`:

```markdown
| T-002 | in_progress | 后端基础 | 实现后端通用响应、异常、校验和安全基础 | 正在实现 ApiResponse、错误码、全局异常、JWT 工具和安全配置 | 依赖 T-001 |
```

- [ ] **Step 2: Write failing tests for response and JWT**

Create `backend/src/test/java/com/smak/app/common/api/ApiResponseTest.java`:

```java
package com.smak.app.common.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {
    @Test
    void successWrapsDataWithOkCode() {
        ApiResponse<String> response = ApiResponse.success("hello");

        assertThat(response.code()).isEqualTo("OK");
        assertThat(response.message()).isEqualTo("success");
        assertThat(response.data()).isEqualTo("hello");
    }

    @Test
    void failureWrapsErrorCodeAndMessage() {
        ApiResponse<Object> response = ApiResponse.failure(ErrorCode.VALIDATION_ERROR, "手机号格式不正确");

        assertThat(response.code()).isEqualTo("VALIDATION_ERROR");
        assertThat(response.message()).isEqualTo("手机号格式不正确");
        assertThat(response.data()).isNull();
    }
}
```

Create `backend/src/test/java/com/smak/app/common/security/JwtTokenProviderTest.java`:

```java
package com.smak.app.common.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {
    @Test
    void createsTokenAndParsesUserId() {
        JwtProperties properties = new JwtProperties("12345678901234567890123456789012", 3600L);
        JwtTokenProvider provider = new JwtTokenProvider(properties);

        String token = provider.createToken(7L, "13800138000");

        assertThat(provider.parseUserId(token)).isEqualTo(7L);
    }
}
```

- [ ] **Step 3: Run tests and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=ApiResponseTest,JwtTokenProviderTest
```

Expected:

```text
Compilation failure
cannot find symbol
```

- [ ] **Step 4: Implement common API classes**

Create `backend/src/main/java/com/smak/app/common/api/ErrorCode.java`:

```java
package com.smak.app.common.api;

public enum ErrorCode {
    OK,
    VALIDATION_ERROR,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    DUPLICATE_RESOURCE,
    BUSINESS_ERROR,
    EXTERNAL_SERVICE_ERROR,
    INTERNAL_ERROR
}
```

Create `backend/src/main/java/com/smak/app/common/api/ApiResponse.java`:

```java
package com.smak.app.common.api;

public record ApiResponse<T>(String code, String message, T data) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ErrorCode.OK.name(), "success", data);
    }

    public static ApiResponse<Object> failure(ErrorCode code, String message) {
        return new ApiResponse<>(code.name(), message, null);
    }
}
```

Create `backend/src/main/java/com/smak/app/common/exception/BusinessException.java`:

```java
package com.smak.app.common.exception;

import com.smak.app.common.api.ErrorCode;

public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
```

Create `backend/src/main/java/com/smak/app/common/exception/GlobalExceptionHandler.java`:

```java
package com.smak.app.common.exception;

import com.smak.app.common.api.ApiResponse;
import com.smak.app.common.api.ErrorCode;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusiness(BusinessException ex) {
        HttpStatus status = switch (ex.getErrorCode()) {
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case DUPLICATE_RESOURCE -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(ApiResponse.failure(ex.getErrorCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String message = fieldError == null ? "参数校验失败" : fieldError.getDefaultMessage();
        return ResponseEntity.badRequest().body(ApiResponse.failure(ErrorCode.VALIDATION_ERROR, message));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraint(ConstraintViolationException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.failure(ErrorCode.VALIDATION_ERROR, ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception ex) {
        return ResponseEntity.internalServerError().body(ApiResponse.failure(ErrorCode.INTERNAL_ERROR, "系统异常，请稍后重试"));
    }
}
```

- [ ] **Step 5: Implement JWT and security shell**

Create `backend/src/main/java/com/smak/app/common/security/JwtProperties.java`:

```java
package com.smak.app.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Long expiresInSeconds) {
}
```

Create `backend/src/main/java/com/smak/app/common/security/JwtTokenProvider.java`:

```java
package com.smak.app.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {
    private final JwtProperties properties;
    private final SecretKey key;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(Long userId, String phone) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.expiresInSeconds());
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("phone", phone)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
    }

    public Long parseUserId(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return Long.valueOf(claims.getSubject());
    }
}
```

Create `backend/src/main/java/com/smak/app/common/security/SecurityConfig.java`:

```java
package com.smak.app.common.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/register", "/api/auth/login", "/api/lunar/**", "/actuator/health").permitAll()
                        .anyRequest().permitAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

- [ ] **Step 6: Run tests and verify pass**

Run:

```bash
cd backend
mvn test -Dtest=ApiResponseTest,JwtTokenProviderTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 7: Update project plan and commit**

Update `docs/PROJECT_PLAN.md`:

```markdown
| T-002 | completed | 后端基础 | 实现后端通用响应、异常、校验和安全基础 | 已实现 ApiResponse、ErrorCode、BusinessException、GlobalExceptionHandler、JwtTokenProvider、SecurityConfig；相关测试通过 | 下一步实现数据库迁移、实体和 Repository |
```

Run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add backend common foundation"
```

Expected:

```text
[main ...] feat: add backend common foundation
```

---

## Task 3: Database Schema, Entities, and Repositories

**Files:**
- Create: `backend/src/main/resources/db/migration/V1__init_schema.sql`
- Create: `backend/src/main/java/com/smak/app/user/User.java`
- Create: `backend/src/main/java/com/smak/app/user/UserRepository.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcRecord.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcRecordRepository.java`
- Create: `backend/src/main/java/com/smak/app/favorite/Favorite.java`
- Create: `backend/src/main/java/com/smak/app/favorite/FavoriteRepository.java`
- Create: `backend/src/main/java/com/smak/app/chat/ChatMessage.java`
- Create: `backend/src/main/java/com/smak/app/chat/ChatMessageRepository.java`
- Create: `backend/src/test/java/com/smak/app/user/UserRepositoryTest.java`

**Interfaces:**
- Consumes: backend foundation from Task 2.
- Produces: MySQL schema and JPA repositories for `users`, `calc_records`, `favorites`, `chat_messages`.

- [ ] **Step 1: Mark task in progress**

Update `docs/PROJECT_PLAN.md` with `T-003` as `in_progress` and add it to “实施中任务”.

- [ ] **Step 2: Write repository test**

Create `backend/src/test/java/com/smak/app/user/UserRepositoryTest.java`:

```java
package com.smak.app.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void findsUserByPhone() {
        User user = new User();
        user.setPhone("13800138000");
        user.setPasswordHash("hash");
        user.setNickname("用户1380");
        userRepository.save(user);

        Optional<User> found = userRepository.findByPhone("13800138000");

        assertThat(found).isPresent();
        assertThat(found.get().getNickname()).isEqualTo("用户1380");
    }
}
```

- [ ] **Step 3: Run test and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=UserRepositoryTest
```

Expected:

```text
Compilation failure
cannot find symbol
```

- [ ] **Step 4: Create Flyway migration**

Create `backend/src/main/resources/db/migration/V1__init_schema.sql`:

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(20) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    avatar VARCHAR(255) NULL,
    gender TINYINT NOT NULL DEFAULT 0,
    birth_date DATE NULL,
    font_size_mode VARCHAR(20) NOT NULL DEFAULT 'standard',
    voice_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    dark_mode BOOLEAN NOT NULL DEFAULT FALSE,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE calc_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    calc_type VARCHAR(30) NOT NULL,
    input_data JSON NOT NULL,
    result_data JSON NOT NULL,
    summary VARCHAR(500) NOT NULL,
    score INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_calc_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_calc_records_user_created (user_id, created_at),
    INDEX idx_calc_records_type (calc_type)
);

CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    calc_record_id BIGINT NOT NULL,
    calc_type VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_favorites_record FOREIGN KEY (calc_record_id) REFERENCES calc_records(id),
    UNIQUE KEY uk_favorites_user_record (user_id, calc_record_id),
    INDEX idx_favorites_user_created (user_id, created_at)
);

CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    sources_json JSON NOT NULL,
    related_questions_json JSON NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_messages_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_chat_messages_user_created (user_id, created_at)
);
```

- [ ] **Step 5: Implement entities and repositories**

Create `backend/src/main/java/com/smak/app/user/User.java` with fields from schema, getters and setters. Use `@PrePersist` to set default nickname if blank:

```java
package com.smak.app.user;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String phone;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String nickname;

    private String avatar;
    private Integer gender = 0;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "font_size_mode", nullable = false)
    private String fontSizeMode = "standard";

    @Column(name = "voice_enabled", nullable = false)
    private Boolean voiceEnabled = false;

    @Column(name = "dark_mode", nullable = false)
    private Boolean darkMode = false;

    private Integer status = 1;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        if (nickname == null || nickname.isBlank()) {
            nickname = "用户" + phone.substring(Math.max(0, phone.length() - 4));
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getFontSizeMode() { return fontSizeMode; }
    public void setFontSizeMode(String fontSizeMode) { this.fontSizeMode = fontSizeMode; }
    public Boolean getVoiceEnabled() { return voiceEnabled; }
    public void setVoiceEnabled(Boolean voiceEnabled) { this.voiceEnabled = voiceEnabled; }
    public Boolean getDarkMode() { return darkMode; }
    public void setDarkMode(Boolean darkMode) { this.darkMode = darkMode; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
```

Create `backend/src/main/java/com/smak/app/user/UserRepository.java`:

```java
package com.smak.app.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByPhone(String phone);
    Optional<User> findByPhone(String phone);
}
```

Create `CalcRecord`, `Favorite`, `ChatMessage` entities with the schema fields and repositories:

```java
// CalcRecordRepository methods
List<CalcRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
Optional<CalcRecord> findByIdAndUserId(Long id, Long userId);

// FavoriteRepository methods
List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
Optional<Favorite> findByUserIdAndCalcRecordId(Long userId, Long calcRecordId);
boolean existsByUserIdAndCalcRecordId(Long userId, Long calcRecordId);

// ChatMessageRepository methods
List<ChatMessage> findByUserIdOrderByCreatedAtDesc(Long userId);
```

- [ ] **Step 6: Run repository test**

Run:

```bash
cd backend
mvn test -Dtest=UserRepositoryTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 7: Verify Flyway with Docker MySQL**

Run:

```bash
docker compose up -d mysql redis
cd backend
mvn spring-boot:run
```

Expected startup log includes:

```text
Successfully applied 1 migration to schema `smak`
Started SmakApplication
```

Stop with `Ctrl+C` after verification.

- [ ] **Step 8: Update project plan and commit**

Update `T-003` to `completed`, record Flyway and repository test results, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add database schema and repositories"
```

---

## Task 4: Auth, User Profile, JWT Enforcement

**Files:**
- Create: `backend/src/main/java/com/smak/app/auth/AuthController.java`
- Create: `backend/src/main/java/com/smak/app/auth/AuthService.java`
- Create: `backend/src/main/java/com/smak/app/auth/dto/RegisterRequest.java`
- Create: `backend/src/main/java/com/smak/app/auth/dto/LoginRequest.java`
- Create: `backend/src/main/java/com/smak/app/auth/dto/AuthResponse.java`
- Create: `backend/src/main/java/com/smak/app/user/UserController.java`
- Create: `backend/src/main/java/com/smak/app/user/UserService.java`
- Create: `backend/src/main/java/com/smak/app/user/dto/UserProfileResponse.java`
- Create: `backend/src/main/java/com/smak/app/user/dto/UpdateProfileRequest.java`
- Create: `backend/src/main/java/com/smak/app/user/dto/UpdateSettingsRequest.java`
- Modify: `backend/src/main/java/com/smak/app/common/security/JwtAuthenticationFilter.java`
- Modify: `backend/src/main/java/com/smak/app/common/security/SecurityConfig.java`
- Create: `backend/src/test/java/com/smak/app/auth/AuthServiceTest.java`

**Interfaces:**
- Consumes: `UserRepository`, `JwtTokenProvider`, `PasswordEncoder`.
- Produces: `/api/auth/register`, `/api/auth/login`, `/api/auth/logout`, `/api/auth/me`, `/api/user/profile`, `/api/user/settings`.

- [ ] **Step 1: Mark task in progress**

Update `docs/PROJECT_PLAN.md` with `T-004` as `in_progress`.

- [ ] **Step 2: Write failing auth service tests**

Create `backend/src/test/java/com/smak/app/auth/AuthServiceTest.java`:

```java
package com.smak.app.auth;

import com.smak.app.auth.dto.AuthResponse;
import com.smak.app.auth.dto.LoginRequest;
import com.smak.app.auth.dto.RegisterRequest;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.common.security.JwtProperties;
import com.smak.app.common.security.JwtTokenProvider;
import com.smak.app.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AuthServiceTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void registersAndLogsInUser() {
        AuthService service = new AuthService(userRepository, new BCryptPasswordEncoder(), new JwtTokenProvider(new JwtProperties("12345678901234567890123456789012", 3600L)));

        AuthResponse registered = service.register(new RegisterRequest("13800138000", "Passw0rd"));
        AuthResponse loggedIn = service.login(new LoginRequest("13800138000", "Passw0rd"));

        assertThat(registered.token()).isNotBlank();
        assertThat(loggedIn.user().phone()).isEqualTo("13800138000");
    }

    @Test
    void rejectsDuplicatePhone() {
        AuthService service = new AuthService(userRepository, new BCryptPasswordEncoder(), new JwtTokenProvider(new JwtProperties("12345678901234567890123456789012", 3600L)));
        service.register(new RegisterRequest("13800138000", "Passw0rd"));

        assertThatThrownBy(() -> service.register(new RegisterRequest("13800138000", "Passw0rd")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("手机号已注册");
    }
}
```

- [ ] **Step 3: Run tests and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=AuthServiceTest
```

Expected: compilation failure for missing auth classes.

- [ ] **Step 4: Implement auth DTOs and service**

Create DTO records with validation:

```java
package com.smak.app.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度必须为6到32位")
        String password
) {}
```

Create `LoginRequest` with same fields. Create `AuthResponse(String token, UserProfileResponse user)`.

Implement `AuthService`:

```java
package com.smak.app.auth;

import com.smak.app.auth.dto.AuthResponse;
import com.smak.app.auth.dto.LoginRequest;
import com.smak.app.auth.dto.RegisterRequest;
import com.smak.app.common.api.ErrorCode;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.common.security.JwtTokenProvider;
import com.smak.app.user.User;
import com.smak.app.user.UserRepository;
import com.smak.app.user.dto.UserProfileResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.phone())) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "手机号已注册");
        }
        User user = new User();
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setNickname("用户" + request.phone().substring(7));
        User saved = userRepository.save(user);
        return toAuthResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByPhone(request.phone())
                .orElseThrow(() -> new BusinessException(ErrorCode.BUSINESS_ERROR, "手机号或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "手机号或密码错误");
        }
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        String token = jwtTokenProvider.createToken(user.getId(), user.getPhone());
        return new AuthResponse(token, UserProfileResponse.from(user));
    }
}
```

- [ ] **Step 5: Implement current user security**

Create `JwtAuthenticationFilter` that reads `Authorization: Bearer <token>`, parses user id, and stores it in a request attribute `currentUserId`. Add it before `UsernamePasswordAuthenticationFilter`.

Update `SecurityConfig`:

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/register", "/api/auth/login", "/api/lunar/**", "/actuator/health").permitAll()
    .anyRequest().authenticated())
```

- [ ] **Step 6: Implement controllers and user profile service**

Create endpoints:

```java
POST /api/auth/register -> ApiResponse<AuthResponse>
POST /api/auth/login -> ApiResponse<AuthResponse>
POST /api/auth/logout -> ApiResponse<Boolean>
GET /api/auth/me -> ApiResponse<UserProfileResponse>
GET /api/user/profile -> ApiResponse<UserProfileResponse>
PUT /api/user/profile -> ApiResponse<UserProfileResponse>
PUT /api/user/settings -> ApiResponse<UserProfileResponse>
```

Profile update must only update nickname, avatar, gender, birthDate. Settings update must only update fontSizeMode, voiceEnabled, darkMode.

- [ ] **Step 7: Run tests**

Run:

```bash
cd backend
mvn test -Dtest=AuthServiceTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 8: Manual API verification**

Run backend and execute:

```bash
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","password":"Passw0rd"}'
```

Expected JSON contains:

```json
{"code":"OK","message":"success","data":{"token":"...","user":{"phone":"13800138000"}}}
```

- [ ] **Step 9: Update project plan and commit**

Update `T-004` to `completed`, include test and curl verification, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add phone password authentication"
```

---

## Task 5: Calculation Adapters, Six Calculation APIs, and History

**Files:**
- Create: `backend/src/main/java/com/smak/app/adapter/AiServiceAdapter.java`
- Create: `backend/src/main/java/com/smak/app/adapter/MockAiServiceAdapter.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcType.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcController.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcService.java`
- Create: `backend/src/main/java/com/smak/app/calc/dto/*`
- Create: `backend/src/test/java/com/smak/app/calc/CalcServiceTest.java`

**Interfaces:**
- Consumes: current user authentication from Task 4 and `CalcRecordRepository` from Task 3.
- Produces: `/api/calc/bazi`, `/api/calc/constellation`, `/api/calc/tarot`, `/api/calc/name`, `/api/calc/zodiac`, `/api/calc/character`, `/api/calc/history`, `/api/calc/records/{id}`.

- [ ] **Step 1: Mark task in progress**

Update `T-005` to `in_progress` in `docs/PROJECT_PLAN.md`.

- [ ] **Step 2: Write failing calc service test**

Create `CalcServiceTest` that registers a user record directly, calls `calculateCharacter`, asserts record saved and summary returned.

Use expected assertions:

```java
assertThat(response.recordId()).isNotNull();
assertThat(response.result().summary()).contains("测字");
assertThat(calcRecordRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
```

- [ ] **Step 3: Run test and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=CalcServiceTest
```

Expected: missing calc classes.

- [ ] **Step 4: Implement DTO contract**

Create records:

```java
public record CalcSectionResponse(String title, String content) {}
public record LuckyTipsResponse(String color, String number, String direction) {}
public record CalcResultResponse(String summary, Integer score, List<CalcSectionResponse> sections, List<String> suggestions, LuckyTipsResponse luckyTips, String disclaimer) {}
public record CalcResponse(Long recordId, String calcType, CalcResultResponse result, boolean favorite) {}
public record BaziRequest(LocalDate birthDate, String birthTime, Integer gender) {}
public record ConstellationRequest(String constellation, String range) {}
public record TarotRequest(String question, String spread) {}
public record NameRequest(String name, Integer gender) {}
public record ZodiacRequest(String zodiac, Integer birthYear, String range) {}
public record CharacterRequest(String character, String direction, String inputMethod) {}
```

Apply validation annotations: required fields use `@NotBlank` or `@NotNull`; character uses `@Size(min = 1, max = 1, message = "请输入单个汉字")`.

- [ ] **Step 5: Implement adapter**

`AiServiceAdapter`:

```java
public interface AiServiceAdapter {
    CalcResultResponse generateCalculation(String calcType, Object input);
    ChatAnswerResponse ask(String question);
}
```

`MockAiServiceAdapter.generateCalculation` returns stable structured result per type. For `character`, summary must include `测字` to satisfy test.

- [ ] **Step 6: Implement CalcService and controller**

`CalcService` responsibilities:

- validate user exists.
- call adapter.
- serialize request and result to JSON using `ObjectMapper`.
- save `CalcRecord`.
- list current user's history.
- load record by id and user id.

`CalcController` exposes six POST endpoints and two GET endpoints.

- [ ] **Step 7: Run tests**

Run:

```bash
cd backend
mvn test -Dtest=CalcServiceTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 8: Manual verification**

After login, run:

```bash
curl -s -X POST http://localhost:8080/api/calc/character \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"character":"福","direction":"综合","inputMethod":"manual"}'
```

Expected JSON contains `recordId`, `summary`, `sections`, `suggestions`, `disclaimer`.

- [ ] **Step 9: Update project plan and commit**

Update `T-005` to `completed`, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add calculation APIs and history"
```

---

## Task 6: Favorites

**Files:**
- Create: `backend/src/main/java/com/smak/app/favorite/FavoriteController.java`
- Create: `backend/src/main/java/com/smak/app/favorite/FavoriteService.java`
- Create: `backend/src/main/java/com/smak/app/favorite/dto/AddFavoriteRequest.java`
- Create: `backend/src/main/java/com/smak/app/favorite/dto/FavoriteResponse.java`
- Create: `backend/src/test/java/com/smak/app/favorite/FavoriteServiceTest.java`

**Interfaces:**
- Consumes: `CalcRecordRepository`, `FavoriteRepository`, current user authentication.
- Produces: `/api/favorites`, `/api/favorites/{id}`, `/api/favorites/by-record/{recordId}`.

- [ ] **Step 1: Mark task in progress**

Update `T-006` to `in_progress`.

- [ ] **Step 2: Write failing favorite service test**

Test behavior:

```java
FavoriteResponse first = favoriteService.add(userId, new AddFavoriteRequest(recordId));
FavoriteResponse second = favoriteService.add(userId, new AddFavoriteRequest(recordId));
assertThat(first.id()).isEqualTo(second.id());
assertThat(favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
```

- [ ] **Step 3: Implement favorite service**

Rules:

- If record does not belong to user, throw `NOT_FOUND`.
- If favorite exists, return existing favorite.
- If favorite does not exist, create it with `calcType` copied from record.
- Delete by favorite id checks user ownership.
- Delete by record id checks user ownership and is idempotent.

- [ ] **Step 4: Implement favorite controller**

Endpoints:

```text
GET /api/favorites
POST /api/favorites
DELETE /api/favorites/{id}
DELETE /api/favorites/by-record/{recordId}
```

- [ ] **Step 5: Run tests**

Run:

```bash
cd backend
mvn test -Dtest=FavoriteServiceTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Manual verification**

After creating a calc record, run:

```bash
curl -s -X POST http://localhost:8080/api/favorites \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"recordId":1}'
```

Expected response code `OK` and one favorite in `GET /api/favorites`.

- [ ] **Step 7: Update project plan and commit**

Update `T-006` to `completed`, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add favorite management"
```

---

## Task 7: Lunar Calendar APIs

**Files:**
- Create: `backend/src/main/java/com/smak/app/lunar/LunarController.java`
- Create: `backend/src/main/java/com/smak/app/lunar/LunarService.java`
- Create: `backend/src/main/java/com/smak/app/lunar/dto/*`
- Create: `backend/src/test/java/com/smak/app/lunar/LunarServiceTest.java`

**Interfaces:**
- Consumes: no authenticated user requirement for reads.
- Produces: `/api/lunar/today`, `/api/lunar/date`, `/api/lunar/month`, `/api/lunar/jiri`.

- [ ] **Step 1: Mark task in progress**

Update `T-007` to `in_progress`.

- [ ] **Step 2: Write failing lunar test**

Test stable same-date output:

```java
LunarDateResponse first = service.getDate(LocalDate.of(2026, 6, 17));
LunarDateResponse second = service.getDate(LocalDate.of(2026, 6, 17));
assertThat(first).isEqualTo(second);
assertThat(first.disclaimer()).isEqualTo("黄历内容由规则化 Mock 数据生成，仅供参考。");
```

- [ ] **Step 3: Implement DTOs**

Create:

```java
public record LunarDateResponse(LocalDate date, List<String> suitable, List<String> avoid, List<HourFortuneResponse> hours, String clashZodiac, String disclaimer) {}
public record HourFortuneResponse(String timeRange, String zodiac, String level, List<String> suitable, List<String> avoid) {}
public record LunarMonthDayResponse(LocalDate date, String level, List<String> suitable, List<String> avoid) {}
public record LunarMonthResponse(Integer year, Integer month, List<LunarMonthDayResponse> days) {}
public record JiriResponse(LocalDate date, String type, String reason) {}
```

- [ ] **Step 4: Implement deterministic service**

Use date hash:

```java
int seed = Math.abs(date.toString().hashCode());
```

Pick values from fixed arrays by modulo. Same date must produce same results. Month view loops through all days in month. Jiri returns dates where `(seed + type.hashCode()) % 3 == 0`, limited to 10 results.

- [ ] **Step 5: Implement controller**

Endpoints:

```text
GET /api/lunar/today
GET /api/lunar/date?date=2026-06-17
GET /api/lunar/month?year=2026&month=6
GET /api/lunar/jiri?type=结婚&startDate=2026-06-01&endDate=2026-06-30
```

- [ ] **Step 6: Run tests and manual curl**

Run:

```bash
cd backend
mvn test -Dtest=LunarServiceTest
curl -s "http://localhost:8080/api/lunar/date?date=2026-06-17"
```

Expected: test passes and curl returns `code: OK` with `suitable`, `avoid`, `hours`.

- [ ] **Step 7: Update project plan and commit**

Run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add deterministic lunar APIs"
```

---

## Task 8: Chat Mock RAG APIs

**Files:**
- Create: `backend/src/main/java/com/smak/app/chat/ChatController.java`
- Create: `backend/src/main/java/com/smak/app/chat/ChatService.java`
- Create: `backend/src/main/java/com/smak/app/chat/dto/ChatAskRequest.java`
- Create: `backend/src/main/java/com/smak/app/chat/dto/ChatAnswerResponse.java`
- Create: `backend/src/main/java/com/smak/app/chat/dto/ChatHistoryResponse.java`
- Create: `backend/src/test/java/com/smak/app/chat/ChatServiceTest.java`

**Interfaces:**
- Consumes: `AiServiceAdapter.ask(String question)`, `ChatMessageRepository`, current user authentication.
- Produces: `/api/chat/ask`, `/api/chat/history`.

- [ ] **Step 1: Mark task in progress**

Update `T-008` to `in_progress`.

- [ ] **Step 2: Write failing chat test**

Test:

```java
ChatAnswerResponse answer = chatService.ask(userId, new ChatAskRequest("今天适合开业吗？"));
assertThat(answer.answer()).contains("命理");
assertThat(chatMessageRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
```

- [ ] **Step 3: Implement chat DTOs and service**

`ChatAskRequest` requires nonblank `question`, max 500 characters.

`ChatAnswerResponse` fields:

```java
String answer;
List<String> sources;
List<String> relatedQuestions;
LocalDateTime createdAt;
```

Mock answer must include “命理” and a disclaimer sentence.

- [ ] **Step 4: Implement controller**

Endpoints:

```text
POST /api/chat/ask
GET /api/chat/history
```

- [ ] **Step 5: Run tests and curl**

Run:

```bash
cd backend
mvn test -Dtest=ChatServiceTest
curl -s -X POST http://localhost:8080/api/chat/ask \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"question":"今天适合开业吗？"}'
```

Expected: test passes; curl returns answer, sources, relatedQuestions.

- [ ] **Step 6: Update project plan and commit**

Run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add mock chat APIs"
```

---

## Task 9: Frontend Foundation, Theme, Requests, Stores

**Files:**
- Create: `frontend/src/styles/theme.scss`
- Create: `frontend/src/api/request.js`
- Create: `frontend/src/api/auth.js`
- Create: `frontend/src/api/user.js`
- Create: `frontend/src/api/calc.js`
- Create: `frontend/src/api/favorite.js`
- Create: `frontend/src/api/lunar.js`
- Create: `frontend/src/api/chat.js`
- Create: `frontend/src/stores/user.js`
- Create: `frontend/src/stores/settings.js`
- Create: `frontend/src/utils/validators.js`
- Create: `frontend/src/components/BaseCard.vue`
- Create: `frontend/src/components/BaseButton.vue`
- Create: `frontend/src/components/EmptyState.vue`
- Create: `frontend/src/components/ResultSection.vue`

**Interfaces:**
- Consumes: backend APIs from Tasks 4-8.
- Produces: reusable frontend request layer, store layer, theme, and components for business pages.

- [ ] **Step 1: Mark task in progress**

Update `T-009` to `in_progress`.

- [ ] **Step 2: Create theme**

Create `frontend/src/styles/theme.scss`:

```scss
$color-primary: #8B4513;
$color-gold: #D4AF37;
$color-bg: #FDF5E6;
$color-card: #FFF8DC;
$color-text: #2C1810;
$color-muted: #8B7355;

.page-shell {
  min-height: 100vh;
  padding: 32rpx;
  background: $color-bg;
  color: $color-text;
}

.section-title {
  color: $color-primary;
  font-size: 36rpx;
  font-weight: 700;
}
```

- [ ] **Step 3: Implement validators**

Create `frontend/src/utils/validators.js`:

```javascript
export function isPhone(phone) {
  return /^1[3-9]\d{9}$/.test(phone)
}

export function validatePassword(password) {
  return typeof password === 'string' && password.length >= 6 && password.length <= 32
}

export function requireSingleChineseCharacter(value) {
  return /^[一-龥]$/.test(value)
}
```

- [ ] **Step 4: Implement request wrapper**

Create `frontend/src/api/request.js`:

```javascript
const BASE_URL = 'http://localhost:8080'

export function request(options) {
  const token = uni.getStorageSync('token')
  return new Promise((resolve, reject) => {
    uni.request({
      url: `${BASE_URL}${options.url}`,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...(options.header || {})
      },
      success: (res) => {
        const body = res.data
        if (res.statusCode === 401 || body?.code === 'UNAUTHORIZED') {
          uni.removeStorageSync('token')
          uni.navigateTo({ url: '/pages/auth/login' })
          reject(new Error('UNAUTHORIZED'))
          return
        }
        if (body?.code && body.code !== 'OK') {
          uni.showToast({ title: body.message || '请求失败', icon: 'none' })
          reject(new Error(body.message || '请求失败'))
          return
        }
        resolve(body?.data)
      },
      fail: (error) => {
        uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
        reject(error)
      }
    })
  })
}
```

- [ ] **Step 5: Implement API modules**

Create modules with exact exports:

```javascript
// frontend/src/api/auth.js
import { request } from './request'
export const register = (data) => request({ url: '/api/auth/register', method: 'POST', data })
export const login = (data) => request({ url: '/api/auth/login', method: 'POST', data })
export const me = () => request({ url: '/api/auth/me' })
export const logout = () => request({ url: '/api/auth/logout', method: 'POST' })
```

`calc.js` exports `calculateBazi`, `calculateConstellation`, `calculateTarot`, `calculateName`, `calculateZodiac`, `calculateCharacter`, `getHistory`, `getRecord`.

`favorite.js` exports `listFavorites`, `addFavorite`, `removeFavorite`, `removeFavoriteByRecord`.

`lunar.js` exports `getTodayLunar`, `getLunarDate`, `getLunarMonth`, `getJiri`.

`chat.js` exports `askChat`, `getChatHistory`.

- [ ] **Step 6: Implement stores**

`frontend/src/stores/user.js`:

```javascript
import { defineStore } from 'pinia'
import * as authApi from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({ token: uni.getStorageSync('token') || '', user: null }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token)
  },
  actions: {
    async login(payload) {
      const data = await authApi.login(payload)
      this.token = data.token
      this.user = data.user
      uni.setStorageSync('token', data.token)
    },
    async register(payload) {
      const data = await authApi.register(payload)
      this.token = data.token
      this.user = data.user
      uni.setStorageSync('token', data.token)
    },
    clear() {
      this.token = ''
      this.user = null
      uni.removeStorageSync('token')
    }
  }
})
```

- [ ] **Step 7: Implement base components**

Create `BaseCard.vue`:

```vue
<template>
  <view class="base-card"><slot /></view>
</template>

<style scoped lang="scss">
.base-card {
  padding: 32rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 24rpx;
  background: #FFF8DC;
  box-shadow: 0 8rpx 24rpx rgba(139, 69, 19, 0.08);
}
</style>
```

Create `BaseButton.vue` with disabled prop and click emit.

- [ ] **Step 8: Build frontend**

Run:

```bash
cd frontend
npm run build:h5
```

Expected: build completes without errors.

- [ ] **Step 9: Update project plan and commit**

Update `T-009` to `completed`, then run:

```bash
git add frontend docs/PROJECT_PLAN.md
git commit -m "feat: add frontend foundation"
```

---

## Task 10: Frontend Auth, Home, Calculations, Result, History, Favorites

**Files:**
- Modify: `frontend/src/pages.json`
- Create: `frontend/src/pages/auth/login.vue`
- Create: `frontend/src/pages/auth/register.vue`
- Modify: `frontend/src/pages/home/index.vue`
- Create: `frontend/src/pages/calc/bazi.vue`
- Create: `frontend/src/pages/calc/constellation.vue`
- Create: `frontend/src/pages/calc/tarot.vue`
- Create: `frontend/src/pages/calc/name.vue`
- Create: `frontend/src/pages/calc/zodiac.vue`
- Create: `frontend/src/pages/calc/character.vue`
- Create: `frontend/src/pages/calc/result.vue`
- Create: `frontend/src/pages/profile/history.vue`
- Create: `frontend/src/pages/profile/favorites.vue`

**Interfaces:**
- Consumes: frontend foundation from Task 9 and backend APIs from Tasks 4-6.
- Produces: login/register UI, home entry points, six calculation forms, result display, history list, favorites list.

- [ ] **Step 1: Mark task in progress**

Update `T-010` to `in_progress`.

- [ ] **Step 2: Update pages configuration**

Add all auth, calc, history, favorites pages to `frontend/src/pages.json`. Ensure paths exactly match files.

- [ ] **Step 3: Implement login and register pages**

`login.vue` must:

- validate phone with `isPhone`.
- validate password with `validatePassword`.
- call `useUserStore().login`.
- redirect to `/pages/home/index` on success.

Use fields `phone` and `password`.

- [ ] **Step 4: Implement home page entries**

Home must show:

```javascript
const calcEntries = [
  { title: '八字测算', path: '/pages/calc/bazi' },
  { title: '星座运势', path: '/pages/calc/constellation' },
  { title: '塔罗占卜', path: '/pages/calc/tarot' },
  { title: '姓名分析', path: '/pages/calc/name' },
  { title: '生肖运势', path: '/pages/calc/zodiac' },
  { title: '测字功能', path: '/pages/calc/character' }
]
```

If user is not logged in, navigating to any calculation page sends the user to `/pages/auth/login`.

- [ ] **Step 5: Implement six calculation pages**

Each page uses a form and calls the matching API function. On success, navigate to:

```javascript
uni.navigateTo({ url: `/pages/calc/result?recordId=${data.recordId}` })
```

Character page must include:

- manual input field for one Chinese character.
- camera recognition button that shows toast `拍照识别将在后续版本接入`.
- direction picker: `事业`, `感情`, `财运`, `健康`, `综合`.

- [ ] **Step 6: Implement result page**

On load, read `recordId`, call `getRecord(recordId)`, render:

- summary.
- score.
- sections.
- suggestions.
- lucky tips.
- disclaimer.
- favorite button.
- share button that shows toast `分享功能将在后续版本接入`.

Favorite button calls `addFavorite({ recordId })` or `removeFavoriteByRecord(recordId)`.

- [ ] **Step 7: Implement history and favorites pages**

History page calls `getHistory()` and navigates to result page by record id.

Favorites page calls `listFavorites()` and allows removing favorite.

- [ ] **Step 8: Build frontend**

Run:

```bash
cd frontend
npm run build:h5
```

Expected: build succeeds.

- [ ] **Step 9: Manual app-flow verification**

With backend running, verify in H5 or App preview:

```text
注册 -> 登录 -> 首页 -> 测字 -> 结果页 -> 收藏 -> 历史页 -> 收藏页
```

Record observed result in `docs/PROJECT_PLAN.md`.

- [ ] **Step 10: Update project plan and commit**

Run:

```bash
git add frontend docs/PROJECT_PLAN.md
git commit -m "feat: add frontend auth and calculations"
```

---

## Task 11: Frontend Lunar, Chat, Profile, Settings

**Files:**
- Modify: `frontend/src/pages.json`
- Create: `frontend/src/pages/lunar/index.vue`
- Create: `frontend/src/pages/lunar/jiri.vue`
- Create: `frontend/src/pages/chat/index.vue`
- Create: `frontend/src/pages/profile/index.vue`
- Create: `frontend/src/pages/profile/settings.vue`

**Interfaces:**
- Consumes: frontend foundation from Task 9 and backend APIs from Tasks 7-8.
- Produces: lunar module, jiri query, chat UI, profile and settings UI.

- [ ] **Step 1: Mark task in progress**

Update `T-011` to `in_progress`.

- [ ] **Step 2: Update tabBar**

Set tabBar pages:

```json
[
  { "pagePath": "pages/home/index", "text": "首页" },
  { "pagePath": "pages/lunar/index", "text": "黄历" },
  { "pagePath": "pages/chat/index", "text": "问答" },
  { "pagePath": "pages/profile/index", "text": "我的" }
]
```

- [ ] **Step 3: Implement lunar page**

`lunar/index.vue` loads current month with `getLunarMonth`, displays day grid, and loads selected date with `getLunarDate`.

Must render:

- suitable list.
- avoid list.
- clash zodiac.
- hour fortune list.
- disclaimer.
- navigation to `/pages/lunar/jiri`.

- [ ] **Step 4: Implement jiri page**

Fields:

- type picker: `结婚`, `开业`, `出行`, `搬家`, `签约`.
- start date.
- end date.
- query button.

Calls `getJiri({ type, startDate, endDate })` and renders date plus reason.

- [ ] **Step 5: Implement chat page**

Page state:

```javascript
const messages = ref([])
const question = ref('')
```

On send:

- require nonblank question.
- call `askChat({ question })`.
- append user message and assistant answer.
- show sources and related questions if present.

- [ ] **Step 6: Implement profile and settings**

Profile page shows user info, entries to history, favorites, settings, logout.

Settings page updates:

- `fontSizeMode`: `standard`, `large`, `extra_large`.
- `voiceEnabled` boolean.
- `darkMode` boolean.

Calls `PUT /api/user/settings` through `user.js` API.

- [ ] **Step 7: Build frontend**

Run:

```bash
cd frontend
npm run build:h5
```

Expected: build succeeds.

- [ ] **Step 8: Manual verification**

Verify:

```text
黄历月视图 -> 日期详情 -> 择吉查询 -> 问答发送 -> 我的 -> 设置修改 -> 退出登录
```

- [ ] **Step 9: Update project plan and commit**

Run:

```bash
git add frontend docs/PROJECT_PLAN.md
git commit -m "feat: add frontend lunar chat and profile"
```

---

## Task 12: End-to-End Verification, Documentation, and Handoff

**Files:**
- Modify: `README.md`
- Modify: `docs/PROJECT_PLAN.md`
- Create: `docs/ACCEPTANCE.md`

**Interfaces:**
- Consumes: all previous tasks.
- Produces: verified local business closed loop and handoff documentation.

- [ ] **Step 1: Mark task in progress**

Update `T-012` to `in_progress`.

- [ ] **Step 2: Create acceptance checklist**

Create `docs/ACCEPTANCE.md`:

```markdown
# 验收清单

## 环境启动

- [ ] `docker compose up --build` 成功启动 MySQL、Redis、后端。
- [ ] 后端 `http://localhost:8080` 可访问。
- [ ] 前端 `npm run dev:h5` 可启动 H5 调试。

## 业务闭环

- [ ] 用户可以注册。
- [ ] 用户可以登录。
- [ ] 用户可以查看当前用户资料。
- [ ] 用户可以完成八字测算。
- [ ] 用户可以完成星座运势。
- [ ] 用户可以完成塔罗占卜。
- [ ] 用户可以完成姓名分析。
- [ ] 用户可以完成生肖运势。
- [ ] 用户可以完成测字。
- [ ] 测算完成后可以查看历史记录。
- [ ] 测算记录详情可以打开。
- [ ] 测算结果可以收藏。
- [ ] 收藏列表可以查看。
- [ ] 收藏可以取消。
- [ ] 黄历月视图可以查看。
- [ ] 指定日期黄历可以查看。
- [ ] 择吉查询可以返回推荐日期。
- [ ] AI 问答可以返回 Mock 答案。
- [ ] 问答历史可以查看。
- [ ] 设置可以更新大字体、语音开关、深色模式。
- [ ] 用户可以退出登录。

## 安全与数据归属

- [ ] 未登录访问受保护接口返回 `UNAUTHORIZED`。
- [ ] 用户不能访问其他用户的测算记录。
- [ ] 用户不能操作其他用户的收藏。
- [ ] 密码不会以明文保存。
```

- [ ] **Step 3: Run backend full tests**

Run:

```bash
cd backend
mvn test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 4: Run frontend build**

Run:

```bash
cd frontend
npm run build:h5
```

Expected: build succeeds.

- [ ] **Step 5: Run Docker Compose**

Run:

```bash
docker compose up --build
```

Expected:

```text
smak-backend  | Started SmakApplication
```

- [ ] **Step 6: Execute API smoke flow**

Run these commands and save outputs summary in `docs/PROJECT_PLAN.md`:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"phone":"13900139000","password":"Passw0rd"}' | jq -r '.data.token')

curl -s -X POST http://localhost:8080/api/calc/character \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"character":"福","direction":"综合","inputMethod":"manual"}'

curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/calc/history
curl -s "http://localhost:8080/api/lunar/date?date=2026-06-17"
curl -s -X POST http://localhost:8080/api/chat/ask \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"question":"今天适合开业吗？"}'
```

Expected:

- token is non-empty.
- calc response contains `recordId`.
- history contains at least one record.
- lunar response contains `suitable` and `avoid`.
- chat response contains `answer`.

- [ ] **Step 7: Update README with final commands**

Ensure `README.md` includes:

```markdown
## 验收流程

1. `docker compose up --build`
2. `cd frontend && npm install && npm run dev:h5`
3. 注册手机号账号
4. 完成任一测算
5. 查看历史并收藏
6. 查看黄历和择吉
7. 发送 AI 问答
8. 退出登录
```

- [ ] **Step 8: Update project plan and commit**

Update `T-012` to `completed`, all task rows should be `completed` unless there are recorded `blocked` items.

Run:

```bash
git add README.md docs backend frontend docker-compose.yml .env.example .gitignore
git commit -m "docs: add acceptance and handoff documentation"
```

- [ ] **Step 9: Final status report**

Run:

```bash
git status --short
```

Expected:

```text

```

If output is non-empty, update `docs/PROJECT_PLAN.md` with remaining files and commit them, or record why they remain uncommitted.

---

## Self-Review

### Spec coverage

- UniApp + Vue3 frontend: covered by Tasks 1, 9, 10, 11.
- Spring Boot 3 backend: covered by Tasks 1 through 8.
- 手机号 + 密码注册登录: covered by Task 4.
- JWT 鉴权: covered by Tasks 2 and 4.
- 用户资料与设置: covered by Tasks 4 and 11.
- 六类测算基础可用: covered by Tasks 5 and 10.
- 测算历史: covered by Tasks 5 and 10.
- 收藏和取消收藏: covered by Tasks 6 and 10.
- 黄历完整基础功能: covered by Tasks 7 and 11.
- AI 问答 Mock 闭环: covered by Tasks 8 and 11.
- Docker Compose: covered by Tasks 1 and 12.
- 数据库初始化或迁移脚本: covered by Task 3.
- 项目执行计划与实时跟踪文件: initialized before this plan and enforced in every task.
- README 启动和验收说明: covered by Tasks 1 and 12.

### Placeholder scan

This plan intentionally contains no `TBD`, no `TODO`, no “implement later”, and no unspecified error handling instructions. “Mock” is a deliberate first-stage implementation strategy from the confirmed specification, not a missing implementation.

### Type consistency

- `ApiResponse`, `ErrorCode`, `BusinessException`, `JwtTokenProvider` are defined in Task 2 before use.
- `User`, `UserRepository`, `CalcRecord`, `Favorite`, `ChatMessage` repositories are defined in Task 3 before business services use them.
- Auth DTOs and `UserProfileResponse` are defined in Task 4 before frontend API usage.
- Calculation DTOs and `CalcResponse` are defined in Task 5 before frontend result pages use them.
- Favorite, Lunar, Chat response names remain consistent across backend and frontend tasks.
