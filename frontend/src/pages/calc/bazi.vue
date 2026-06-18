<template>
  <view class="calc-page">
    <BaseCard>
      <view class="form">
        <view class="form-title">八字测算</view>
        <view class="form-item">
          <view class="label">姓名</view>
          <input class="input" v-model="form.name" placeholder="请输入姓名" />
        </view>
        <view class="form-item">
          <view class="label">性别</view>
          <picker mode="selector" :range="genderOptions" @change="onGenderChange">
            <view class="picker">{{ genderOptions[form.gender] || '请选择' }}</view>
          </picker>
        </view>
        <view class="form-item">
          <view class="label">出生日期</view>
          <picker mode="date" @change="onDateChange">
            <view class="picker">{{ form.birthDate || '请选择日期' }}</view>
          </picker>
        </view>
        <view class="form-item">
          <view class="label">出生时辰</view>
          <picker mode="selector" :range="timeOptions" @change="onTimeChange">
            <view class="picker">{{ timeOptions[form.birthTime] || '请选择时辰' }}</view>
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
import { calculateBazi } from '@/api/calc'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const form = ref({ name: '', gender: 0, birthDate: '', birthTime: 0 })
const loading = ref(false)
const error = ref('')

const genderOptions = ['男', '女']
const timeOptions = ['子时', '丑时', '寅时', '卯时', '辰时', '巳时', '午时', '未时', '申时', '酉时', '戌时', '亥时']

const onGenderChange = (e) => {
  form.value.gender = e.detail.value
}
const onDateChange = (e) => {
  form.value.birthDate = e.detail.value
}
const onTimeChange = (e) => {
  form.value.birthTime = e.detail.value
}

const handleSubmit = async () => {
  error.value = ''
  if (!form.value.name) {
    error.value = '请输入姓名'
    return
  }
  if (!form.value.birthDate) {
    error.value = '请选择出生日期'
    return
  }
  loading.value = true
  try {
    const data = await calculateBazi(form.value)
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
