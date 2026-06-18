<template>
  <view class="lunar-page">
    <view v-if="loading" class="loading">加载中...</view>

    <view v-else class="lunar-content">
      <!-- 月份导航 -->
      <view class="month-nav">
        <view class="nav-btn" @click="prevMonth">‹</view>
        <view class="month-title">{{ currentYear }}年{{ currentMonth }}月</view>
        <view class="nav-btn" @click="nextMonth">›</view>
      </view>

      <!-- 星期标题 -->
      <view class="week-header">
        <view v-for="day in weekDays" :key="day" class="week-day">{{ day }}</view>
      </view>

      <!-- 日期网格 -->
      <view class="day-grid">
        <view
          v-for="(day, idx) in monthDays"
          :key="idx"
          class="day-item"
          :class="{ 'day-item--empty': !day.date, 'day-item--selected': isSelected(day.date), 'day-item--today': isToday(day.date) }"
          @click="selectDate(day.date)"
        >
          <view v-if="day.date" class="day-number">{{ day.day }}</view>
          <view v-if="day.lunarDay" class="day-lunar">{{ day.lunarDay }}</view>
        </view>
      </view>

      <!-- 选中日期详情 -->
      <view v-if="selectedDateData" class="date-detail">
        <BaseCard>
          <view class="detail-header">
            <view class="detail-date">{{ selectedDateData.dateStr }}</view>
            <view class="detail-lunar">{{ selectedDateData.lunarDate }}</view>
          </view>

          <!-- 宜 -->
          <view v-if="selectedDateData.suitable && selectedDateData.suitable.length" class="section">
            <view class="section-title">宜</view>
            <view class="tag-list">
              <view v-for="(item, idx) in selectedDateData.suitable" :key="idx" class="tag tag--suitable">{{ item }}</view>
            </view>
          </view>

          <!-- 忌 -->
          <view v-if="selectedDateData.avoid && selectedDateData.avoid.length" class="section">
            <view class="section-title">忌</view>
            <view class="tag-list">
              <view v-for="(item, idx) in selectedDateData.avoid" :key="idx" class="tag tag--avoid">{{ item }}</view>
            </view>
          </view>

          <!-- 生肖相冲 -->
          <view v-if="selectedDateData.clashZodiac" class="section">
            <view class="section-title">生肖相冲</view>
            <view class="clash-text">{{ selectedDateData.clashZodiac }}</view>
          </view>

          <!-- 时辰吉凶 -->
          <view v-if="selectedDateData.hours && selectedDateData.hours.length" class="section">
            <view class="section-title">时辰吉凶</view>
            <view class="hour-list">
              <view v-for="(hour, idx) in selectedDateData.hours" :key="idx" class="hour-item" :class="'hour-item--' + hour.fortune">
                <view class="hour-name">{{ hour.name }}</view>
                <view class="hour-time">{{ hour.time }}</view>
                <view class="hour-fortune">{{ hour.fortune === 'good' ? '吉' : '凶' }}</view>
              </view>
            </view>
          </view>
        </BaseCard>

        <!-- 择吉查询入口 -->
        <view class="jiri-entry" @click="goToJiri">
          <BaseCard>
            <view class="jiri-entry-content">
              <text class="jiri-icon">📅</text>
              <text class="jiri-text">择吉查询</text>
              <text class="jiri-arrow">›</text>
            </view>
          </BaseCard>
        </view>

        <!-- 免责声明 -->
        <view class="disclaimer">
          <text>以上内容仅供参考，不构成决策依据</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getLunarMonth, getLunarDate } from '@/api/lunar'
import { useUserStore } from '@/stores/user'
import BaseCard from '@/components/BaseCard.vue'

const userStore = useUserStore()
const loading = ref(true)
const currentYear = ref(new Date().getFullYear())
const currentMonth = ref(new Date().getMonth() + 1)
const selectedDate = ref('')
const monthData = ref(null)
const selectedDateData = ref(null)

const weekDays = ['日', '一', '二', '三', '四', '五', '六']

const monthDays = computed(() => {
  if (!monthData.value || !monthData.value.days) return []
  return monthData.value.days
})

