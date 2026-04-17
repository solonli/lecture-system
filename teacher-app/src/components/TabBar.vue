<template>
  <!-- uni-app tabBar 由 pages.json 配置自动生成，此组件用于非 tabBar 页面的自定义底部导航 -->
  <view class="tab-bar safe-bottom" v-if="show">
    <view
      class="tab-bar__item"
      v-for="item in tabs"
      :key="item.path"
      :class="{ 'tab-bar__item--active': currentPath === item.path }"
      @tap="switchTab(item.path)"
    >
      <text class="tab-bar__icon">{{ item.icon }}</text>
      <text class="tab-bar__text">{{ item.text }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

withDefaults(defineProps<{
  show?: boolean
}>(), {
  show: true
})

const tabs = [
  { path: '/pages/index/index', text: '讲座', icon: '&#x1F3DA;' },
  { path: '/pages/mine/index', text: '我的', icon: '&#x1F464;' }
]

const currentPath = ref('')

function switchTab(path: string) {
  uni.switchTab({ url: path })
}
</script>

<style lang="scss" scoped>
.tab-bar {
  display: flex;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background-color: #FFFFFF;
  border-top: 2rpx solid $border-color;
  z-index: 999;

  &__item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 8rpx 0;

    &--active {
      .tab-bar__icon {
        color: $primary-color;
      }
      .tab-bar__text {
        color: $primary-color;
      }
    }
  }

  &__icon {
    font-size: 36rpx;
    color: $secondary-color;
    margin-bottom: 4rpx;
  }

  &__text {
    font-size: 20rpx;
    color: $secondary-color;
  }
}
</style>
