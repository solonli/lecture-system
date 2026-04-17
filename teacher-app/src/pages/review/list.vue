<template>
  <view class="container">
    <!-- 讲座选择 -->
    <view class="selector card">
      <picker
        :range="lectureOptions"
        range-key="title"
        :value="selectedLectureIndex"
        @change="onLectureChange"
      >
        <view class="selector__content">
          <text class="selector__label">选择讲座：</text>
          <text class="selector__value">
            {{ selectedLectureIndex >= 0 ? lectureOptions[selectedLectureIndex].title : '请选择讲座' }}
          </text>
          <text class="selector__arrow">></text>
        </view>
      </picker>
    </view>

    <!-- 评价统计 -->
    <view class="review-stats card" v-if="currentLectureId && reviewStats">
      <view class="review-stats__header">
        <view class="review-stats__score">
          <text class="score-value">{{ reviewStats.averageScore.toFixed(1) }}</text>
          <text class="score-label">综合评分</text>
        </view>
        <view class="review-stats__count">
          <text class="count-value">{{ reviewStats.totalCount }}</text>
          <text class="count-label">评价总数</text>
        </view>
      </view>

      <!-- 星级分布 -->
      <view class="score-distribution">
        <view
          class="distribution-item"
          v-for="star in 5"
          :key="star"
        >
          <text class="distribution-label">{{ 6 - star }}星</text>
          <view class="distribution-bar">
            <view
              class="distribution-bar__fill"
              :style="{ width: getStarPercentage(6 - star) + '%' }"
            ></view>
          </view>
          <text class="distribution-value">{{ reviewStats.scoreDistribution[6 - star as keyof typeof reviewStats.scoreDistribution] || 0 }}</text>
        </view>
      </view>
    </view>

    <!-- 评价列表 -->
    <view class="section" v-if="currentLectureId">
      <view class="section__title">评价列表</view>

      <view
        class="review-item card"
        v-for="item in reviewList"
        :key="item.id"
      >
        <view class="review-item__header">
          <view class="review-item__avatar">
            <image
              class="avatar-img"
              :src="item.isAnonymous ? '/static/default-avatar.png' : (item.userAvatar || '/static/default-avatar.png')"
              mode="aspectFill"
            />
          </view>
          <view class="review-item__user">
            <view class="review-item__name">
              {{ item.isAnonymous ? '匿名用户' : item.userName }}
            </view>
            <view class="review-item__stars">
              <text
                v-for="i in 5"
                :key="i"
                :class="['star', i <= item.score ? 'star--active' : '']"
              >&#x2B50;</text>
            </view>
          </view>
          <view class="review-item__time">
            {{ formatDateTime(item.createdAt, 'short') }}
          </view>
        </view>
        <view class="review-item__content" v-if="item.content">
          {{ item.content }}
        </view>
      </view>

      <view v-if="reviewList.length === 0 && !loading">
        <EmptyState text="暂无评价" />
      </view>

      <view class="load-more" v-if="loading">
        <text class="load-more__text">加载中...</text>
      </view>
      <view class="load-more" v-else-if="finished && reviewList.length > 0">
        <text class="load-more__text">没有更多了</text>
      </view>
    </view>

    <view v-else>
      <EmptyState text="请先选择讲座" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMyLectureOptions } from '@/api/lecture'
import { getReviewList, getReviewStats } from '@/api/review'
import type { Review, ReviewStats, LectureOption } from '@/types'
import { formatDateTime, getPercentage } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const lectureOptions = ref<LectureOption[]>([])
const selectedLectureIndex = ref(-1)
const currentLectureId = ref<number>(0)
const reviewList = ref<Review[]>([])
const reviewStats = ref<ReviewStats | null>(null)
const loading = ref(false)
const finished = ref(false)
const page = ref(1)

function getStarPercentage(star: number): string {
  if (!reviewStats.value || reviewStats.value.totalCount === 0) return '0'
  const count = reviewStats.value.scoreDistribution[star as keyof typeof reviewStats.value.scoreDistribution] || 0
  return getPercentage(count, reviewStats.value.totalCount)
}

async function loadLectureOptions() {
  try {
    const res = await getMyLectureOptions()
    lectureOptions.value = res
  } catch (error) {
    console.error('加载讲座列表失败:', error)
  }
}

