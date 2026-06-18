<template>
  <view class="calc-page">
    <BaseCard>
      <view class="form">
        <view class="form-title">姓名分析</view>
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
        <view class="error" v-if="error">{{ error }}</view>
        <BaseButton :disabled="loading" @click="handleSubmit">
          {{ loading ? '分析中...' : '开始分析' }}
        </BaseButton>
      </view>
    </BaseCard>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { calculateName } from '@/api/calc'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const form = ref({ name: '', gender: 0, birthDate: '' })
const loading = ref(false)
const error = ref('')

const genderOptions = ['男', '女']

const onGenderChange = (e) => {
  form.value.gender = e.detail.value
}
const onDateChange = (e) => {
  form.value.birthDate = e.detail.value
}

const handleSubmit = async () => {
  error.value = ''
  if (!form.value.name) {
    error.value = '请输入姓名'
    return
  }
  loading.value = true
  try {
    const data = await calculateName({
      name: form.value.name,
      gender: genderOptions[form.value.gender],
      birthDate: form.value.birthDate
    })
    uni.navigateTo({ url: `/pages/calc/result?recordId=${data.recordId}` })
  } catch (e) {
    error.value = e.message || '分析失败'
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
