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
