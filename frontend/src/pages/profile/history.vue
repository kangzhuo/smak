<template>
  <view class="history-page">
    <view v-if="loading" class="loading">加载中...</view>

    <EmptyState v-else-if="!records.length" icon="📜" text="暂无测算记录" />

    <view v-else class="record-list">
      <view
        v-for="record in records"
        :key="record.id"
        class="record-item"
        @click="goToResult(record.id)"
      >
        <view class="record-header">
          <view class="record-type">{{ record.type }}</view>
          <view class="record-date">{{ formatDate(record.createdAt) }}</view>
        </view>
        <view class="record-summary" v-if="record.summary">{{ record.summary }}</view>
        <view class="record-score" v-if="record.score">
          得分: {{ record.score }}分
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getHistory } from '@/api/calc'
import { useUserStore } from '@/stores/user'
import EmptyState from '@/components/EmptyState.vue'

const userStore = useUserStore()
const records = ref([])
const loading = ref(true)

const loadHistory = async () => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  try {
    const data = await getHistory()
    records.value = data || []
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const goToResult = (recordId) => {
  uni.navigateTo({ url: `/pages/calc/result?recordId=${recordId}` })
}

onMounted(() => {
  loadHistory()
})

uni.$on('tabItemTap', (e) => {
  if (e.index === 1) {
    loadHistory()
  }
})
</script>

<style scoped lang="scss">
.history-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #FDF5E6;
}
.loading {
  text-align: center;
  padding: 80rpx;
  color: #8B7355;
  font-size: 32rpx;
}
.record-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
.record-item {
  padding: 32rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 24rpx;
  background: #FFF8DC;
}
.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}
.record-type {
  font-size: 32rpx;
  font-weight: 600;
  color: #8B4513;
}
.record-date {
  font-size: 24rpx;
  color: #8B7355;
}
.record-summary {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 12rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.record-score {
  font-size: 26rpx;
  color: #D4AF37;
  font-weight: 600;
}
</style>
