<template>
  <view class="empty-state">
    <view class="empty-state__icon">
      <text>{{ icon }}</text>
    </view>
    <view class="empty-state__text">{{ text }}</view>
    <view class="empty-state__action" v-if="$slots.action">
      <slot name="action"></slot>
    </view>
  </view>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  icon?: string
  text?: string
}>(), {
  icon: '&#x1F4ED;',
  text: '暂无数据'
})
</script>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 40rpx;

  &__icon {
    font-size: 100rpx;
    margin-bottom: 24rpx;
    opacity: 0.6;
  }

  &__text {
    font-size: 28rpx;
    color: $secondary-color;
    margin-bottom: 32rpx;
  }

  &__action {
    margin-top: 16rpx;
  }
}
</style>
