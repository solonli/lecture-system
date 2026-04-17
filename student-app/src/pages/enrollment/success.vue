<template>
  <view class="page-success">
    <view class="page-success__content">
      <view class="page-success__icon-wrap">
        <text class="page-success__icon">&#x2714;</text>
      </view>
      <text class="page-success__title">报名成功</text>
      <text class="page-success__desc">您已成功报名该讲座，请按时参加</text>

      <view class="page-success__info card">
        <text class="page-success__info-title">{{ lecture.title }}</text>
        <view class="page-success__info-row">
          <text class="page-success__info-label">时间</text>
          <text class="page-success__info-value">{{ formatDateTime(lecture.startTime) }}</text>
        </view>
        <view class="page-success__info-row">
          <text class="page-success__info-label">地点</text>
          <text class="page-success__info-value">{{ lecture.location }}</text>
        </view>
      </view>

      <view class="page-success__actions">
        <view class="page-success__btn btn-primary" @click="goQrcode">
          <text>查看签到码</text>
        </view>
        <view class="page-success__btn page-success__btn-outline" @click="goDetail">
          <text>返回详情</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { Lecture } from '@/types'
import { getLectureDetail } from '@/api/lecture'
import { formatDateTime } from '@/utils/format'

const lecture = ref<Lecture>({} as Lecture)
const lectureId = ref(0)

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

function goQrcode() {
  uni.redirectTo({ url: `/pages/enrollment/qrcode?id=${lectureId.value}` })
}

function goDetail() {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
.page-success {
  min-height: 100vh;
  background-color: $bg-color;
  display: flex;
  flex-direction: column;
  align-items: center;

  &__content {
    padding: 120rpx 48rpx 48rpx;
    width: 100%;
  }

  &__icon-wrap {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    background-color: $success-color;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 32rpx;
  }

  &__icon {
    font-size: 60rpx;
    color: #FFFFFF;
  }

  &__title {
    font-size: 40rpx;
    font-weight: 600;
    color: $title-color;
    text-align: center;
    margin-bottom: 16rpx;
    display: block;
  }

  &__desc {
    font-size: 28rpx;
    color: $secondary-color;
    text-align: center;
    margin-bottom: 48rpx;
    display: block;
  }

  &__info {
    margin-bottom: 48rpx;
  }

  &__info-title {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 24rpx;
    display: block;
  }

  &__info-row {
    display: flex;
    flex-direction: row;
    margin-bottom: 16rpx;
  }

  &__info-label {
    font-size: 26rpx;
    color: $secondary-color;
    width: 80rpx;
    flex-shrink: 0;
  }

  &__info-value {
    font-size: 26rpx;
    color: $text-color;
    flex: 1;
  }

  &__actions {
    display: flex;
    flex-direction: column;
    gap: 24rpx;
  }

  &__btn {
    text-align: center;
  }

  &__btn-outline {
    border: 2rpx solid $primary-color;
    border-radius: 44rpx;
    height: 88rpx;
    line-height: 88rpx;
    color: $primary-color;
    font-size: 32rpx;
    font-weight: 500;
  }
}
</style>
