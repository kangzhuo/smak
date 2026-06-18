<template>
  <view class="home-page">
    <view class="hero-card">
      <text class="title">AI算命APP</text>
      <text class="subtitle">传统文化与现代技术结合，测算结果仅供参考</text>
    </view>

    <view class="calc-grid">
      <view
        v-for="item in calcEntries"
        :key="item.path"
        class="calc-item"
        @click="navigateTo(item.path)"
      >
        <view class="calc-icon">{{ item.icon }}</view>
        <view class="calc-title">{{ item.title }}</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const calcEntries = [
  { title: '八字测算', path: '/pages/calc/bazi', icon: '📅' },
  { title: '星座运势', path: '/pages/calc/constellation', icon: '⭐' },
  { title: '塔罗占卜', path: '/pages/calc/tarot', icon: '🃏' },
  { title: '姓名分析', path: '/pages/calc/name', icon: '📝' },
  { title: '生肖运势', path: '/pages/calc/zodiac', icon: '🐲' },
  { title: '测字功能', path: '/pages/calc/character', icon: '✍️' }
]

const navigateTo = (path) => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  uni.navigateTo({ url: path })
}
</script>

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
  margin-bottom: 48rpx;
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
.calc-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24rpx;
}
.calc-item {
  padding: 48rpx 32rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 24rpx;
  background: #FFF8DC;
  text-align: center;
  transition: transform 0.2s;
}
.calc-item:active {
  transform: scale(0.98);
}
.calc-icon {
  font-size: 64rpx;
  margin-bottom: 16rpx;
}
.calc-title {
  font-size: 28rpx;
  color: #8B4513;
  font-weight: 600;
}
</style>
