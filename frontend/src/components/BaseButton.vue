<template>
  <view
    class="base-button"
    :class="{ 'base-button--disabled': disabled }"
    @click="handleClick"
  >
    <slot />
  </view>
</template>

<script setup>
const props = defineProps({
  disabled: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['click'])

const handleClick = () => {
  if (!props.disabled) {
    emit('click')
  }
}
</script>

<style scoped lang="scss">
.base-button {
  padding: 24rpx 48rpx;
  background: #8B4513;
  color: #FFF8DC;
  border-radius: 48rpx;
  font-size: 32rpx;
  font-weight: 600;
  text-align: center;
  transition: opacity 0.2s;
}

.base-button--disabled {
  opacity: 0.5;
  pointer-events: none;
}
</style>
