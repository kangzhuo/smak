# AI算命APP业务完整闭环设计规格

## 1. 背景与目标

本规格基于当前目录下的三份文档整理：

- `AI算命APP_PRD.md`
- `平台架构设计文档.md`
- `UI设计文档_测字功能.md`

第一阶段目标是构建一个可运行、可演示、可继续扩展的 AI 算命 APP 业务闭环系统。系统需要覆盖前端 App 体验、后端业务接口、数据库持久化、登录鉴权、测算历史、收藏、黄历、AI 问答等核心流程。

第一阶段不接入真实 AI、RAG、OCR、语音、短信等第三方服务。这些能力通过 Adapter 接口隔离，并提供 Mock 实现。后续接入真实 Qwen、向量数据库、OCR 或语音服务时，不应影响核心业务层和前端页面结构。

## 2. 第一阶段范围

### 2.1 包含内容

- UniApp + Vue3 前端项目，App 体验优先，保留 H5 调试能力。
- Spring Boot 3 后端项目，采用模块化单体架构。
- 手机号 + 密码注册登录。
- JWT 鉴权。
- 用户资料与设置。
- 六类测算基础可用：八字、星座、塔罗、姓名、生肖、测字。
- 每类测算支持表单输入、Mock 结果生成、历史保存、详情查看、收藏和取消收藏。
- 黄历完整基础功能：月视图、今日宜忌、指定日期黄历、时辰吉凶、生肖相冲、择吉查询。
- AI 命理问答 Mock 闭环：提问、回答、参考来源占位、问答历史。
- Docker Compose 一键启动 MySQL、Redis、后端服务。
- 数据库初始化或迁移脚本。
- 项目执行计划与实时跟踪文件。
- README 启动与验收说明。

### 2.2 暂不包含内容

- 真实 Qwen 或其他大模型调用。
- 真实 RAG 向量检索。
- 真实 OCR 识别。
- 真实语音识别、语音合成、语音唤醒。
- 短信验证码登录。
- 支付、会员、社区等商业化功能。
- 复杂 RBAC、设备绑定、支付级风控。
- App Store 级别完整上架适配。

## 3. 推荐方案

采用“全量单体闭环，Mock 外部服务”的方案。

项目结构：

```text
smak/
├── frontend/              # UniApp + Vue3
├── backend/               # Spring Boot 3
├── docs/
│   ├── PROJECT_PLAN.md    # 项目计划与执行跟踪
│   └── superpowers/specs/ # 设计规格文档
├── docker-compose.yml
├── .env.example
└── README.md
```

选择理由：

- 最符合业务完整闭环目标。
- 前端、后端、数据库和运行环境可同时交付。
- 不被第三方服务依赖阻塞。
- 模块边界清晰，后续可演进为微服务或替换真实外部服务。
- 计划跟踪文件能支持后续人员快速接手。

## 4. 系统架构

系统采用前后端分离、模块化单体后端、外部能力适配器架构。

```text
AI算命APP
├── frontend/ UniApp + Vue3
│   ├── 登录/注册
│   ├── 首页
│   ├── 六类测算
│   ├── 黄历
│   ├── AI问答
│   ├── 历史记录
│   ├── 收藏
│   └── 个人中心/设置
│
├── backend/ Spring Boot 3
│   ├── auth        认证与 JWT
│   ├── user        用户资料
│   ├── calc        六类测算
│   ├── lunar       黄历
│   ├── chat        AI问答
│   ├── favorite    收藏
│   ├── history     测算历史
│   ├── adapter     AI/OCR/语音等外部能力适配器
│   └── common      通用响应、异常、校验、安全
│
├── MySQL 8
│   ├── users
│   ├── calc_records
│   ├── favorites
│   └── chat_messages
│
└── Redis 7
    ├── 登录态/Token辅助缓存
    ├── 热点黄历数据缓存
    └── 后续限流/验证码缓存扩展
```

后端第一阶段不拆微服务。内部按模块组织，保证边界清晰，后续可按业务增长拆分。

## 5. 后端模块设计

### 5.1 模块职责

| 模块 | 职责 |
|---|---|
| `auth` | 注册、登录、JWT 生成与校验、退出登录 |
| `user` | 用户资料查询与更新 |
| `calc` | 八字、星座、塔罗、姓名、生肖、测字统一测算入口 |
| `lunar` | 今日黄历、日期黄历、月视图、时辰吉凶、生肖相冲、择吉查询 |
| `chat` | 命理问答接口，第一阶段使用 Mock RAG |
| `favorite` | 收藏、取消收藏、收藏列表 |
| `history` | 测算记录列表与详情 |
| `adapter` | `AiServiceAdapter`、`OcrServiceAdapter`、`VoiceServiceAdapter` 等接口与 Mock 实现 |
| `common` | 统一响应、错误码、异常处理、参数校验、分页、安全配置 |

