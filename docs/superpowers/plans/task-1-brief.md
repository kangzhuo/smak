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
