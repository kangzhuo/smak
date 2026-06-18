<template>
  <view class="calc-page">
    <BaseCard>
      <view class="form">
        <view class="form-title">塔罗占卜</view>
        <view class="form-item">
          <view class="label">问题类型</view>
          <picker mode="selector" :range="questionOptions" @change="onQuestionChange">
            <view class="picker">{{ questionOptions[form.questionType] || '请选择' }}</view>
          </picker>
        </view>
        <view class="form-item">
          <view class="label">具体问题（选填）</view>
          <textarea class="textarea" v-model="form.question" placeholder="请描述你想占卜的问题" />
        </view>
        <view class="form-item">
          <view class="label">牌阵选择</view>
          <picker mode="selector" :range="spreadOptions" @change="onSpreadChange">
            <view class="picker">{{ spreadOptions[form.spread] || '请选择' }}</view>
          </picker>
        </view>
        <view class="error" v-if="error">{{ error }}</view>
        <BaseButton :disabled="loading" @click="handleSubmit">
          {{ loading ? '抽牌中...' : '开始抽牌' }}
        </BaseButton>
      </view>
    </BaseCard>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { calculateTarot } from '@/api/calc'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const form = ref({ questionType: 0, question: '', spread: 0 })
const loading = ref(false)
const error = ref('')

const questionOptions = ['事业', '感情', '财运', '健康', '综合']
const spreadOptions = ['单张牌', '圣三角', '四元素', '凯尔特十字']

const onQuestionChange = (e) => {
  form.value.questionType = e.detail.value
}
const onSpreadChange = (e) => {
  form.value.spread = e.detail.value
}

const handleSubmit = async () => {
  error.value = ''
  loading.value = true
  try {
    const data = await calculateTarot({
      questionType: questionOptions[form.value.questionType],
      question: form.value.question,
      spread: spreadOptions[form.value.spread]
    })
    uni.navigateTo({ url: `/pages/calc/result?recordId=${data.recordId}` })
  } catch (e) {
    error.value = e.message || '占卜失败'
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
.picker, .textarea {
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
.textarea {
  min-height: 150rpx;
}
.error {
  color: #DC143C;
  font-size: 28rpx;
  margin-bottom: 24rpx;
  text-align: center;
}
</style>
