<template>
  <view class="page-live">
    <!-- 直播播放区域 -->
    <view class="page-live__player">
      <view class="page-live__player-placeholder">
        <text class="page-live__player-icon">&#x25B6;</text>
        <text class="page-live__player-text">直播播放区域</text>
      </view>
    </view>

    <!-- 直播信息 -->
    <view class="page-live__info card">
      <view class="page-live__status">
        <view class="page-live__live-dot" />
        <text class="page-live__live-text">直播中</text>
      </view>
      <text class="page-live__title">{{ lecture.title }}</text>
      <view class="page-live__meta">
        <text class="page-live__meta-item">{{ lecture.expertName }}</text>
        <text class="page-live__meta-item">{{ formatDateTime(lecture.startTime) }}</text>
      </view>
    </view>

    <!-- 互动区域 -->
    <view class="page-live__chat card">
      <text class="page-live__chat-title">互动讨论</text>
      <scroll-view scroll-y class="page-live__chat-list">
        <view v-for="(msg, index) in messages" :key="index" class="page-live__msg">
          <text class="page-live__msg-name">{{ msg.name }}:</text>
          <text class="page-live__msg-content">{{ msg.content }}</text>
        </view>
        <view v-if="messages.length === 0" class="page-live__chat-empty">
          <text class="page-live__chat-empty-text">暂无讨论，快来参与吧</text>
        </view>
      </scroll-view>
      <view class="page-live__chat-input-wrap">
        <input
          class="page-live__chat-input"
          type="text"
          placeholder="发送消息..."
          v-model="inputMsg"
          confirm-type="send"
          @confirm="sendMessage"
        />
        <view class="page-live__chat-send" @click="sendMessage">
          <text class="page-live__chat-send-text">发送</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { Lecture } from '@/types'
import { getLectureDetail } from '@/api/lecture'
import { formatDateTime } from '@/utils/format'

const lecture = ref<Lecture>({} as Lecture)
const lectureId = ref(0)
const inputMsg = ref('')
const messages = reactive<{ name: string; content: string }[]>([])

onLoad((options: any) => {
  if (options?.id) {
    lectureId.value = Number(options.id)
    loadDetail()
  }
})

async function loadDetail() {
  try {
    const res = await getLectureDetail(lectureId.value)
    lecture.value = res.data
  } catch {
    // 错误已在request中处理
  }
}

function sendMessage() {
  if (!inputMsg.value.trim()) return
  messages.push({
    name: '我',
    content: inputMsg.value
  })
  inputMsg.value = ''
}
</script>

<style lang="scss" scoped>
.page-live {
  min-height: 100vh;
  background-color: $bg-color;

  &__player {
    width: 100%;
    height: 420rpx;
    background-color: #000;
  }

  &__player-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }

  &__player-icon {
    font-size: 80rpx;
    color: #FFFFFF;
    margin-bottom: 16rpx;
  }

  &__player-text {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.6);
  }

  &__info {
    margin: 24rpx;
  }

  &__status {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 16rpx;
  }

  &__live-dot {
    width: 16rpx;
    height: 16rpx;
    border-radius: 50%;
    background-color: $danger-color;
    margin-right: 8rpx;
    animation: blink 1.5s ease-in-out infinite;
  }

  &__live-text {
    font-size: 24rpx;
    color: $danger-color;
    font-weight: 500;
  }

  &__title {
    font-size: 34rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 12rpx;
    display: block;
  }

  &__meta {
    display: flex;
    flex-direction: row;
    gap: 24rpx;
  }

  &__meta-item {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__chat {
    margin: 0 24rpx;
    flex: 1;
  }

  &__chat-title {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 16rpx;
    display: block;
  }

  &__chat-list {
    height: 400rpx;
    margin-bottom: 16rpx;
  }

  &__chat-empty {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 400rpx;
  }

  &__chat-empty-text {
    font-size: 26rpx;
    color: $secondary-color;
  }

  &__msg {
    margin-bottom: 16rpx;
  }

  &__msg-name {
    font-size: 26rpx;
    color: $primary-color;
    font-weight: 500;
    margin-right: 8rpx;
  }

  &__msg-content {
    font-size: 26rpx;
    color: $text-color;
  }

  &__chat-input-wrap {
    display: flex;
    flex-direction: row;
    align-items: center;
    gap: 16rpx;
  }

  &__chat-input {
    flex: 1;
    height: 72rpx;
    background-color: #F5F5F5;
    border-radius: 36rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
  }

  &__chat-send {
    padding: 12rpx 32rpx;
    background-color: $primary-color;
    border-radius: 36rpx;
    flex-shrink: 0;
  }

  &__chat-send-text {
    font-size: 28rpx;
    color: #FFFFFF;
  }
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}
</style>
