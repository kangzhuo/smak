<template>
  <view class="result-page" v-if="record">
    <BaseCard>
      <view class="result-header">
        <view class="result-type">{{ record.calcType }}</view>
        <view class="result-score" v-if="record.result && record.result.score">
          <text class="score-number">{{ record.result.score }}</text>
          <text class="score-label">分</text>
        </view>
      </view>

      <view class="result-summary" v-if="record.result && record.result.summary">
        {{ record.result.summary }}
      </view>

      <ResultSection v-if="record.result && record.result.sections && record.result.sections.length" v-for="(section, index) in record.result.sections" :key="index" :title="section.title">
        <view class="section-content">{{ section.content }}</view>
      </ResultSection>

      <ResultSection v-if="record.result && record.result.suggestions && record.result.suggestions.length" title="建议">
        <view class="suggestions">
          <view v-for="(suggestion, index) in record.result.suggestions" :key="index" class="suggestion-item">
            • {{ suggestion }}
          </view>
        </view>
      </ResultSection>

      <ResultSection v-if="record.result && record.result.luckyTips" title="开运贴士">
        <view class="lucky-tips">{{ record.result.luckyTips }}</view>
      </ResultSection>

      <view class="disclaimer" v-if="record.result && record.result.disclaimer">
        {{ record.result.disclaimer }}
      </view>

      <view class="actions">
        <BaseButton @click="toggleFavorite" :style="{ background: isFavorited ? '#D4AF37' : '#8B4513' }">
          {{ isFavorited ? '❤️ 已收藏' : '🤍 收藏' }}
        </BaseButton>
        <BaseButton @click="handleShare" style="margin-top: 16rpx; background: #666;">
          📤 分享
        </BaseButton>
      </view>
    </BaseCard>
  </view>

  <view class="loading" v-else-if="loading">
    加载中...
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getRecord } from '@/api/calc'
import { addFavorite, removeFavoriteByRecord, listFavorites } from '@/api/favorite'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'
import ResultSection from '@/components/ResultSection.vue'

const record = ref(null)
const loading = ref(true)
const isFavorited = ref(false)
let recordId = null

const loadRecord = async () => {
  try {
    const pages = getCurrentPages()
    const currentPage = pages[pages.length - 1]
    const options = currentPage.options
    recordId = options.recordId
    if (recordId) {
      record.value = await getRecord(recordId)
      await checkFavorite()
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const checkFavorite = async () => {
  try {
    const favorites = await listFavorites()
    if (favorites && favorites.length) {
      isFavorited.value = favorites.some(f => f.recordId === record.value.id)
    }
  } catch (e) {
    // ignore
  }
}

const toggleFavorite = async () => {
  try {
    if (isFavorited.value) {
      await removeFavoriteByRecord(record.value.id)
      isFavorited.value = false
      uni.showToast({ title: '已取消收藏', icon: 'success' })
    } else {
      await addFavorite({ recordId: record.value.id })
      isFavorited.value = true
      uni.showToast({ title: '收藏成功', icon: 'success' })
    }
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const handleShare = () => {
  uni.showToast({ title: '分享功能将在后续版本接入', icon: 'none' })
}

onMounted(() => {
  loadRecord()
})
</script>

<style scoped lang="scss">
.result-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #FDF5E6;
}
.loading {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #FDF5E6;
  color: #8B7355;
  font-size: 32rpx;
}
.result-header {
  text-align: center;
  margin-bottom: 32rpx;
  padding-bottom: 32rpx;
  border-bottom: 2rpx solid #D4AF37;
}
.result-type {
  font-size: 36rpx;
  font-weight: 700;
  color: #8B4513;
  margin-bottom: 16rpx;
}
.result-score {
  display: flex;
  align-items: baseline;
  justify-content: center;
}
.score-number {
  font-size: 80rpx;
  font-weight: 700;
  color: #D4AF37;
}
.score-label {
  font-size: 28rpx;
  color: #8B7355;
  margin-left: 8rpx;
}
.result-summary {
  font-size: 32rpx;
  line-height: 1.8;
  color: #333;
  margin-bottom: 32rpx;
  text-align: center;
}
.section-content {
  font-size: 30rpx;
  line-height: 1.8;
  color: #333;
}
.suggestions {
  font-size: 30rpx;
  line-height: 2;
  color: #333;
}
.suggestion-item {
  margin-bottom: 8rpx;
}
.lucky-tips {
  font-size: 30rpx;
  line-height: 1.8;
  color: #333;
}
.disclaimer {
  text-align: center;
  font-size: 24rpx;
  color: #8B7355;
  margin: 48rpx 0 32rpx;
  padding: 24rpx;
  border-top: 2rpx solid #D4AF37;
}
.actions {
  margin-top: 24rpx;
}
</style>
