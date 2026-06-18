<template>
  <view class="register-page">
    <BaseCard>
      <view class="form">
        <view class="form-title">注册</view>
        <view class="form-item">
          <view class="label">手机号</view>
          <input
            class="input"
            v-model="form.phone"
            type="number"
            placeholder="请输入手机号"
            maxlength="11"
          />
        </view>
        <view class="form-item">
          <view class="label">昵称</view>
          <input
            class="input"
            v-model="form.nickname"
            placeholder="请输入昵称"
          />
        </view>
        <view class="form-item">
          <view class="label">密码</view>
          <input
            class="input"
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
          />
        </view>
        <view class="form-item">
          <view class="label">确认密码</view>
          <input
            class="input"
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
          />
        </view>
        <view class="error" v-if="error">{{ error }}</view>
        <BaseButton :disabled="loading" @click="handleRegister">
          {{ loading ? '注册中...' : '注册' }}
        </BaseButton>
        <view class="link" @click="goToLogin">已有账号？去登录</view>
      </view>
    </BaseCard>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { isPhone, validatePassword } from '@/utils/validators'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const userStore = useUserStore()
const form = ref({ phone: '', nickname: '', password: '', confirmPassword: '' })
const loading = ref(false)
const error = ref('')

const handleRegister = async () => {
  error.value = ''
  if (!isPhone(form.value.phone)) {
    error.value = '请输入正确的手机号'
    return
  }
  if (!form.value.nickname) {
    error.value = '请输入昵称'
    return
  }
  if (!validatePassword(form.value.password)) {
    error.value = '密码长度需在6-32位之间'
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    error.value = '两次输入的密码不一致'
    return
  }
  loading.value = true
  try {
    await userStore.register({
      phone: form.value.phone,
      nickname: form.value.nickname,
      password: form.value.password
    })
    uni.switchTab({ url: '/pages/home/index' })
  } catch (e) {
    error.value = e.message || '注册失败'
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  uni.navigateBack()
}
</script>

<style scoped lang="scss">
.register-page {
  min-height: 100vh;
  padding: 64rpx 32rpx;
  background: #FDF5E6;
}
.form {
  padding: 32rpx 0;
}
.form-title {
  font-size: 48rpx;
  font-weight: 700;
  color: #8B4513;
  text-align: center;
  margin-bottom: 48rpx;
}
.form-item {
  margin-bottom: 32rpx;
}
.label {
  font-size: 28rpx;
  color: #8B7355;
  margin-bottom: 12rpx;
}
.input {
  width: 100%;
  padding: 24rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 12rpx;
  background: #FFF8DC;
  font-size: 32rpx;
}
.error {
  color: #DC143C;
  font-size: 28rpx;
  margin-bottom: 24rpx;
  text-align: center;
}
.link {
  margin-top: 32rpx;
  text-align: center;
  color: #8B4513;
  font-size: 28rpx;
}
</style>
