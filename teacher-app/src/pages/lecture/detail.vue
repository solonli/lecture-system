<template>
  <view class="container">
    <!-- 讲座基本信息 -->
    <view class="detail-header card" v-if="lecture">
      <view class="detail-header__cover" v-if="lecture.coverImage">
        <image class="cover-img" :src="lecture.coverImage" mode="aspectFill" />
      </view>
      <view class="detail-header__info">
        <view class="detail-header__title">{{ lecture.title }}</view>
        <view class="detail-header__meta">
          <view class="meta-item">
            <text class="meta-icon">&#x1F4C5;</text>
            <text>{{ formatDateTime(lecture.startTime, 'full') }}</text>
          </view>
          <view class="meta-item">
            <text class="meta-icon">&#x1F552;</text>
            <text>{{ formatDateTime(lecture.endTime, 'time') }} 结束</text>
          </view>
          <view class="meta-item">
            <text class="meta-icon">&#x1F4CD;</text>
            <text>{{ lecture.location }}</text>
          </view>
          <view class="meta-item">
            <text class="meta-icon">&#x1F465;</text>
            <text>{{ lecture.enrolledCount }}/{{ lecture.maxParticipants }} 人</text>
          </view>
        </view>
        <view class="detail-header__status">
          <view :class="['tag', getLectureStatusTag(lecture.status)]">
            {{ getLectureStatusText(lecture.status) }}
          </view>
        </view>
      </view>
    </view>

    <!-- 讲座描述 -->
    <view class="card" v-if="lecture?.description">
      <view class="card-title">讲座简介</view>
      <view class="description">{{ lecture.description }}</view>
    </view>

    <!-- Tab 切换 -->
    <view class="tab-container">
      <view class="tab-header">
        <view
          class="tab-item"
          v-for="(tab, index) in tabs"
          :key="index"
          :class="{ 'tab-item--active': activeTab === index }"
          @tap="activeTab = index"
        >
          <text>{{ tab }}</text>
        </view>
      </view>

      <!-- 报名名单 -->
      <view class="tab-content" v-if="activeTab === 0">
        <view class="quick-action" @tap="goToEnrollment">
          <text class="quick-action__text">查看完整报名名单</text>
          <text class="quick-action__arrow">></text>
        </view>
        <view class="summary-info">
          <text class="summary-text">已报名 {{ lecture?.enrolledCount || 0 }} 人</text>
        </view>
      </view>

      <!-- 签到记录 -->
      <view class="tab-content" v-if="activeTab === 1">
        <view class="quick-action" @tap="goToSignin">
          <text class="quick-action__text">查看签到记录</text>
          <text class="quick-action__arrow">></text>
        </view>
        <view class="quick-action" @tap="generateCode" v-if="lecture?.status === 'ONGOING'">
          <text class="quick-action__text">生成签到码</text>
          <text class="quick-action__arrow">></text>
        </view>
        <view class="summary-info">
          <text class="summary-text">已签到 {{ lecture?.signinCount || 0 }} 人</text>
        </view>
      </view>

      <!-- 资料管理 -->
      <view class="tab-content" v-if="activeTab === 2">
        <view class="quick-action" @tap="goToMaterial">
          <text class="quick-action__text">管理讲座资料</text>
          <text class="quick-action__arrow">></text>
        </view>
      </view>

      <!-- 满意度评价 -->
      <view class="tab-content" v-if="activeTab === 3">
        <view class="quick-action" @tap="goToReview">
          <text class="quick-action__text">查看满意度评价</text>
          <text class="quick-action__arrow">></text>
        </view>
        <view class="summary-info" v-if="lecture?.averageScore > 0">
          <text class="summary-text">平均评分 {{ lecture.averageScore.toFixed(1) }} 分</text>
        </view>
      </view>
    </view>

    <!-- 快捷操作 -->
    <view class="action-bar safe-bottom">
      <view class="action-btn action-btn--primary" @tap="goToEnrollment">
        <text>报名名单</text>
      </view>
      <view class="action-btn action-btn--success" @tap="generateCode" v-if="lecture?.status === 'ONGOING'">
        <text>签到码</text>
      </view>
      <view class="action-btn action-btn--default" @tap="goToMaterial">
        <text>上传资料</text>
      </view>
      <view class="action-btn action-btn--warning" @tap="goToNotification">
        <text>发通知</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getLectureDetail } from '@/api/lecture'
import { generateSigninCode } from '@/api/signin'
import type { Lecture } from '@/types'
import { formatDateTime, getLectureStatusText, getLectureStatusTag } from '@/utils/format'

