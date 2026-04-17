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

    <!-- 签到统计 -->
    <view class="signin-stats card" v-if="currentLectureId && signinStats">
      <view class="signin-stats__title">签到统计</view>
      <view class="signin-stats__row">
        <view class="stat-item stat-item--total">
          <view class="stat-item__value">{{ signinStats.totalEnrolled }}</view>
          <view class="stat-item__label">应签到</view>
        </view>
        <view class="stat-item stat-item--signed">
          <view class="stat-item__value">{{ signinStats.signedIn }}</view>
          <view class="stat-item__label">已签到</view>
        </view>
        <view class="stat-item stat-item--unsigned">
          <view class="stat-item__value">{{ signinStats.notSignedIn }}</view>
          <view class="stat-item__label">未签到</view>
        </view>
      </view>

      <!-- 签到率进度条 -->
      <view class="signin-rate">
        <view class="signin-rate__header">
          <text class="signin-rate__label">签到率</text>
          <text class="signin-rate__value">{{ signinStats.signinRate.toFixed(1) }}%</text>
        </view>
        <view class="signin-rate__bar">
          <view
            class="signin-rate__progress"
            :style="{ width: signinStats.signinRate + '%' }"
          ></view>
        </view>
      </view>
    </view>

    <!-- 签到列表 -->
    <view class="section" v-if="currentLectureId">
      <view class="section__title">签到记录</view>

      <view
        class="signin-item card"
        v-for="item in signinList"
        :key="item.id"
      >
        <view class="signin-item__header">
          <view class="signin-item__avatar">
            <image
              class="avatar-img"
              :src="item.userAvatar || '/static/default-avatar.png'"
              mode="aspectFill"
            />
          </view>
          <view class="signin-item__info">
            <view class="signin-item__name">{{ item.userName }}</view>
            <view class="signin-item__time">
              签到时间：{{ formatDateTime(item.signinTime, 'full') }}
            </view>
          </view>
          <view class="tag tag-primary">
            {{ getSigninMethodText(item.method) }}
          </view>
        </view>
      </view>

      <view v-if="signinList.length === 0 && !loading">
        <EmptyState text="暂无签到记录" />
      </view>

      <view class="load-more" v-if="loading">
        <text class="load-more__text">加载中...</text>
      </view>
      <view class="load-more" v-else-if="finished && signinList.length > 0">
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
import { getSigninList, getSigninStats } from '@/api/signin'
import type { SigninRecord, SigninStats, LectureOption } from '@/types'
import { formatDateTime, getSigninMethodText } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const lectureOptions = ref<LectureOption[]>([])
const selectedLectureIndex = ref(-1)
const currentLectureId = ref<number>(0)
const signinList = ref<SigninRecord[]>([])
const signinStats = ref<SigninStats | null>(null)
const loading = ref(false)
const finished = ref(false)
const page = ref(1)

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
  signinList.value = []
  signinStats.value = null
  loadSigninData()
}

async function loadSigninData() {
  if (!currentLectureId.value) return
  loadSigninStats()
  loadSigninList()
}

async function loadSigninStats() {
  try {
    const res = await getSigninStats(currentLectureId.value)
    signinStats.value = res
  } catch (error) {
    console.error('加载签到统计失败:', error)
  }
}

async function loadSigninList() {
  if (loading.value || !currentLectureId.value) return
  loading.value = true
  try {
    const res = await getSigninList(currentLectureId.value, {
      page: page.value,
      pageSize: 10
    })
    signinList.value = [...signinList.value, ...res.list]
    if (signinList.value.length >= res.total) {
      finished.value = true
    }
    page.value++
  } catch (error) {
    console.error('加载签到列表失败:', error)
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

.signin-stats {
  &__title {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 24rpx;
  }

  &__row {
    display: flex;
    justify-content: space-around;
    margin-bottom: 32rpx;
  }
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;

  &__value {
    font-size: 44rpx;
    font-weight: 700;
    line-height: 1.2;
    margin-bottom: 8rpx;
  }

  &__label {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &--total {
    .stat-item__value {
      color: $primary-color;
    }
  }

  &--signed {
    .stat-item__value {
      color: $success-color;
    }
  }

  &--unsigned {
    .stat-item__value {
      color: $danger-color;
    }
  }
}

.signin-rate {
  &__header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12rpx;
  }

  &__label {
    font-size: 26rpx;
    color: $text-color;
  }

  &__value {
    font-size: 26rpx;
    font-weight: 600;
    color: $primary-color;
  }

  &__bar {
    height: 16rpx;
    background-color: $bg-color;
    border-radius: 8rpx;
    overflow: hidden;
  }

  &__progress {
    height: 100%;
    background-color: $primary-color;
    border-radius: 8rpx;
    transition: width 0.3s ease;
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

.signin-item {
  &__header {
    display: flex;
    align-items: center;
  }

  &__avatar {
    margin-right: 20rpx;
  }

  .avatar-img {
    width: 72rpx;
    height: 72rpx;
    border-radius: 50%;
    background-color: $bg-color;
  }

  &__info {
    flex: 1;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 500;
    color: $title-color;
    margin-bottom: 8rpx;
  }

  &__time {
    font-size: 24rpx;
    color: $secondary-color;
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
