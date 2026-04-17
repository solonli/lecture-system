<template>
  <view class="lecture-card card" @tap="$emit('click', lecture)">
    <view class="lecture-card__header">
      <view class="lecture-card__title">{{ lecture.title }}</view>
      <view :class="['tag', getLectureStatusTag(lecture.status)]">
        {{ getLectureStatusText(lecture.status) }}
      </view>
    </view>
    <view class="lecture-card__info">
      <view class="lecture-card__info-item">
        <text class="info-icon">&#x1F4C5;</text>
        <text class="info-text">{{ formatDateTime(lecture.startTime, 'short') }}</text>
      </view>
      <view class="lecture-card__info-item">
        <text class="info-icon">&#x1F4CD;</text>
        <text class="info-text">{{ lecture.location }}</text>
      </view>
    </view>
    <view class="lecture-card__footer">
      <view class="lecture-card__stat">
        <text class="stat-label">报名人数</text>
        <text class="stat-value">{{ lecture.enrolledCount }}/{{ lecture.maxParticipants }}</text>
      </view>
      <view class="lecture-card__stat">
        <text class="stat-label">签到人数</text>
        <text class="stat-value">{{ lecture.signinCount }}</text>
      </view>
      <view class="lecture-card__stat" v-if="lecture.averageScore > 0">
        <text class="stat-label">评分</text>
        <text class="stat-value text-primary">{{ lecture.averageScore.toFixed(1) }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { Lecture } from '@/types'
import { formatDateTime, getLectureStatusText, getLectureStatusTag } from '@/utils/format'

defineProps<{
  lecture: Lecture
}>()

defineEmits<{
  (e: 'click', lecture: Lecture): void
}>()
</script>

<style lang="scss" scoped>
.lecture-card {
  &__header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20rpx;
  }

  &__title {
    flex: 1;
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-right: 16rpx;
    line-height: 1.4;
  }

  &__info {
    margin-bottom: 20rpx;
  }

  &__info-item {
    display: flex;
    align-items: center;
    margin-bottom: 8rpx;
  }

  .info-icon {
    font-size: 24rpx;
    margin-right: 8rpx;
  }

  .info-text {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__footer {
    display: flex;
    justify-content: space-between;
    padding-top: 16rpx;
    border-top: 2rpx solid $border-color;
  }

  &__stat {
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .stat-label {
    font-size: 22rpx;
    color: $secondary-color;
    margin-bottom: 4rpx;
  }

  .stat-value {
    font-size: 28rpx;
    font-weight: 600;
    color: $title-color;
  }
}
</style>
