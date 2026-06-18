<template>
  <view class="profile-page">
    <view v-if="!userStore.isLoggedIn" class="login-prompt">
      <BaseCard>
        <view class="login-prompt-content">
          <text class="prompt-icon">👤</text>
          <text class="prompt-text">请先登录</text>
          <BaseButton @click="goToLogin">去登录</BaseButton>
        </view>
      </BaseCard>
    </view>

    <view v-else class="profile-content">
      <!-- 用户信息 -->
      <BaseCard class="user-card">
        <view class="user-avatar">👤</view>
        <view class="user-info">
          <view class="user-name">{{ userStore.user?.nickname || '用户' }}</view>
          <view class="user-phone">{{ userStore.user?.phone || '' }}</view>
        </view>
      </BaseCard>

      <!-- 功能菜单 -->
      <BaseCard class="menu-card">
        <view class="menu-item" @click="goToHistory">
          <text class="menu-icon">📜</text>
          <text class="menu-text">测算历史</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToFavorites">
          <text class="menu-icon">⭐</text>
          <text class="menu-text">我的收藏</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToSettings">
          <text class="menu-icon">⚙️</text>
          <text class="menu-text">设置</text>
          <text class="menu-arrow">›</text>
        </view>
      </BaseCard>

      <!-- 退出登录 -->
      <view class="logout-section">
        <BaseButton @click="logout">退出登录</BaseButton>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getProfile } from '@/api/user'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const userStore = useUserStore()

const loadProfile = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const data = await getProfile()
    userStore.user = data
  } catch (e) {
    console.error('Failed to load profile', e)
  }
}

const goToLogin = () => {
  uni.navigateTo({ url: '/pages/auth/login' })
}

const goToHistory = () => {
  uni.navigateTo({ url: '/pages/profile/history' })
}

const goToFavorites = () => {
  uni.navigateTo({ url: '/pages/profile/favorites' })
}

const goToSettings = () => {
  uni.navigateTo({ url: '/pages/profile/settings' })
}

const logout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.clear()
      }
    }
  })
}

onMounted(() => {
  loadProfile()
})

uni.$on('tabItemTap', (e) => {
  if (e.index === 3) {
    loadProfile()
  }
})
</script>

<style scoped lang="scss">
.profile-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #FDF5E6;
}

.login-prompt-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 32rpx;
}

.prompt-icon {
  font-size: 96rpx;
  margin-bottom: 24rpx;
}

.prompt-text {
  font-size: 32rpx;
  color: #8B4513;
  margin-bottom: 32rpx;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
}

.user-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: #FFF8DC;
  border: 3rpx solid #D4AF37;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 56rpx;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 36rpx;
  color: #8B4513;
  font-weight: 600;
  margin-bottom: 8rpx;
}

.user-phone {
  font-size: 24rpx;
  color: #8B7355;
}

.menu-card {
  padding: 0;
  overflow: hidden;
  margin-bottom: 48rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 32rpx;
  border-bottom: 2rpx solid #F5E6D3;

  &:last-child {
    border-bottom: none;
  }
}

.menu-icon {
  font-size: 36rpx;
  margin-right: 16rpx;
}

.menu-text {
  flex: 1;
  font-size: 28rpx;
  color: #8B4513;
}

.menu-arrow {
  font-size: 32rpx;
  color: #8B7355;
}

.logout-section {
  padding: 0 32rpx;
}
</style>