### 5.2 分层结构

每个业务模块遵循：

```text
Controller -> Service -> Repository -> Entity
```

DTO 分为：

```text
dto/request
dto/response
```

通用能力放入 `common`：

- `ApiResponse`
- `ErrorCode`
- `BusinessException`
- `GlobalExceptionHandler`
- `CurrentUser`
- `SecurityConfig`
- `JwtTokenProvider`
- `PageResponse`

### 5.3 技术栈

- Java 17
- Spring Boot 3
- Spring Web
- Spring Security
- Spring Validation
- Spring Data JPA
- MySQL 8
- Redis 7
- Flyway
- JWT
- BCrypt
- Maven
- Docker

## 6. 外部服务适配器

所有外部能力通过接口隔离：

```text
业务服务 -> Adapter Interface -> Mock Implementation
                         └── Future Real Provider Implementation
```

第一阶段需要定义并实现 Mock：

- `AiServiceAdapter.generateCalculation(...)`
- `AiServiceAdapter.ask(...)`
- `OcrServiceAdapter.recognizeCharacter(...)`
- `VoiceServiceAdapter.synthesize(...)`

外部服务策略：

| 能力 | 第一阶段实现 | 后续替换方向 |
|---|---|---|
| AI 测算 | Mock Adapter | Qwen qwen-turbo/qwen-plus |
| RAG 问答 | Mock Adapter | 向量数据库 + Embedding + LLM |
| OCR | Mock Adapter / App 入口占位 | 百度 OCR / 腾讯 OCR |
| 语音 | 能力封装 + 开关占位 | 百度语音 / 阿里云语音 |
| 短信 | 不实现 | 如切换验证码登录时再接入 |

## 7. 核心业务流程

### 7.1 注册 / 登录流程

```text
用户输入手机号、密码
        ↓
前端校验手机号格式、密码长度
        ↓
POST /api/auth/register 或 /api/auth/login
        ↓
后端校验参数
        ↓
注册：BCrypt 加密密码并保存用户
登录：校验手机号与密码
        ↓
生成 JWT
        ↓
返回 token + userInfo
        ↓
前端保存 token，进入首页
```

认证策略：

- 密码使用 BCrypt 加密存储。
- JWT 用于接口鉴权。
- 前端请求统一注入 `Authorization: Bearer <token>`。
- 受保护接口未登录时返回统一错误码，前端跳转登录页。

### 7.2 测算流程

```text
用户进入某类测算页面
        ↓
填写表单
        ↓
前端参数校验
        ↓
POST /api/calc/{type}
        ↓
后端校验测算类型与输入
        ↓
调用 AiServiceAdapter Mock 生成结果
        ↓
保存 calc_records
        ↓
返回 recordId + result
        ↓
前端展示结果页
        ↓
用户可收藏、分享占位、重新测算
```

测算类型：

- `bazi`
- `constellation`
- `tarot`
- `name`
- `zodiac`
- `character`

统一输出结构包含：

- `summary`
- `score`
- `sections`
- `suggestions`
- `luckyTips`
- `disclaimer`

### 7.3 历史与收藏流程

历史流程：

```text
完成测算
   ↓
后端自动保存测算记录
   ↓
用户进入历史页
   ↓
GET /api/calc/history
   ↓
查看记录详情
   ↓
GET /api/calc/records/{id}
```

收藏流程：

```text
结果页点击收藏
        ↓
POST /api/favorites
        ↓
收藏与 userId + calcRecordId 绑定
        ↓
收藏页展示收藏列表
```

约束：

- 用户只能访问自己的历史和收藏。
- 收藏同一记录应幂等，重复收藏不产生重复数据。
- 支持取消收藏。

### 7.4 黄历流程

```text
进入黄历页
        ↓
GET /api/lunar/month?year=&month=
        ↓
展示月视图
        ↓
选择日期
        ↓
GET /api/lunar/date?date=
        ↓
展示宜忌、时辰吉凶、生肖相冲
```

择吉查询：

```text
用户选择事项类型 + 日期范围
        ↓
GET /api/lunar/jiri?type=&startDate=&endDate=
        ↓
后端返回推荐吉日列表
```

第一阶段使用规则化 Mock 数据。同一天返回结果应保持稳定，页面展示“仅供参考”。

