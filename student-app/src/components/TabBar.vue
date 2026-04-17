<template>
  <view class="tab-bar">
    <scroll-view scroll-x class="tab-bar__scroll">
      <view class="tab-bar__inner">
        <view
          v-for="(tab, index) in tabs"
          :key="index"
          class="tab-bar__item"
          :class="{ active: currentIndex === index }"
          @click="handleTabChange(index)"
        >
          <text class="tab-bar__text">{{ tab }}</text>
          <view v-if="currentIndex === index" class="tab-bar__line" />
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
const props = defineProps<{
  tabs: string[]
  currentIndex: number
}>()

const emit = defineEmits<{
  (e: 'change', index: number): void
}>()

function handleTabChange(index: number) {
  if (index !== props.currentIndex) {
    emit('change', index)
  }
}
</script>

<style lang="scss" scoped>
.tab-bar {
  background-color: #FFFFFF;

  &__scroll {
    white-space: nowrap;
  }

  &__inner {
    display: inline-flex;
    flex-direction: row;
    padding: 0 24rpx;
  }

  &__item {
    position: relative;
    padding: 24rpx 24rpx;
    flex-shrink: 0;
  }

  &__text {
    font-size: 28rpx;
    color: $text-color;
  }

  &__item.active .tab-bar__text {
    color: $primary-color;
    font-weight: 600;
  }

  &__line {
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 48rpx;
    height: 6rpx;
    background-color: $primary-color;
    border-radius: 3rpx;
  }
}
</style>
