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
