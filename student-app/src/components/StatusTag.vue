<template>
  <view class="status-tag" :class="`status-tag--${status}`">
    <text class="status-tag__text">{{ statusText }}</text>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { LectureStatus } from '@/types'

const props = defineProps<{
  status: LectureStatus
}>()

const statusMap: Record<string, string> = {
  enrolling: '报名中',
  full: '已满',
  upcoming: '即将开始',
  ongoing: '进行中',
  ended: '已结束'
}

const statusText = computed(() => statusMap[props.status] || props.status)
</script>

<style lang="scss" scoped>
.status-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
  flex-shrink: 0;

  &__text {
    font-size: 22rpx;
    font-weight: 500;
  }

  &--enrolling {
    background-color: rgba(82, 196, 26, 0.1);
    .status-tag__text { color: $success-color; }
  }

  &--full {
    background-color: rgba(255, 77, 79, 0.1);
    .status-tag__text { color: $danger-color; }
  }

  &--upcoming {
    background-color: rgba(24, 144, 255, 0.1);
    .status-tag__text { color: $primary-color; }
  }

  &--ongoing {
    background-color: rgba(24, 144, 255, 0.1);
    .status-tag__text { color: $primary-color; }
  }

  &--ended {
    background-color: rgba(140, 140, 140, 0.1);
    .status-tag__text { color: $secondary-color; }
  }
}
</style>