### 7.5 AI 问答流程

```text
用户输入命理问题
        ↓
POST /api/chat/ask
        ↓
ChatService 调用 AiServiceAdapter.ask()
        ↓
Mock 返回结构化回答
        ↓
保存 chat_messages
        ↓
前端展示回答与参考来源占位
```

回答结构包含：

- `answer`
- `sources`
- `relatedQuestions`
- `createdAt`

## 8. 数据模型

第一阶段使用 MySQL 8，推荐使用 Flyway 管理迁移。

### 8.1 `users`

保存用户账号和资料。

| 字段 | 说明 |
|---|---|
| `id` | 用户 ID |
| `phone` | 手机号，唯一 |
| `password_hash` | BCrypt 密码哈希 |
| `nickname` | 昵称 |
| `avatar` | 头像 URL |
| `gender` | 性别 |
| `birth_date` | 出生日期 |
| `font_size_mode` | 字体模式：standard / large / extra_large |
| `voice_enabled` | 是否开启语音朗读 |
| `dark_mode` | 是否深色模式 |
| `status` | 账号状态 |
| `created_at` / `updated_at` | 创建和更新时间 |

### 8.2 `calc_records`

保存所有测算记录。

| 字段 | 说明 |
|---|---|
| `id` | 记录 ID |
| `user_id` | 用户 ID |
| `calc_type` | 测算类型 |
| `input_data` | 输入 JSON |
| `result_data` | 输出 JSON |
| `summary` | 结果摘要 |
| `score` | 综合评分，可为空 |
| `created_at` | 创建时间 |

### 8.3 `favorites`

保存收藏关系。

| 字段 | 说明 |
|---|---|
| `id` | 收藏 ID |
| `user_id` | 用户 ID |
| `calc_record_id` | 测算记录 ID |
| `calc_type` | 冗余类型，方便列表筛选 |
| `created_at` | 收藏时间 |

唯一约束：`user_id + calc_record_id`。

### 8.4 `chat_messages`

保存 AI 问答记录。

| 字段 | 说明 |
|---|---|
| `id` | 消息 ID |
| `user_id` | 用户 ID |
| `question` | 用户问题 |
| `answer` | 回答 |
| `sources_json` | 参考来源 JSON |
| `related_questions_json` | 相关问题 JSON |
| `created_at` | 创建时间 |

### 8.5 Redis 使用

Redis 第一阶段主要用于：

- 后续 Token 黑名单 / 登出失效扩展。
- 黄历热点数据缓存。
- API 限流扩展。

第一阶段可以接入 Redis 配置，但不强依赖复杂缓存逻辑。

## 9. API 设计

### 9.1 认证模块

| 方法 | 路径 | 说明 |
|---|---|---|
| `POST` | `/api/auth/register` | 注册 |
| `POST` | `/api/auth/login` | 登录 |
| `POST` | `/api/auth/logout` | 退出登录 |
| `GET` | `/api/auth/me` | 当前登录用户 |

### 9.2 用户模块

| 方法 | 路径 | 说明 |
|---|---|---|
| `GET` | `/api/user/profile` | 获取用户资料 |
| `PUT` | `/api/user/profile` | 更新用户资料 |
| `PUT` | `/api/user/settings` | 更新字体、语音、深色模式等设置 |

### 9.3 测算模块

| 方法 | 路径 | 说明 |
|---|---|---|
| `POST` | `/api/calc/bazi` | 八字测算 |
| `POST` | `/api/calc/constellation` | 星座运势 |
| `POST` | `/api/calc/tarot` | 塔罗占卜 |
| `POST` | `/api/calc/name` | 姓名分析 |
| `POST` | `/api/calc/zodiac` | 生肖运势 |
| `POST` | `/api/calc/character` | 测字 |
| `GET` | `/api/calc/history` | 测算历史 |
| `GET` | `/api/calc/records/{id}` | 测算详情 |

### 9.4 收藏模块

| 方法 | 路径 | 说明 |
|---|---|---|
| `GET` | `/api/favorites` | 收藏列表 |
| `POST` | `/api/favorites` | 添加收藏 |
| `DELETE` | `/api/favorites/{id}` | 删除收藏 |
| `DELETE` | `/api/favorites/by-record/{recordId}` | 按测算记录取消收藏 |

### 9.5 黄历模块

| 方法 | 路径 | 说明 |
|---|---|---|
| `GET` | `/api/lunar/today` | 今日黄历 |
| `GET` | `/api/lunar/date` | 指定日期黄历 |
| `GET` | `/api/lunar/month` | 月视图黄历 |
| `GET` | `/api/lunar/jiri` | 择吉查询 |

