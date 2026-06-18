<template>
  <view class="settings-page">
    <view v-if="loading" class="loading">加载中...</view>

    <view v-else class="settings-content">
      <!-- 字号设置 -->
      <BaseCard class="setting-card">
        <view class="setting-header">
          <text class="setting-icon">🔤</text>
          <text class="setting-title">字号设置</text>
        </view>
        <view class="setting-options">
          <view
            v-for="option in fontSizeOptions"
            :key="option.value"
            class="setting-option"
            :class="{ 'setting-option--active': settings.fontSizeMode === option.value }"
            @click="setFontSize(option.value)"
          >
            <text class="option-label">{{ option.label }}</text>
            <view v-if="settings.fontSizeMode === option.value" class="option-check">✓</view>
          </view>
        </view>
      </BaseCard>

      <!-- 声音开关 -->
      <BaseCard class="setting-card">
        <view class="setting-row">
          <view class="setting-left">
            <text class="setting-icon">🔊</text>
            <text class="setting-title">声音提醒</text>
          </view>
          <switch
            :checked="settings.voiceEnabled"
            color="#8B4513"
            @change="toggleVoice"
          />
        </view>
      </BaseCard>

      <!-- 深色模式 -->
      <BaseCard class="setting-card">
        <view class="setting-row">
          <view class="setting-left">
            <text class="setting-icon">🌙</text>
            <text class="setting-title">深色模式</text>
          </view>
          <switch
            :checked="settings.darkMode"
            color="#8B4513"
            @change="toggleDarkMode"
          />
        </view>
      </BaseCard>

      <!-- 保存按钮 -->
      <view class="save-section">
        <BaseButton :disabled="saving" @click="saveSettings">
          {{ saving ? '保存中...' : '保存设置' }}
        </BaseButton>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useSettingsStore } from '@/stores/settings'
import { useUserStore } from '@/stores/user'
import BaseCard from '@/components/BaseCard.vue'
import BaseButton from '@/components/BaseButton.vue'

const settingsStore = useSettingsStore()
const userStore = useUserStore()

const loading = ref(true)
const saving = ref(false)

const fontSizeOptions = [
  { value: 'standard', label: '标准' },
  { value: 'large', label: '大' },
  { value: 'extra_large', label: '特大' }
]

const settings = reactive({
  fontSizeMode: 'standard',
  voiceEnabled: false,
  darkMode: false
})

const loadSettings = async () => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  loading.value = true
  try {
    await settingsStore.loadSettings()
    if (settingsStore.settings) {
      Object.assign(settings, settingsStore.settings)
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const setFontSize = (value) => {
  settings.fontSizeMode = value
}

const toggleVoice = (e) => {
  settings.voiceEnabled = e.detail.value
}

const toggleDarkMode = (e) => {
  settings.darkMode = e.detail.value
}

const saveSettings = async () => {
  saving.value = true
  try {
    await settingsStore.updateSettings({
      fontSizeMode: settings.fontSizeMode,
      voiceEnabled: settings.voiceEnabled,
      darkMode: settings.darkMode
    })
    uni.showToast({ title: '保存成功', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadSettings()
})
</script>

<style scoped lang="scss">
.settings-page {
  min-height: 100vh;
  padding: 32rpx;
  background: #FDF5E6;
}

.loading {
  text-align: center;
  padding: 80rpx;
  color: #8B7355;
  font-size: 32rpx;
}

.settings-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.setting-card {
  padding: 32rpx;
}

.setting-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.setting-icon {
  font-size: 36rpx;
}

.setting-title {
  font-size: 32rpx;
  color: #8B4513;
  font-weight: 600;
}

.setting-options {
  display: flex;
  gap: 16rpx;
}

.setting-option {
  flex: 1;
  padding: 20rpx 16rpx;
  border: 2rpx solid #D4AF37;
  border-radius: 16rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  background: #FFF8DC;

  &--active {
    background: #8B4513;
    border-color: #8B4513;
    .option-label {
      color: #FFF8DC;
    }
  }
}

.option-label {
  font-size: 26rpx;
  color: #8B4513;
}

.option-check {
  font-size: 24rpx;
  color: #FFF8DC;
}

.setting-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.setting-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.save-section {
  margin-top: 48rpx;
  padding: 0 32rpx;
}
</style>
