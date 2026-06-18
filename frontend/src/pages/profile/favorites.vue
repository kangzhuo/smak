<template>
  <view class="favorites-page">
    <view v-if="loading" class="loading">加载中...</view>

    <EmptyState v-else-if="!favorites.length" icon="❤️" text="暂无收藏" />

    <view v-else class="favorite-list">
      <view
        v-for="favorite in favorites"
        :key="favorite.id"
        class="favorite-item"
      >
        <view class="favorite-content" @click="goToResult(favorite.recordId)">
          <view class="favorite-header">
            <view class="favorite-type">{{ favorite.recordType }}</view>
            <view class="favorite-date">{{ formatDate(favorite.createdAt) }}</view>
          </view>
          <view class="favorite-summary" v-if="favorite.recordSummary">{{ favorite.recordSummary }}</view>
        </view>
        <view class="favorite-action" @click.stop="removeFavoriteItem(favorite.id)">
          ❌
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listFavorites, removeFavorite } from '@/api/favorite'
import { useUserStore } from '@/stores/user'
import EmptyState from '@/components/EmptyState.vue'

const userStore = useUserStore()
const favorites = ref([])
const loading = ref(true)

const loadFavorites = async () => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  try {
    const data = await listFavorites()
    favorites.value = data || []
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

const removeFavoriteItem = async (id) => {
  try {
    await removeFavorite(id)
    favorites.value = favorites.value.filter(f => f.id !== id)
    uni.showToast({ title: '已取消收藏', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

onMounted(() => {
  loadFavorites()
})

uni.$on('tabItemTap', (e) => {
  if (e.index === 2) {
    loadFavorites()
  }
})
</script>

<style scoped lang="scss">
.favorites-page {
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
.favorite-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
.favorite-item {
  padding: 32rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 24rpx;
  background: #FFF8DC;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.favorite-content {
  flex: 1;
  margin-right: 24rpx;
}
.favorite-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}
.favorite-type {
  font-size: 32rpx;
  font-weight: 600;
  color: #8B4513;
}
.favorite-date {
  font-size: 24rpx;
  color: #8B7355;
}
.favorite-summary {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.favorite-action {
  font-size: 32rpx;
  padding: 8rpx;
}
</style>
