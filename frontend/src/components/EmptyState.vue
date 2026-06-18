<template>
  <view class="empty-state">
    <view class="empty-state__icon">{{ icon }}</view>
    <view class="empty-state__text">{{ text }}</view>
  </view>
</template>

<script setup>
const props = defineProps({
  icon: {
    type: String,
    default: '📭'
  },
  text: {
    type: String,
    default: '暂无数据'
  }
})
</script>

<style scoped lang="scss">
.empty-state {
  padding: 80rpx 32rpx;
  text-align: center;
}

.empty-state__icon {
  font-size: 96rpx;
  margin-bottom: 24rpx;
}

.empty-state__text {
  font-size: 28rpx;
  color: #8B7355;
}
</style>