const loadMonth = async () => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  loading.value = true
  try {
    const data = await getLunarMonth(currentYear.value, currentMonth.value)
    monthData.value = data
    if (!selectedDate.value && data.days) {
      const today = new Date()
      const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
      const todayData = data.days.find(d => d.date === todayStr)
      if (todayData) {
        selectedDate.value = todayStr
        await loadDateDetail(todayStr)
      }
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const loadDateDetail = async (date) => {
  try {
    const data = await getLunarDate(date)
    selectedDateData.value = data
  } catch (e) {
    uni.showToast({ title: '加载详情失败', icon: 'none' })
  }
}

const selectDate = async (date) => {
  if (!date) return
  selectedDate.value = date
  await loadDateDetail(date)
}

const prevMonth = () => {
  currentMonth.value--
  if (currentMonth.value < 1) {
    currentMonth.value = 12
    currentYear.value--
  }
  loadMonth()
}

const nextMonth = () => {
  currentMonth.value++
  if (currentMonth.value > 12) {
    currentMonth.value = 1
    currentYear.value++
  }
  loadMonth()
}

const isSelected = (date) => date === selectedDate.value

const isToday = (date) => {
  const today = new Date()
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
  return date === todayStr
}

const goToJiri = () => {
  uni.navigateTo({ url: '/pages/lunar/jiri' })
}

onMounted(() => {
  loadMonth()
})

uni.$on('tabItemTap', (e) => {
  if (e.index === 1) {
    loadMonth()
  }
})
</script>

<style scoped lang="scss">
.lunar-page {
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

.month-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 32rpx;
  background: #FFF8DC;
  border: 2rpx solid #D4AF37;
  border-radius: 24rpx;
  margin-bottom: 24rpx;
}

.nav-btn {
  font-size: 48rpx;
  color: #8B4513;
  font-weight: 600;
  padding: 0 16rpx;
}

.month-title {
  font-size: 36rpx;
  color: #8B4513;
  font-weight: 600;
}

.week-header {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8rpx;
  margin-bottom: 16rpx;
}

.week-day {
  text-align: center;
  font-size: 24rpx;
  color: #8B7355;
  padding: 16rpx 0;
}

.day-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8rpx;
  margin-bottom: 32rpx;
}

.day-item {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #FFF8DC;
  border: 2rpx solid #D4AF37;
  border-radius: 16rpx;
  padding: 8rpx;

  &--empty {
    background: transparent;
    border-color: transparent;
  }

  &--selected {
    background: #8B4513;
    border-color: #8B4513;
    .day-number, .day-lunar {
      color: #FFF8DC;
    }
  }

  &--today {
    border-color: #D4AF37;
    border-width: 3rpx;
  }
}

.day-number {
  font-size: 28rpx;
  color: #8B4513;
  font-weight: 600;
}

.day-lunar {
  font-size: 20rpx;
  color: #8B7355;
  margin-top: 4rpx;
}

.date-detail {
  margin-top: 24rpx;
}

.detail-header {
  text-align: center;
  margin-bottom: 32rpx;
}

.detail-date {
  font-size: 40rpx;
  color: #8B4513;
  font-weight: 700;
  margin-bottom: 8rpx;
}

.detail-lunar {
  font-size: 28rpx;
  color: #8B7355;
}

.section {
  margin-bottom: 32rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.section-title {
  font-size: 32rpx;
  color: #8B4513;
  font-weight: 600;
  margin-bottom: 16rpx;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.tag {
  padding: 12rpx 24rpx;
  border-radius: 24rpx;
  font-size: 24rpx;

  &--suitable {
    background: #E8F5E9;
    color: #2E7D32;
  }

  &--avoid {
    background: #FFEBEE;
    color: #C62828;
  }
}

.clash-text {
  font-size: 28rpx;
  color: #C62828;
}

.hour-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.hour-item {
  padding: 16rpx;
  border-radius: 16rpx;
  text-align: center;
  background: #FFF8DC;

  &--good {
    background: #E8F5E9;
    border: 2rpx solid #A5D6A7;
    .hour-fortune {
      color: #2E7D32;
    }
  }

  &--bad {
    background: #FFEBEE;
    border: 2rpx solid #EF9A9A;
    .hour-fortune {
      color: #C62828;
    }
  }
}

.hour-name {
  font-size: 24rpx;
  color: #8B4513;
  font-weight: 600;
  margin-bottom: 4rpx;
}

.hour-time {
  font-size: 20rpx;
  color: #8B7355;
  margin-bottom: 4rpx;
}

.hour-fortune {
  font-size: 20rpx;
  font-weight: 600;
}

.jiri-entry {
  margin-top: 24rpx;
}

.jiri-entry-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.jiri-icon {
  font-size: 40rpx;
}

.jiri-text {
  font-size: 32rpx;
  color: #8B4513;
  font-weight: 600;
  flex: 1;
  margin-left: 16rpx;
}

.jiri-arrow {
  font-size: 32rpx;
  color: #8B7355;
}

.disclaimer {
  text-align: center;
  margin-top: 32rpx;
  padding: 24rpx;
  font-size: 24rpx;
  color: #8B7355;
}
</style>
