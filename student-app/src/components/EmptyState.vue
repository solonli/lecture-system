<template>
  <view class="empty-state">
    <image
      v-if="image"
      class="empty-state__image"
      :src="image"
      mode="aspectFit"
    />
    <text class="empty-state__text">{{ text }}</text>
    <view v-if="actionText" class="empty-state__action" @click="$emit('action')">
      <text class="empty-state__action-text">{{ actionText }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
defineProps<{
  text?: string
  image?: string
  actionText?: string
}>()

defineEmits<{
  (e: 'action'): void
}>()
</script>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 48rpx;

  &__image {
    width: 240rpx;
    height: 240rpx;
    margin-bottom: 32rpx;
  }

  &__text {
    font-size: 28rpx;
    color: $secondary-color;
    margin-bottom: 32rpx;
  }

  &__action {
    padding: 16rpx 48rpx;
    background-color: $primary-color;
    border-radius: 44rpx;
  }

  &__action-text {
    font-size: 28rpx;
    color: #FFFFFF;
  }
}
</style>
