<template>
  <view class="page-expert-detail">
    <!-- 专家信息 -->
    <view class="page-expert-detail__header">
      <image
        class="page-expert-detail__avatar"
        :src="expert.avatar || '/static/default-avatar.png'"
        mode="aspectFill"
      />
      <text class="page-expert-detail__name">{{ expert.name }}</text>
      <text class="page-expert-detail__title">{{ expert.title }}</text>
      <text class="page-expert-detail__org">{{ expert.organization }}</text>
    </view>

    <!-- 统计信息 -->
    <view class="page-expert-detail__stats container">
      <view class="page-expert-detail__stat-item">
        <text class="page-expert-detail__stat-value">{{ expert.lectureCount }}</text>
        <text class="page-expert-detail__stat-label">讲座数</text>
      </view>
      <view class="page-expert-detail__stat-item">
        <text class="page-expert-detail__stat-value">{{ expert.rating }}</text>
        <text class="page-expert-detail__stat-label">评分</text>
      </view>
    </view>

    <!-- 简介 -->
    <view class="container">
      <view class="card">
        <text class="page-expert-detail__section-title">专家简介</text>
        <text class="page-expert-detail__bio">{{ expert.bio }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { Expert } from '@/types'
import { getExpertDetail } from '@/api/expert'

const expert = ref<Expert>({} as Expert)
const expertId = ref(0)

onLoad((options: any) => {
  if (options?.id) {
    expertId.value = Number(options.id)
    loadDetail()
  }
})

async function loadDetail() {
  try {
    const res = await getExpertDetail(expertId.value)
    expert.value = res.data
  } catch {
    // 错误已在request中处理
  }
}
</script>

<style lang="scss" scoped>
.page-expert-detail {
  min-height: 100vh;
  background-color: $bg-color;

  &__header {
    background: linear-gradient(180deg, #1890FF 0%, #FFFFFF 100%);
    padding: 48rpx 24rpx 64rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  &__avatar {
    width: 160rpx;
    height: 160rpx;
    border-radius: 50%;
    border: 6rpx solid #FFFFFF;
    margin-bottom: 24rpx;
  }

  &__name {
    font-size: 36rpx;
    font-weight: 600;
    color: #FFFFFF;
    margin-bottom: 12rpx;
  }

  &__title {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.9);
    margin-bottom: 8rpx;
  }

  &__org {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.8);
  }

  &__stats {
    display: flex;
    flex-direction: row;
    justify-content: center;
    gap: 120rpx;
    margin-top: -32rpx;
    margin-bottom: 24rpx;
  }

  &__stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  &__stat-value {
    font-size: 48rpx;
    font-weight: 600;
    color: $primary-color;
    margin-bottom: 8rpx;
  }

  &__stat-label {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__section-title {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 20rpx;
    display: block;
  }

  &__bio {
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.8;
  }
}
</style>
