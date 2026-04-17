<template>
  <view class="search-bar" @click="handleClick">
    <view class="search-bar__inner">
      <text class="search-bar__icon">&#x1F50D;</text>
      <text class="search-bar__placeholder">{{ placeholder }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  placeholder?: string
}>(), {
  placeholder: '搜索讲座、专家...'
})

const emit = defineEmits<{
  (e: 'click'): void
}>()

function handleClick() {
  emit('click')
}
</script>

<style lang="scss" scoped>
.search-bar {
  padding: 16rpx 24rpx;

  &__inner {
    display: flex;
    flex-direction: row;
    align-items: center;
    background-color: #F5F5F5;
    border-radius: 36rpx;
    padding: 16rpx 24rpx;
    height: 72rpx;
  }

  &__icon {
    font-size: 28rpx;
    margin-right: 12rpx;
  }

  &__placeholder {
    font-size: 28rpx;
    color: $secondary-color;
  }
}
</style>
