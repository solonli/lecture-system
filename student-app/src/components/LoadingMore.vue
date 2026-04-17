<template>
  <view class="loading-more">
    <view v-if="loading" class="loading-more__loading">
      <view class="loading-more__spinner" />
      <text class="loading-more__text">加载中...</text>
    </view>
    <text v-else-if="finished" class="loading-more__text">没有更多了</text>
  </view>
</template>

<script setup lang="ts">
defineProps<{
  loading: boolean
  finished: boolean
}>()
</script>

<style lang="scss" scoped>
.loading-more {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  padding: 32rpx 0;

  &__loading {
    display: flex;
    flex-direction: row;
    align-items: center;
  }

  &__spinner {
    width: 32rpx;
    height: 32rpx;
    border: 4rpx solid $border-color;
    border-top-color: $primary-color;
    border-radius: 50%;
    margin-right: 16rpx;
    animation: spin 0.8s linear infinite;
  }

  &__text {
    font-size: 24rpx;
    color: $secondary-color;
  }
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
