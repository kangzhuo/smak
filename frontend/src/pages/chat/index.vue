<template>
  <view class="chat-page">
    <!-- 消息列表 -->
    <scroll-view class="message-list" scroll-y="true" :scroll-into-view="scrollToView" scroll-with-animation>
      <EmptyState v-if="!messages.length && !loading" icon="💬" text="开始你的第一次问答" />

      <view v-for="(msg, idx) in messages" :key="idx" :id="'msg-' + idx" class="message-item" :class="'message-item--' + msg.role">
        <view class="message-avatar">{{ msg.role === 'user' ? '👤' : '🤖' }}</view>
        <view class="message-content">
          <view class="message-text">{{ msg.content }}</view>

          <!-- 来源（仅助手消息） -->
          <view v-if="msg.role === 'assistant' && msg.sources && msg.sources.length" class="message-sources">
            <view class="sources-title">参考来源：</view>
            <view v-for="(source, sidx) in msg.sources" :key="sidx" class="source-item">{{ source }}</view>
          </view>

          <!-- 相关问题（仅助手消息） -->
          <view v-if="msg.role === 'assistant' && msg.relatedQuestions && msg.relatedQuestions.length" class="message-related">
            <view class="related-title">相关问题：</view>
            <view
              v-for="(q, qidx) in msg.relatedQuestions"
              :key="qidx"
              class="related-item"
              @click="askRelatedQuestion(q)"
            >
              {{ q }}
            </view>
          </view>
        </view>
      </view>

      <view v-if="loading" class="message-item message-item--assistant">
        <view class="message-avatar">🤖</view>
        <view class="message-content">
          <view class="message-text">正在思考中...</view>
        </view>
      </view>
    </scroll-view>

    <!-- 输入区域 -->
    <view class="input-area">
      <textarea
        class="input-textarea"
        v-model="question"
        placeholder="请输入你的问题..."
        :disabled="loading"
        :maxlength="500"
        auto-height
        show-confirm-bar="{{false}}"
      />
      <view class="send-btn" :class="{ 'send-btn--disabled': !canSend || loading }" @click="sendQuestion">
        发送
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { askChat } from '@/api/chat'
import { useUserStore } from '@/stores/user'
import EmptyState from '@/components/EmptyState.vue'

const userStore = useUserStore()

const messages = ref([])
const question = ref('')
const loading = ref(false)
const scrollToView = ref('')

const canSend = computed(() => {
  return question.value.trim().length > 0
})

const sendQuestion = async () => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  if (!canSend.value || loading.value) return

  const q = question.value.trim()
  question.value = ''

  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: q
  })

  await scrollToBottom()

  loading.value = true
  try {
    const data = await askChat({ question: q })

    // 添加助手消息
    messages.value.push({
      role: 'assistant',
      content: data.answer || '抱歉，我暂时无法回答这个问题。',
      sources: data.sources || [],
      relatedQuestions: data.relatedQuestions || []
    })
  } catch (e) {
    uni.showToast({ title: '发送失败', icon: 'none' })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

const askRelatedQuestion = (q) => {
  question.value = q
  sendQuestion()
}

const scrollToBottom = async () => {
  await nextTick()
  if (messages.value.length > 0) {
    scrollToView.value = 'msg-' + (messages.value.length - 1)
  }
}
</script>

<style scoped lang="scss">
.chat-page {
  min-height: 100vh;
  background: #FDF5E6;
  display: flex;
  flex-direction: column;
}

.message-list {
  flex: 1;
  padding: 32rpx;
  height: 0;
}

.message-item {
  display: flex;
  gap: 16rpx;
  margin-bottom: 32rpx;

  &--user {
    flex-direction: row-reverse;
  }
}

.message-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #FFF8DC;
  border: 2rpx solid #D4AF37;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  max-width: 520rpx;
}

.message-text {
  padding: 24rpx 32rpx;
  border-radius: 24rpx;
  font-size: 28rpx;
  line-height: 1.6;
  word-break: break-word;

  .message-item--user & {
    background: #8B4513;
    color: #FFF8DC;
    border-top-right-radius: 8rpx;
  }

  .message-item--assistant & {
    background: #FFF8DC;
    color: #333;
    border-top-left-radius: 8rpx;
    border: 2rpx solid #D4AF37;
  }
}

.message-sources {
  margin-top: 16rpx;
  padding: 20rpx 24rpx;
  background: rgba(212, 175, 55, 0.1);
  border-radius: 16rpx;
}

.sources-title {
  font-size: 24rpx;
  color: #8B7355;
  margin-bottom: 8rpx;
}

.source-item {
  font-size: 22rpx;
  color: #8B7355;
  margin-bottom: 4rpx;
}

.message-related {
  margin-top: 16rpx;
}

.related-title {
  font-size: 24rpx;
  color: #8B7355;
  margin-bottom: 12rpx;
}

.related-item {
  font-size: 24rpx;
  color: #8B4513;
  padding: 12rpx 20rpx;
  background: rgba(139, 69, 19, 0.08);
  border-radius: 16rpx;
  margin-bottom: 8rpx;
}

.input-area {
  padding: 24rpx 32rpx;
  background: #FFF8DC;
  border-top: 2rpx solid #D4AF37;
  display: flex;
  gap: 16rpx;
  align-items: flex-end;
}

.input-textarea {
  flex: 1;
  background: #FDF5E6;
  border: 2rpx solid #D4AF37;
  border-radius: 32rpx;
  padding: 16rpx 24rpx;
  font-size: 28rpx;
  line-height: 1.5;
  max-height: 200rpx;
}

.send-btn {
  padding: 16rpx 32rpx;
  background: #8B4513;
  color: #FFF8DC;
  border-radius: 32rpx;
  font-size: 28rpx;
  font-weight: 600;
  flex-shrink: 0;
  transition: opacity 0.2s;

  &--disabled {
    opacity: 0.5;
  }
}
</style>
