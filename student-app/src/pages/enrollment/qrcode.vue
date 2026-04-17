<template>
  <view class="page-qrcode">
    <view class="page-qrcode__content">
      <text class="page-qrcode__title">签到二维码</text>
      <text class="page-qrcode__lecture-name">{{ lecture.title }}</text>

      <!-- 二维码区域 -->
      <view class="page-qrcode__code-wrap">
        <view v-if="qrcode" class="page-qrcode__code">
          <image class="page-qrcode__code-img" :src="qrcode" mode="aspectFit" />
        </view>
        <view v-else class="page-qrcode__code page-qrcode__code--loading">
          <text class="page-qrcode__loading-text">加载中...</text>
        </view>
      </view>

      <!-- 倒计时 -->
      <view class="page-qrcode__countdown">
        <text class="page-qrcode__countdown-text">二维码有效期: {{ countdownText }}</text>
      </view>

      <!-- 签到状态 -->
      <view v-if="checkinStatus === 'checked'" class="page-qrcode__status page-qrcode__status--success">
        <text class="page-qrcode__status-text">已签到</text>
      </view>
      <view v-else-if="checkinStatus === 'absent'" class="page-qrcode__status page-qrcode__status--fail">
        <text class="page-qrcode__status-text">已缺席</text>
      </view>

      <!-- 刷新按钮 -->
      <view v-if="checkinStatus === 'none'" class="page-qrcode__refresh" @click="refreshQrcode">
        <text class="page-qrcode__refresh-text">刷新二维码</text>
      </view>

      <text class="page-qrcode__tip">请在讲座现场出示此二维码进行签到</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { Lecture } from '@/types'
import { getLectureDetail } from '@/api/lecture'
import { getCheckinQrcode } from '@/api/enrollment'

const lecture = ref<Lecture>({} as Lecture)
const lectureId = ref(0)
const qrcode = ref('')
const countdown = ref(60)
const checkinStatus = ref<'none' | 'checked' | 'absent'>('none')
let timer: ReturnType<typeof setInterval> | null = null

const countdownText = computed(() => {
  const minutes = Math.floor(countdown.value / 60)
  const seconds = countdown.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

onLoad((options: any) => {
  if (options?.id) {
    lectureId.value = Number(options.id)
    loadDetail()
    loadQrcode()
  }
})

onMounted(() => {
  timer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    } else {
      refreshQrcode()
    }
  }, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

async function loadDetail() {
  try {
    const res = await getLectureDetail(lectureId.value)
    lecture.value = res.data
    checkinStatus.value = res.data.checkinStatus
  } catch {
    // 错误已在request中处理
  }
}

async function loadQrcode() {
  try {
    const res = await getCheckinQrcode(lectureId.value)
    qrcode.value = res.data.qrcode
    countdown.value = 60
  } catch {
    // 错误已在request中处理
  }
}

async function refreshQrcode() {
  await loadQrcode()
}
</script>

<style lang="scss" scoped>
.page-qrcode {
  min-height: 100vh;
  background-color: $bg-color;
  display: flex;
  flex-direction: column;
  align-items: center;

  &__content {
    padding: 48rpx;
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  &__title {
    font-size: 36rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 16rpx;
  }

  &__lecture-name {
    font-size: 28rpx;
    color: $secondary-color;
    margin-bottom: 48rpx;
  }

  &__code-wrap {
    width: 480rpx;
    height: 480rpx;
    margin-bottom: 32rpx;
  }

  &__code {
    width: 480rpx;
    height: 480rpx;
    background-color: #FFFFFF;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.08);

    &--loading {
      background-color: #F5F5F5;
    }
  }

  &__code-img {
    width: 400rpx;
    height: 400rpx;
  }

  &__loading-text {
    font-size: 28rpx;
    color: $secondary-color;
  }

  &__countdown {
    margin-bottom: 32rpx;
  }

  &__countdown-text {
    font-size: 28rpx;
    color: $text-color;
  }

  &__status {
    padding: 16rpx 48rpx;
    border-radius: 44rpx;
    margin-bottom: 32rpx;

    &--success {
      background-color: rgba(82, 196, 26, 0.1);
    }

    &--fail {
      background-color: rgba(255, 77, 79, 0.1);
    }
  }

  &__status-text {
    font-size: 30rpx;
    font-weight: 500;
  }

  &__status--success .page-qrcode__status-text {
    color: $success-color;
  }

  &__status--fail .page-qrcode__status-text {
    color: $danger-color;
  }

  &__refresh {
    padding: 16rpx 48rpx;
    border: 2rpx solid $primary-color;
    border-radius: 44rpx;
    margin-bottom: 32rpx;
  }

  &__refresh-text {
    font-size: 28rpx;
    color: $primary-color;
  }

  &__tip {
    font-size: 24rpx;
    color: $secondary-color;
    text-align: center;
  }
}
</style>
