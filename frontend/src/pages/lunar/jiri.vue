<template>
  <view class="jiri-page">
    <BaseCard class="form-card">
      <!-- 类型选择 -->
      <view class="form-item">
        <view class="form-label">择吉类型</view>
        <picker mode="selector" :range="jiriTypes" range-key="label" @change="onTypeChange">
          <view class="picker">
            {{ selectedType ? selectedType.label : '请选择' }}
            <text class="picker-arrow">›</text>
          </view>
        </picker>
      </view>

      <!-- 开始日期 -->
      <view class="form-item">
        <view class="form-label">开始日期</view>
        <picker mode="date" :value="startDate" @change="onStartDateChange">
          <view class="picker">
            {{ startDate || '请选择' }}
            <text class="picker-arrow">›</text>
          </view>
        </picker>
      </view>

      <!-- 结束日期 -->
      <view class="form-item">
        <view class="form-label">结束日期</view>
        <picker mode="date" :value="endDate" @change="onEndDateChange">
          <view class="picker">
            {{ endDate || '请选择' }}
            <text class="picker-arrow">›</text>
          </view>
        </picker>
      </view>

      <!-- 查询按钮 -->
      <BaseButton :disabled="!canQuery || loading" @click="queryJiri">
        {{ loading ? '查询中...' : '查询吉日' }}
      </BaseButton>
    </BaseCard>

    <!-- 结果区域 -->
    <view v-if="results.length" class="results">
      <view class="results-title">查询结果</view>
      <view class="result-list">
        <view v-for="(result, idx) in results" :key="idx" class="result-item">
          <BaseCard>
            <view class="result-header">
              <view class="result-date">{{ result.dateStr }}</view>
              <view class="result-lunar">{{ result.lunarDate }}</view>
            </view>
            <view class="result-reason" v-if="result.reason">
              {{ result.reason }}
            </view>
            <view class="result-suitable" v-if="result.suitable && result.suitable.length">
              <view class="result-subtitle">宜：</view>
              <view class="tag-list">
                <view v-for="(item, i) in result.suitable" :key="i" class="tag tag--suitable">{{ item }}</view>
              </view>
            </view>
          </BaseCard>
        </view>
      </view>
    </view>

    <EmptyState v-else-if="!loading && hasQueried" icon="📅" text="暂无吉日" />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { getJiri } from '@/api/lunar'
import { useUserStore } from '@/stores/user'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'
import EmptyState from '@/components/EmptyState.vue'

const userStore = useUserStore()

const jiriTypes = [
  { value: 'marriage', label: '结婚' },
  { value: 'business', label: '开业' },
  { value: 'travel', label: '出行' },
  { value: 'move', label: '搬家' },
  { value: 'contract', label: '签约' }
]

const selectedTypeIndex = ref(-1)
const startDate = ref('')
const endDate = ref('')
const results = ref([])
const loading = ref(false)
const hasQueried = ref(false)

const selectedType = computed(() => {
  if (selectedTypeIndex.value >= 0) {
    return jiriTypes[selectedTypeIndex.value]
  }
  return null
})

const canQuery = computed(() => {
  return selectedType.value && startDate.value && endDate.value
})

const onTypeChange = (e) => {
  selectedTypeIndex.value = e.detail.value
}

const onStartDateChange = (e) => {
  startDate.value = e.detail.value
}

const onEndDateChange = (e) => {
  endDate.value = e.detail.value
}

const queryJiri = async () => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  if (!canQuery.value) return

  loading.value = true
  hasQueried.value = true
  try {
    const data = await getJiri({
      type: selectedType.value.value,
      startDate: startDate.value,
      endDate: endDate.value
    })
    results.value = data || []
  } catch (e) {
    uni.showToast({ title: '查询失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.jiri-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #FDF5E6;
}

.form-card {
  margin-bottom: 32rpx;
}

.form-item {
  margin-bottom: 32rpx;

  &:last-of-type {
    margin-bottom: 40rpx;
  }
}

.form-label {
  font-size: 28rpx;
  color: #8B4513;
  font-weight: 600;
  margin-bottom: 16rpx;
}

.picker {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 32rpx;
  background: #FFF8DC;
  border: 2rpx solid #D4AF37;
  border-radius: 16rpx;
  font-size: 28rpx;
  color: #333;
}

.picker-arrow {
  font-size: 32rpx;
  color: #8B7355;
}

.results-title {
  font-size: 32rpx;
  color: #8B4513;
  font-weight: 600;
  margin-bottom: 24rpx;
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.result-header {
  margin-bottom: 16rpx;
}

.result-date {
  font-size: 36rpx;
  color: #8B4513;
  font-weight: 700;
  margin-bottom: 8rpx;
}

.result-lunar {
  font-size: 24rpx;
  color: #8B7355;
}

.result-reason {
  font-size: 28rpx;
  color: #2E7D32;
  margin-bottom: 16rpx;
  line-height: 1.6;
}

.result-subtitle {
  font-size: 24rpx;
  color: #8B7355;
  margin-bottom: 12rpx;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.tag {
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-size: 22rpx;

  &--suitable {
    background: #E8F5E9;
    color: #2E7D32;
  }
}
</style>
