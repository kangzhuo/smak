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
