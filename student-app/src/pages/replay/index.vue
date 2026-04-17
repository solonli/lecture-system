<template>
  <view class="page-replay">
    <!-- 播放区域 -->
    <view class="page-replay__player">
      <view class="page-replay__player-placeholder">
        <text class="page-replay__player-icon">&#x25B6;</text>
        <text class="page-replay__player-text">回放播放区域</text>
      </view>
    </view>

    <!-- 回放信息 -->
    <view class="page-replay__info card">
      <text class="page-replay__title">{{ lecture.title }}</text>
      <view class="page-replay__meta">
        <text class="page-replay__meta-item">{{ lecture.expertName }}</text>
        <text class="page-replay__meta-item">{{ formatDateTime(lecture.startTime) }}</text>
      </view>
      <text class="page-replay__desc">{{ lecture.description }}</text>
    </view>

    <!-- 操作按钮 -->
    <view class="page-replay__actions container">
      <view class="page-replay__btn btn-primary" @click="goReview">
        <text>评价讲座</text>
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

function goReview() {
  uni.navigateTo({ url: `/pages/review/create?id=${lectureId.value}` })
}
</script>

<style lang="scss" scoped>
.page-replay {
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
    margin-bottom: 16rpx;
  }

  &__meta-item {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__desc {
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.6;
  }

  &__actions {
    margin-top: 24rpx;
  }

  &__btn {
    text-align: center;
  }
}
</style>
