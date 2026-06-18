<template>
  <view class="result-section">
    <view class="result-section__title" v-if="title">{{ title }}</view>
    <view class="result-section__content"><slot /></view>
  </view>
</template>

<script setup>
const props = defineProps({
  title: {
    type: String,
    default: ''
  }
})
</script>

<style scoped lang="scss">
.result-section {
  margin-bottom: 32rpx;
}

.result-section__title {
  font-size: 32rpx;
  font-weight: 600;
  color: #8B4513;
  margin-bottom: 16rpx;
}

.result-section__content {
  line-height: 1.6;
}
</style>
