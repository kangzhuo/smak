<template>
  <view class="login-page">
    <BaseCard>
      <view class="form">
        <view class="form-title">登录</view>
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
          <view class="label">密码</view>
          <input
            class="input"
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
          />
        </view>
        <view class="error" v-if="error">{{ error }}</view>
        <BaseButton :disabled="loading" @click="handleLogin">
          {{ loading ? '登录中...' : '登录' }}
        </BaseButton>
        <view class="link" @click="goToRegister">还没有账号？去注册</view>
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
const form = ref({ phone: '', password: '' })
const loading = ref(false)
const error = ref('')

const handleLogin = async () => {
  error.value = ''
  if (!isPhone(form.value.phone)) {
    error.value = '请输入正确的手机号'
    return
  }
  if (!validatePassword(form.value.password)) {
    error.value = '密码长度需在6-32位之间'
    return
  }
  loading.value = true
  try {
    await userStore.login(form.value)
    uni.switchTab({ url: '/pages/home/index' })
  } catch (e) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  uni.navigateTo({ url: '/pages/auth/register' })
}
</script>

<style scoped lang="scss">
.login-page {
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