### 9.6 问答模块

| 方法 | 路径 | 说明 |
|---|---|---|
| `POST` | `/api/chat/ask` | AI 问答 |
| `GET` | `/api/chat/history` | 问答历史 |

### 9.7 统一响应结构

成功：

```json
{
  "code": "OK",
  "message": "success",
  "data": {}
}
```

失败：

```json
{
  "code": "VALIDATION_ERROR",
  "message": "手机号格式不正确",
  "data": null
}
```

常见错误码：

- `OK`
- `VALIDATION_ERROR`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `NOT_FOUND`
- `DUPLICATE_RESOURCE`
- `BUSINESS_ERROR`
- `EXTERNAL_SERVICE_ERROR`
- `INTERNAL_ERROR`

## 10. 前端设计

### 10.1 页面结构

```text
frontend/
├── pages/
│   ├── auth/
│   │   ├── login.vue
│   │   └── register.vue
│   ├── home/
│   │   └── index.vue
│   ├── calc/
│   │   ├── bazi.vue
│   │   ├── constellation.vue
│   │   ├── tarot.vue
│   │   ├── name.vue
│   │   ├── zodiac.vue
│   │   ├── character.vue
│   │   └── result.vue
│   ├── lunar/
│   │   ├── index.vue
│   │   └── jiri.vue
│   ├── chat/
│   │   └── index.vue
│   ├── profile/
│   │   ├── index.vue
│   │   ├── history.vue
│   │   ├── favorites.vue
│   │   └── settings.vue
│   └── common/
│       └── webview-placeholder.vue
```

### 10.2 底部导航

推荐使用四个主 Tab：

| Tab | 页面 | 说明 |
|---|---|---|
| 首页 | `pages/home/index` | 功能入口、今日黄历摘要 |
| 黄历 | `pages/lunar/index` | 完整黄历模块 |
| 问答 | `pages/chat/index` | AI 命理问答 |
| 我的 | `pages/profile/index` | 用户资料、历史、收藏、设置 |

测算入口聚合在首页。

### 10.3 首页

首页包含：

- 顶部欢迎区。
- 今日黄历摘要。
- 六类测算入口。
- 传统风格功能卡片。
- “仅供参考，请理性看待”提示。

未登录用户点击测算时跳转登录。登录后进入对应测算表单。

### 10.4 六类测算页面

统一结构：

```text
顶部标题
说明卡片
输入表单
开始测算按钮
底部提示
```

字段：

| 测算 | 字段 |
|---|---|
| 八字 | 出生日期、出生时间/时辰、性别 |
| 星座 | 星座、时间范围 |
| 塔罗 | 问题、牌阵类型 |
| 姓名 | 姓名、性别 |
| 生肖 | 生肖或出生年份、时间范围 |
| 测字 | 输入方式、单个汉字、问题方向 |

测字页面按 UI 文档重点实现：大输入区域、拍照识别按钮、问题方向选择器、加载态、结果页大字展示、解读卡片、建议卡片。

### 10.5 测算结果页

结果页统一用于六类测算：

- 测算类型标题。
- 综合摘要。
- 评分/吉凶标签。
- 分段结果卡片。
- 幸运提示 / 建议。
- 收藏按钮。
- 分享按钮占位。
- 重新测算。
- 返回首页。

### 10.6 黄历模块

黄历 Tab 包含：

- 月视图。
- 今日宜忌。
- 指定日期详情。
- 时辰吉凶列表。
- 生肖相冲提示。
- 择吉入口。

择吉页面包含事项类型、日期范围、查询按钮、吉日列表、推荐原因 Mock 文案。

### 10.7 AI 问答页面

包含：

- 聊天消息列表。
- 文本输入框。
- 发送按钮。
- 参考来源占位。
- 相关问题推荐。
- 历史记录入口。

### 10.8 个人中心

包含：

- 用户资料卡片。
- 测算次数统计。
- 历史记录入口。
- 收藏管理入口。
- 设置入口。
- 退出登录。

设置项：

- 大字体模式。
- 语音朗读开关。
- 深色模式。
- 隐私说明入口占位。

### 10.9 前端状态与请求

前端需要：

- `api/request` 统一请求封装。
- 自动注入 token。
- 401 自动跳转登录。
- `store/user` 保存用户与登录态。
- `store/settings` 保存大字体、语音、深色模式。
- 表单统一校验工具。

## 11. 错误处理与安全

### 11.1 错误处理