const lecture = ref<Lecture | null>(null)
const activeTab = ref(0)
const tabs = ['报名名单', '签到记录', '资料管理', '满意度']

onLoad((options) => {
  const id = Number(options?.id)
  if (id) {
    loadDetail(id)
  }
})

async function loadDetail(id: number) {
  try {
    const res = await getLectureDetail(id)
    lecture.value = res
  } catch (error) {
    console.error('加载讲座详情失败:', error)
  }
}

function goToEnrollment() {
  if (!lecture.value) return
  uni.navigateTo({ url: `/pages/enrollment/list?lectureId=${lecture.value.id}` })
}

function goToSignin() {
  if (!lecture.value) return
  uni.navigateTo({ url: `/pages/signin/list?lectureId=${lecture.value.id}` })
}

function goToMaterial() {
  if (!lecture.value) return
  uni.navigateTo({ url: `/pages/material/manage?lectureId=${lecture.value.id}` })
}

function goToReview() {
  if (!lecture.value) return
  uni.navigateTo({ url: `/pages/review/list?lectureId=${lecture.value.id}` })
}

function goToNotification() {
  if (!lecture.value) return
  uni.navigateTo({ url: `/pages/notification/send?lectureId=${lecture.value.id}` })
}

async function generateCode() {
  if (!lecture.value) return
  try {
    const res = await generateSigninCode(lecture.value.id)
    uni.showModal({
      title: '签到码',
      content: `签到码: ${res.code}\n过期时间: ${formatDateTime(res.expireTime, 'full')}`,
      showCancel: false
    })
  } catch (error) {
    console.error('生成签到码失败:', error)
  }
}
</script>

<style lang="scss" scoped>
.detail-header {
  padding: 0;
  overflow: hidden;

  &__cover {
    width: 100%;
    height: 320rpx;
  }

  .cover-img {
    width: 100%;
    height: 320rpx;
  }

  &__info {
    padding: 24rpx;
  }

  &__title {
    font-size: 36rpx;
    font-weight: 700;
    color: $title-color;
    margin-bottom: 20rpx;
    line-height: 1.4;
  }

  &__meta {
    margin-bottom: 16rpx;
  }

  .meta-item {
    display: flex;
    align-items: center;
    margin-bottom: 12rpx;
    font-size: 26rpx;
    color: $text-color;
  }

  .meta-icon {
    margin-right: 12rpx;
    font-size: 28rpx;
  }

  &__status {
    display: flex;
    margin-top: 8rpx;
  }
}

.card-title {
  font-size: 30rpx;
  font-weight: 600;
  color: $title-color;
  margin-bottom: 16rpx;
}

.description {
  font-size: 28rpx;
  color: $text-color;
  line-height: 1.8;
}

.tab-container {
  margin-top: 24rpx;
}

.tab-header {
  display: flex;
  background-color: #FFFFFF;
  border-radius: 16rpx 16rpx 0 0;
  padding: 0 16rpx;
  border-bottom: 2rpx solid $border-color;
}

.tab-item {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24rpx 0;
  font-size: 28rpx;
  color: $secondary-color;
  position: relative;

  &--active {
    color: $primary-color;
    font-weight: 600;

    &::after {
      content: '';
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
}

.tab-content {
  background-color: #FFFFFF;
  border-radius: 0 0 16rpx 16rpx;
  padding: 24rpx;
}

.quick-action {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 2rpx solid $border-color;

  &:last-of-type {
    border-bottom: none;
  }

  &__text {
    font-size: 28rpx;
    color: $title-color;
  }

  &__arrow {
    font-size: 28rpx;
    color: $secondary-color;
  }
}

.summary-info {
  padding-top: 16rpx;
}

.summary-text {
  font-size: 26rpx;
  color: $secondary-color;
}

.action-bar {
  display: flex;
  gap: 16rpx;
  padding: 24rpx;
  background-color: #FFFFFF;
  margin-top: 24rpx;
}

.action-btn {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20rpx 0;
  border-radius: 12rpx;
  font-size: 26rpx;

  &--primary {
    background-color: rgba($primary-color, 0.1);
    color: $primary-color;
  }

  &--success {
    background-color: rgba($success-color, 0.1);
    color: $success-color;
  }

  &--default {
    background-color: rgba($text-color, 0.1);
    color: $text-color;
  }

  &--warning {
    background-color: rgba($warning-color, 0.1);
    color: $warning-color;
  }
}
</style>
