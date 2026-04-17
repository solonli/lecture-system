<template>
  <view class="expert-card" @click="handleClick">
    <image
      class="expert-card__avatar"
      :src="expert.avatar || '/static/default-avatar.png'"
      mode="aspectFill"
    />
    <view class="expert-card__info">
      <view class="expert-card__name-row">
        <text class="expert-card__name">{{ expert.name }}</text>
        <text class="expert-card__title">{{ expert.title }}</text>
      </view>
      <text class="expert-card__org">{{ expert.organization }}</text>
      <text class="expert-card__bio text-ellipsis">{{ expert.bio }}</text>
      <view class="expert-card__stats">
        <text class="expert-card__stat">讲座 {{ expert.lectureCount }} 场</text>
        <text class="expert-card__stat">评分 {{ expert.rating }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { Expert } from '@/types'

const props = defineProps<{
  expert: Expert
}>()

const emit = defineEmits<{
  (e: 'click', expert: Expert): void
}>()

function handleClick() {
  emit('click', props.expert)
}
</script>

<style lang="scss" scoped>
.expert-card {
  display: flex;
  flex-direction: row;
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);

  &__avatar {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    margin-right: 24rpx;
    flex-shrink: 0;
  }

  &__info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
    overflow: hidden;
  }

  &__name-row {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 8rpx;
  }

  &__name {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-right: 12rpx;
  }

  &__title {
    font-size: 24rpx;
    color: $primary-color;
    background-color: rgba(24, 144, 255, 0.1);
    padding: 2rpx 12rpx;
    border-radius: 8rpx;
  }

  &__org {
    font-size: 24rpx;
    color: $secondary-color;
    margin-bottom: 8rpx;
  }

  &__bio {
    font-size: 24rpx;
    color: $text-color;
    margin-bottom: 8rpx;
  }

  &__stats {
    display: flex;
    flex-direction: row;
    gap: 24rpx;
  }

  &__stat {
    font-size: 22rpx;
    color: $secondary-color;
  }
}
</style>
