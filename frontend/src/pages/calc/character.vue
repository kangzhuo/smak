<template>
  <view class="calc-page">
    <BaseCard>
      <view class="form">
        <view class="form-title">测字功能</view>
        <view class="form-item">
          <view class="label">请输入一个汉字</view>
          <input class="input character-input" v-model="form.character" placeholder="请输入一个汉字" maxlength="1" />
        </view>
        <view class="form-item">
          <view class="label">或拍照识别</view>
          <BaseButton @click="handleCamera" style="background: #D4AF37;">
            📷 拍照识别
          </BaseButton>
        </view>
        <view class="form-item">
          <view class="label">测算方向</view>
          <picker mode="selector" :range="directionOptions" @change="onDirectionChange">
            <view class="picker">{{ directionOptions[form.direction] || '请选择' }}</view>
          </picker>
        </view>
        <view class="error" v-if="error">{{ error }}</view>
        <BaseButton :disabled="loading" @click="handleSubmit">
          {{ loading ? '测算中...' : '开始测算' }}
        </BaseButton>
      </view>
    </BaseCard>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { calculateCharacter } from '@/api/calc'
import { requireSingleChineseCharacter } from '@/utils/validators'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const form = ref({ character: '', direction: 0 })
const loading = ref(false)
const error = ref('')

const directionOptions = ['事业', '感情', '财运', '健康', '综合']

const onDirectionChange = (e) => {
  form.value.direction = e.detail.value
}

const handleCamera = () => {
  uni.showToast({ title: '拍照识别将在后续版本接入', icon: 'none' })
}

const handleSubmit = async () => {
  error.value = ''
  if (!requireSingleChineseCharacter(form.value.character)) {
    error.value = '请输入一个汉字'
    return
  }
  loading.value = true
  try {
    const data = await calculateCharacter({
      character: form.value.character,
      direction: directionOptions[form.value.direction]
    })
    uni.navigateTo({ url: `/pages/calc/result?recordId=${data.recordId}` })
  } catch (e) {
    error.value = e.message || '测算失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.calc-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #FDF5E6;
}
.form {
  padding: 16rpx 0;
}
.form-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #8B4513;
  text-align: center;
  margin-bottom: 40rpx;
}
.form-item {
  margin-bottom: 32rpx;
}
.label {
  font-size: 28rpx;
  color: #8B7355;
  margin-bottom: 12rpx;
}
.input, .picker {
  width: 100%;
  padding: 24rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 12rpx;
  background: #FFF8DC;
  font-size: 32rpx;
}
.character-input {
  text-align: center;
  font-size: 64rpx;
  padding: 40rpx 24rpx;
}
.picker {
  color: #333;
}
.error {
  color: #DC143C;
  font-size: 28rpx;
  margin-bottom: 24rpx;
  text-align: center;
}
</style>
