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
