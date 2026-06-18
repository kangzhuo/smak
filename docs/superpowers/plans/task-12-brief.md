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
