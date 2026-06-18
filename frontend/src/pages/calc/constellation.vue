<template>
  <view class="calc-page">
    <BaseCard>
      <view class="form">
        <view class="form-title">星座运势</view>
        <view class="form-item">
          <view class="label">选择星座</view>
          <picker mode="selector" :range="constellationOptions" @change="onConstellationChange">
            <view class="picker">{{ constellationOptions[form.constellation] || '请选择星座' }}</view>
          </picker>
        </view>
        <view class="form-item">
          <view class="label">运势类型</view>
          <picker mode="selector" :range="typeOptions" @change="onTypeChange">
            <view class="picker">{{ typeOptions[form.type] || '请选择' }}</view>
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
import { calculateConstellation } from '@/api/calc'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const form = ref({ constellation: 0, type: 0 })
const loading = ref(false)
const error = ref('')

const constellationOptions = ['白羊座', '金牛座', '双子座', '巨蟹座', '狮子座', '处女座', '天秤座', '天蝎座', '射手座', '摩羯座', '水瓶座', '双鱼座']
const typeOptions = ['今日运势', '本周运势', '本月运势', '本年运势']

const onConstellationChange = (e) => {
  form.value.constellation = e.detail.value
}
const onTypeChange = (e) => {
  form.value.type = e.detail.value
}

const handleSubmit = async () => {
  error.value = ''
  loading.value = true
  try {
    const data = await calculateConstellation({
      constellation: constellationOptions[form.value.constellation],
      type: typeOptions[form.value.type]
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
.picker {
  width: 100%;
  padding: 24rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 12rpx;
  background: #FFF8DC;
  font-size: 32rpx;
  color: #333;
}
.error {
  color: #DC143C;
  font-size: 28rpx;
  margin-bottom: 24rpx;
  text-align: center;
}
</style>