| 场景 | 错误码 |
|---|---|
| 参数校验失败 | `VALIDATION_ERROR` |
| 未登录 | `UNAUTHORIZED` |
| 无权限访问他人资源 | `FORBIDDEN` |
| 数据不存在 | `NOT_FOUND` |
| 手机号重复 | `DUPLICATE_RESOURCE` |
| 登录密码错误 | `BUSINESS_ERROR` |
| 外部服务失败 | `EXTERNAL_SERVICE_ERROR` |
| 系统异常 | `INTERNAL_ERROR` |

前端处理：

- `UNAUTHORIZED`：跳转登录。
- `VALIDATION_ERROR`：表单提示。
- `BUSINESS_ERROR`：toast 提示。
- `INTERNAL_ERROR`：通用错误页或 toast。
- `EXTERNAL_SERVICE_ERROR`：提示稍后重试。

### 11.2 安全设计

第一阶段实现：

- BCrypt 密码哈希。
- JWT 鉴权。
- 接口权限控制。
- 用户数据归属校验。
- 参数校验。
- CORS 配置。
- 敏感字段不返回前端。
- 日志不打印密码和 token。

## 12. 测试与验收

### 12.1 后端测试

优先覆盖：

- 注册成功和手机号重复。
- 登录成功和密码错误。
- JWT 鉴权。
- 测算接口保存记录。
- 历史只返回当前用户数据。
- 收藏幂等。
- 取消收藏。
- 黄历接口返回稳定数据。
- 问答接口保存历史。

建议测试类型：

- Service 单元测试。
- Controller WebMvc 测试。
- Repository 可选集成测试。

### 12.2 前端验收

第一阶段重点做手动验收清单和关键工具函数测试：

- 登录注册流程。
- 六类测算提交与结果展示。
- 历史记录查看。
- 收藏/取消收藏。
- 黄历日期切换和择吉查询。
- 问答发送与历史展示。
- 退出登录。
- 401 跳转登录。

### 12.3 端到端验收流程

```text
注册 -> 登录 -> 完成六类测算之一 -> 查看历史 -> 收藏 -> 查看收藏 -> 进入黄历 -> 问答 -> 退出登录
```

该流程必须在 Docker Compose 启动后端、MySQL、Redis 后可执行。

## 13. 计划跟踪要求

仓库中维护实时计划文件：

```text
docs/PROJECT_PLAN.md
```

计划文件结构：

```markdown
# 项目计划与执行跟踪

## 状态说明
- pending：未开始
- in_progress：实施中
- completed：已完成
- blocked：阻塞

## 当前总体状态

记录当前阶段、正在实施的任务、最近完成的任务、主要阻塞项和下一步建议。

## 任务列表
| ID | 状态 | 模块 | 任务 | 完成情况 | 负责人/接手提示 |
|---|---|---|---|---|---|
| P0-001 | pending | 计划 | 初始化计划文件 | 尚未开始 | 实施开始前首先完成 |

## 实施中任务

列出所有状态为 `in_progress` 的任务，包含开始时间、相关文件和接手说明。

## 已完成任务记录

按完成时间倒序记录已完成任务，说明完成内容、验证方式和遗留影响。

## 新增任务

开发过程中发现的新需求、技术债、补充测试、文档任务均追加到此处，并同步到任务列表。

## 待解决问题 / 阻塞项

记录状态为 `blocked` 的任务、阻塞原因、当前影响、建议处理人和解除阻塞所需动作。

## 变更记录

记录每次计划文件更新的时间、更新内容和触发原因。
```

执行规则：

- 开始开发某项前，把状态改为 `in_progress`。
- 完成后改为 `completed`，并写清完成内容。
- 遇到问题改为 `blocked`，写清阻塞原因和建议处理方式。
- 开发中发现新任务立即追加。
- 每次阶段完成同步更新计划。

## 14. 关键取舍

- 第一阶段采用模块化单体，不采用微服务。
- 外部智能能力全部 Mock，但通过 Adapter 保持可替换。
- 测算记录统一使用 `calc_records` 表保存，不为每种测算单独建表。
- 前端以 App 体验优先，保留 H5 调试能力。
- 黄历第一阶段使用稳定 Mock/规则数据，不承诺真实历法精确性。
- 分享、语音、拍照 OCR 优先做入口与能力封装，不接真实服务。

## 15. 后续实施入口

设计获批准后，下一步应调用 writing-plans skill，将本规格拆解为可执行实施计划。实施计划必须先创建并维护 `docs/PROJECT_PLAN.md`，后续所有开发任务都要实时更新该文件。
