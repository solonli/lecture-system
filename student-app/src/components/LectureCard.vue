<template>
  <view class="lecture-card" @click="handleClick">
    <image
      class="lecture-card__cover"
      :src="lecture.cover || '/static/default-cover.png'"
      mode="aspectFill"
    />
    <view class="lecture-card__content">
      <view class="lecture-card__header">
        <text class="lecture-card__title text-ellipsis-2">{{ lecture.title }}</text>
        <StatusTag :status="lecture.status" />
      </view>
      <view class="lecture-card__info">
        <view class="lecture-card__info-item">
          <text class="lecture-card__icon">&#x1F4C5;</text>
          <text class="lecture-card__text">{{ formatDate(lecture.startTime) }}</text>
        </view>
        <view class="lecture-card__info-item">
          <text class="lecture-card__icon">&#x1F4CD;</text>
          <text class="lecture-card__text text-ellipsis">{{ lecture.location }}</text>
        </view>
        <view class="lecture-card__info-item">
          <text class="lecture-card__icon">&#x1F464;</text>
          <text class="lecture-card__text">{{ lecture.expertName }} {{ lecture.expertTitle }}</text>
        </view>
      </view>
      <view class="lecture-card__footer">
        <view class="lecture-card__enrollment">
          <text class="lecture-card__count">{{ lecture.enrolledCount }}/{{ lecture.capacity }}人</text>
        </view>
        <view
          v-if="lecture.isCollected"
          class="lecture-card__collect collected"
          @click.stop="handleCollect"
        >
          <text class="lecture-card__collect-icon">&#x2764;</text>
        </view>
        <view
          v-else
          class="lecture-card__collect"
          @click.stop="handleCollect"
        >
          <text class="lecture-card__collect-icon">&#x2661;</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { Lecture } from '@/types'
import { formatDate } from '@/utils/format'
import StatusTag from './StatusTag.vue'

const props = defineProps<{
  lecture: Lecture
}>()

const emit = defineEmits<{
  (e: 'click', lecture: Lecture): void
  (e: 'collect', lecture: Lecture): void
}>()

function handleClick() {
  emit('click', props.lecture)
}

function handleCollect() {
  emit('collect', props.lecture)
}
</script>

<style lang="scss" scoped>
.lecture-card {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  overflow: hidden;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);

  &__cover {
    width: 100%;
    height: 320rpx;
  }

  &__content {
    padding: 20rpx 24rpx;
  }

  &__header {
    display: flex;
    flex-direction: row;
    align-items: flex-start;
    justify-content: space-between;
    margin-bottom: 16rpx;
  }

  &__title {
    flex: 1;
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    line-height: 1.4;
    margin-right: 16rpx;
  }

  &__info {
    margin-bottom: 16rpx;
  }

  &__info-item {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 8rpx;
  }

  &__icon {
    font-size: 24rpx;
    margin-right: 8rpx;
  }

  &__text {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__footer {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    padding-top: 16rpx;
    border-top: 1rpx solid $border-color;
  }

  &__count {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__collect {
    padding: 8rpx;
  }

  &__collect-icon {
    font-size: 36rpx;
    color: $secondary-color;
  }

  &__collect.collected .lecture-card__collect-icon {
    color: $danger-color;
  }
}
</style>