function onLectureChange(e: any) {
  selectedLectureIndex.value = Number(e.detail.value)
  currentLectureId.value = lectureOptions.value[selectedLectureIndex.value].id
  page.value = 1
  finished.value = false
  reviewList.value = []
  reviewStats.value = null
  loadReviewData()
}

async function loadReviewData() {
  if (!currentLectureId.value) return
  loadReviewStats()
  loadReviewList()
}

async function loadReviewStats() {
  try {
    const res = await getReviewStats(currentLectureId.value)
    reviewStats.value = res
  } catch (error) {
    console.error('加载评价统计失败:', error)
  }
}

async function loadReviewList() {
  if (loading.value || !currentLectureId.value) return
  loading.value = true
  try {
    const res = await getReviewList(currentLectureId.value, {
      page: page.value,
      pageSize: 10
    })
    reviewList.value = [...reviewList.value, ...res.list]
    if (reviewList.value.length >= res.total) {
      finished.value = true
    }
    page.value++
  } catch (error) {
    console.error('加载评价列表失败:', error)
  } finally {
    loading.value = false
  }
}

onLoad((options) => {
  loadLectureOptions()
  if (options?.lectureId) {
    currentLectureId.value = Number(options.lectureId)
  }
})
</script>

<style lang="scss" scoped>
.selector {
  &__content {
    display: flex;
    align-items: center;
    padding: 8rpx 0;
  }

  &__label {
    font-size: 28rpx;
    color: $text-color;
    margin-right: 16rpx;
  }

  &__value {
    flex: 1;
    font-size: 28rpx;
    color: $title-color;
    font-weight: 500;
  }

  &__arrow {
    font-size: 28rpx;
    color: $secondary-color;
  }
}

.review-stats {
  &__header {
    display: flex;
    justify-content: space-around;
    align-items: center;
    margin-bottom: 32rpx;
    padding-bottom: 32rpx;
    border-bottom: 2rpx solid $border-color;
  }

  &__score,
  &__count {
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .score-value {
    font-size: 56rpx;
    font-weight: 700;
    color: $warning-color;
    line-height: 1.2;
  }

  .score-label,
  .count-label {
    font-size: 24rpx;
    color: $secondary-color;
    margin-top: 8rpx;
  }

  .count-value {
    font-size: 44rpx;
    font-weight: 700;
    color: $primary-color;
    line-height: 1.2;
  }
}

.score-distribution {
  .distribution-item {
    display: flex;
    align-items: center;
    margin-bottom: 12rpx;

    &:last-child {
      margin-bottom: 0;
    }
  }

  .distribution-label {
    width: 60rpx;
    font-size: 24rpx;
    color: $text-color;
  }

  .distribution-bar {
    flex: 1;
    height: 16rpx;
    background-color: $bg-color;
    border-radius: 8rpx;
    margin: 0 16rpx;
    overflow: hidden;

    &__fill {
      height: 100%;
      background-color: $warning-color;
      border-radius: 8rpx;
      transition: width 0.3s ease;
    }
  }

  .distribution-value {
    width: 60rpx;
    text-align: right;
    font-size: 24rpx;
    color: $secondary-color;
  }
}

.section {
  margin-top: 16rpx;

  &__title {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 20rpx;
    padding: 0 8rpx;
  }
}

.review-item {
  &__header {
    display: flex;
    align-items: center;
    margin-bottom: 16rpx;
  }

  &__avatar {
    margin-right: 16rpx;
  }

  .avatar-img {
    width: 64rpx;
    height: 64rpx;
    border-radius: 50%;
    background-color: $bg-color;
  }

  &__user {
    flex: 1;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 500;
    color: $title-color;
    margin-bottom: 8rpx;
  }

  &__stars {
    display: flex;
    gap: 4rpx;
  }

  .star {
    font-size: 24rpx;
    opacity: 0.3;

    &--active {
      opacity: 1;
    }
  }

  &__time {
    font-size: 22rpx;
    color: $secondary-color;
  }

  &__content {
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.6;
    padding-top: 16rpx;
    border-top: 2rpx solid $border-color;
  }
}

.load-more {
  display: flex;
  justify-content: center;
  padding: 32rpx 0;

  &__text {
    font-size: 24rpx;
    color: $secondary-color;
  }
}
</style>
