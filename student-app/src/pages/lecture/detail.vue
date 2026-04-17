<template>
  <view class="page-detail">
    <scroll-view scroll-y class="page-detail__scroll">
      <!-- 轮播图 -->
      <swiper
        class="page-detail__swiper"
        indicator-dots
        indicator-color="rgba(255,255,255,0.4)"
        indicator-active-color="#FFFFFF"
        autoplay
        circular
      >
        <swiper-item v-for="(img, index) in images" :key="index">
          <image class="page-detail__swiper-img" :src="img" mode="aspectFill" />
        </swiper-item>
      </swiper>

      <!-- 基本信息 -->
      <view class="container">
        <view class="card">
          <view class="page-detail__tags">
            <text class="page-detail__category-tag">{{ lecture.categoryName }}</text>
            <StatusTag :status="lecture.status" />
          </view>
          <text class="page-detail__title">{{ lecture.title }}</text>

          <view class="page-detail__info-list">
            <view class="page-detail__info-item">
              <text class="page-detail__info-label">时间</text>
              <text class="page-detail__info-value">{{ formatDateTime(lecture.startTime) }} - {{ formatTime(lecture.endTime) }}</text>
            </view>
            <view class="page-detail__info-item">
              <text class="page-detail__info-label">地点</text>
              <text class="page-detail__info-value">{{ lecture.location }}</text>
            </view>
            <view class="page-detail__info-item">
              <text class="page-detail__info-label">报名</text>
              <text class="page-detail__info-value">{{ lecture.enrolledCount }}/{{ lecture.capacity }}人</text>
            </view>
            <view class="page-detail__info-item">
              <text class="page-detail__info-label">截止</text>
              <text class="page-detail__info-value">{{ formatDateTime(lecture.enrollmentDeadline) }}</text>
            </view>
          </view>
        </view>

        <!-- 主讲专家 -->
        <view class="card" @click="goExpert">
          <text class="page-detail__section-title">主讲专家</text>
          <view class="page-detail__expert">
            <image
              class="page-detail__expert-avatar"
              :src="lecture.expertAvatar || '/static/default-avatar.png'"
              mode="aspectFill"
            />
            <view class="page-detail__expert-info">
              <text class="page-detail__expert-name">{{ lecture.expertName }}</text>
              <text class="page-detail__expert-title">{{ lecture.expertTitle }}</text>
            </view>
            <text class="page-detail__expert-arrow">&#x203A;</text>
          </view>
        </view>

        <!-- Tab切换 -->
        <view class="page-detail__tabs">
          <view
            v-for="(tab, index) in tabs"
            :key="index"
            class="page-detail__tab"
            :class="{ active: currentTab === index }"
            @click="currentTab = index"
          >
            <text class="page-detail__tab-text">{{ tab }}</text>
          </view>
        </view>

        <!-- 详情内容 -->
        <view v-if="currentTab === 0" class="card">
          <text class="page-detail__section-title">讲座简介</text>
          <text class="page-detail__desc">{{ lecture.description }}</text>
        </view>

        <!-- 评价列表 -->
        <view v-if="currentTab === 1" class="card">
          <text class="page-detail__section-title">评价 ({{ reviews.length }})</text>
          <view v-if="reviews.length > 0">
            <view v-for="review in reviews" :key="review.id" class="page-detail__review">
              <view class="page-detail__review-header">
                <image
                  class="page-detail__review-avatar"
                  :src="review.userAvatar || '/static/default-avatar.png'"
                  mode="aspectFill"
                />
                <view class="page-detail__review-info">
                  <text class="page-detail__review-name">{{ review.isAnonymous ? '匿名用户' : review.userName }}</text>
                  <RatingStars :modelValue="review.rating" :readonly="true" />
                </view>
                <text class="page-detail__review-time">{{ formatRelativeTime(review.createTime) }}</text>
              </view>
              <text class="page-detail__review-content">{{ review.content }}</text>
            </view>
          </view>
          <EmptyState v-else text="暂无评价" />
        </view>

        <!-- 评论列表 -->
        <view v-if="currentTab === 2" class="card">
          <view class="page-detail__comment-header">
            <text class="page-detail__section-title">评论 ({{ comments.length }})</text>
            <text class="page-detail__comment-btn" @click="goComment">写评论</text>
          </view>
          <view v-if="comments.length > 0">
            <view v-for="comment in comments" :key="comment.id" class="page-detail__comment">
              <view class="page-detail__comment-top">
                <image
                  class="page-detail__comment-avatar"
                  :src="comment.userAvatar || '/static/default-avatar.png'"
                  mode="aspectFill"
                />
                <view class="page-detail__comment-info">
                  <text class="page-detail__comment-name">{{ comment.userName }}</text>
                  <text class="page-detail__comment-time">{{ formatRelativeTime(comment.createTime) }}</text>
                </view>
              </view>
              <text class="page-detail__comment-content">{{ comment.content }}</text>
              <view class="page-detail__comment-actions">
                <text class="page-detail__comment-action" @click="handleLike(comment)">
                  {{ comment.isLiked ? '&#x2764;' : '&#x2661;' }} {{ comment.likeCount }}
                </text>
                <text class="page-detail__comment-action" @click="handleReply(comment)">回复</text>
              </view>
            </view>
          </view>
          <EmptyState v-else text="暂无评论" />
        </view>

        <!-- 回放入口 -->
        <view v-if="lecture.status === 'ended' && lecture.hasReplay" class="card">
          <view class="page-detail__replay" @click="goReplay">
            <text class="page-detail__replay-icon">&#x25B6;</text>
            <text class="page-detail__replay-text">观看回放</text>
          </view>
        </view>

        <!-- 底部占位 -->
        <view style="height: 140rpx;" />
      </view>
    </scroll-view>

    <!-- 底部操作栏 -->
    <view class="page-detail__footer safe-bottom">
      <view class="page-detail__footer-actions">
        <view class="page-detail__footer-btn" @click="handleCollect">
          <text class="page-detail__footer-icon">{{ lecture.isCollected ? '&#x2764;' : '&#x2661;' }}</text>
          <text class="page-detail__footer-label">收藏</text>
        </view>
        <view class="page-detail__footer-btn" @click="handleShare">
          <text class="page-detail__footer-icon">&#x21AA;</text>
          <text class="page-detail__footer-label">分享</text>
        </view>
        <view
          class="page-detail__enroll-btn"
          :class="enrollBtnClass"
          @click="handleEnroll"
        >
          <text class="page-detail__enroll-text">{{ enrollBtnText }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { Lecture, Review, Comment } from '@/types'
import { getLectureDetail } from '@/api/lecture'
import { enrollLecture, cancelEnrollment } from '@/api/enrollment'
import { collectLecture, uncollectLecture } from '@/api/collection'
import { getReviewList } from '@/api/review'
import { getCommentList } from '@/api/comment'
import { useAuth } from '@/composables/useAuth'
import { formatDateTime, formatTime, formatRelativeTime } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'
import RatingStars from '@/components/RatingStars.vue'
import EmptyState from '@/components/EmptyState.vue'

const tabs = ['详情', '评价', '评论']
const currentTab = ref(0)
const lectureId = ref(0)

const lecture = ref<Lecture>({} as Lecture)
const reviews = ref<Review[]>([])
const comments = ref<Comment[]>([])

const images = computed(() => {
  if (lecture.value.cover) {
    return [lecture.value.cover]
  }
  return ['/static/default-cover.png']
})

const { requireAuth } = useAuth()

const enrollBtnText = computed(() => {
  const status = lecture.value.status
  if (lecture.value.isEnrolled) {
    if (lecture.value.checkinStatus === 'checked') return '已签到'
    if (lecture.value.status === 'ongoing') return '查看签到码'
    return '已报名'
  }
  if (status === 'enrolling') return '立即报名'
  if (status === 'full') return '已满员'
  if (status === 'upcoming') return '即将开始'
  if (status === 'ongoing') return '进行中'
  if (status === 'ended') return '已结束'
  return '报名'
})

const enrollBtnClass = computed(() => {
  if (lecture.value.isEnrolled) return 'enrolled'
  if (lecture.value.status === 'enrolling') return 'primary'
  return 'disabled'
})

onLoad((options: any) => {
  if (options?.id) {
    lectureId.value = Number(options.id)
    loadDetail()
    loadReviews()
    loadComments()
  }
})

async function loadDetail() {
  try {
    const res = await getLectureDetail(lectureId.value)
    lecture.value = res.data
  } catch {
    // 错误已在request中处理
  }
}

async function loadReviews() {
  try {
    const res = await getReviewList(lectureId.value, { page: 1, pageSize: 20 })
    reviews.value = res.data.list
  } catch {
    // 忽略
  }
}

async function loadComments() {
  try {
    const res = await getCommentList(lectureId.value, { page: 1, pageSize: 20 })
    comments.value = res.data.list
  } catch {
    // 忽略
  }
}

function goExpert() {
  uni.navigateTo({ url: `/pages/expert/detail?id=${lecture.value.expertId}` })
}

function goReplay() {
  uni.navigateTo({ url: `/pages/replay/index?id=${lecture.value.id}` })
}

function goComment() {
  uni.navigateTo({ url: `/pages/comment/list?id=${lecture.value.id}` })
}

async function handleEnroll() {
  if (!requireAuth()) return
  if (lecture.value.isEnrolled) {
    if (lecture.value.status === 'ongoing' || lecture.value.status === 'upcoming') {
      uni.navigateTo({ url: `/pages/enrollment/qrcode?id=${lecture.value.id}` })
    }
    return
  }
  if (lecture.value.status !== 'enrolling') return
  try {
    await enrollLecture(lecture.value.id)
    lecture.value.isEnrolled = true
    lecture.value.enrolledCount++
    uni.navigateTo({ url: `/pages/enrollment/success?id=${lecture.value.id}` })
  } catch {
    // 错误已在request中处理
  }
}

async function handleCollect() {
  if (!requireAuth()) return
  try {
    if (lecture.value.isCollected) {
      await uncollectLecture(lecture.value.id)
      lecture.value.isCollected = false
      uni.showToast({ title: '已取消收藏', icon: 'none' })
    } else {
      await collectLecture(lecture.value.id)
      lecture.value.isCollected = true
      uni.showToast({ title: '已收藏', icon: 'none' })
    }
  } catch {
    // 错误已在request中处理
  }
}

function handleShare() {
  // 预留分享功能
}

function handleLike(comment: Comment) {
  // 预留点赞功能
}

function handleReply(comment: Comment) {
  uni.navigateTo({ url: `/pages/comment/list?id=${lecture.value.id}&replyTo=${comment.id}` })
}
</script>

<style lang="scss" scoped>
.page-detail {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color;

  &__scroll {
    flex: 1;
    overflow: hidden;
  }

  &__swiper {
    width: 100%;
    height: 400rpx;
  }

  &__swiper-img {
    width: 100%;
    height: 400rpx;
  }

  &__tags {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 16rpx;
  }

  &__category-tag {
    font-size: 22rpx;
    color: $primary-color;
    background-color: rgba(24, 144, 255, 0.1);
    padding: 4rpx 16rpx;
    border-radius: 8rpx;
    margin-right: 12rpx;
  }

  &__title {
    font-size: 36rpx;
    font-weight: 600;
    color: $title-color;
    line-height: 1.4;
    margin-bottom: 24rpx;
  }

  &__info-list {
    display: flex;
    flex-direction: column;
  }

  &__info-item {
    display: flex;
    flex-direction: row;
    align-items: flex-start;
    margin-bottom: 16rpx;
  }

  &__info-label {
    font-size: 26rpx;
    color: $secondary-color;
    width: 80rpx;
    flex-shrink: 0;
  }

  &__info-value {
    font-size: 26rpx;
    color: $text-color;
    flex: 1;
  }

  &__section-title {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 20rpx;
  }

  &__expert {
    display: flex;
    flex-direction: row;
    align-items: center;
  }

  &__expert-avatar {
    width: 80rpx;
    height: 80rpx;
    border-radius: 50%;
    margin-right: 20rpx;
  }

  &__expert-info {
    flex: 1;
  }

  &__expert-name {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    display: block;
    margin-bottom: 4rpx;
  }

  &__expert-title {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__expert-arrow {
    font-size: 36rpx;
    color: $secondary-color;
  }

  &__tabs {
    display: flex;
    flex-direction: row;
    background-color: #FFFFFF;
    border-radius: 16rpx;
    margin-bottom: 24rpx;
    padding: 0 24rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
  }

  &__tab {
    padding: 24rpx 32rpx;
    position: relative;
  }

  &__tab-text {
    font-size: 28rpx;
    color: $text-color;
  }

  &__tab.active .page-detail__tab-text {
    color: $primary-color;
    font-weight: 600;
  }

  &__tab.active::after {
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

  &__desc {
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.8;
  }

  &__review {
    margin-bottom: 32rpx;
    padding-bottom: 32rpx;
    border-bottom: 1rpx solid $border-color;

    &:last-child {
      border-bottom: none;
      margin-bottom: 0;
      padding-bottom: 0;
    }
  }

  &__review-header {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 16rpx;
  }

  &__review-avatar {
    width: 64rpx;
    height: 64rpx;
    border-radius: 50%;
    margin-right: 16rpx;
  }

  &__review-info {
    flex: 1;
  }

  &__review-name {
    font-size: 26rpx;
    color: $title-color;
    display: block;
    margin-bottom: 4rpx;
  }

  &__review-time {
    font-size: 22rpx;
    color: $secondary-color;
  }

  &__review-content {
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.6;
  }

  &__comment-header {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20rpx;
  }

  &__comment-btn {
    font-size: 26rpx;
    color: $primary-color;
  }

  &__comment {
    margin-bottom: 32rpx;
    padding-bottom: 32rpx;
    border-bottom: 1rpx solid $border-color;

    &:last-child {
      border-bottom: none;
      margin-bottom: 0;
      padding-bottom: 0;
    }
  }

  &__comment-top {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 12rpx;
  }

  &__comment-avatar {
    width: 56rpx;
    height: 56rpx;
    border-radius: 50%;
    margin-right: 16rpx;
  }

  &__comment-info {
    flex: 1;
  }

  &__comment-name {
    font-size: 26rpx;
    color: $title-color;
    display: block;
    margin-bottom: 4rpx;
  }

  &__comment-time {
    font-size: 22rpx;
    color: $secondary-color;
  }

  &__comment-content {
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.6;
    margin-bottom: 12rpx;
  }

  &__comment-actions {
    display: flex;
    flex-direction: row;
    gap: 32rpx;
  }

  &__comment-action {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__replay {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: center;
    padding: 24rpx;
    background-color: rgba(24, 144, 255, 0.05);
    border-radius: 12rpx;
  }

  &__replay-icon {
    font-size: 36rpx;
    color: $primary-color;
    margin-right: 12rpx;
  }

  &__replay-text {
    font-size: 28rpx;
    color: $primary-color;
    font-weight: 500;
  }

  &__footer {
    background-color: #FFFFFF;
    border-top: 1rpx solid $border-color;
    padding: 16rpx 24rpx;
  }

  &__footer-actions {
    display: flex;
    flex-direction: row;
    align-items: center;
  }

  &__footer-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-right: 32rpx;
    padding: 8rpx 16rpx;
  }

  &__footer-icon {
    font-size: 40rpx;
    color: $text-color;
    margin-bottom: 4rpx;
  }

  &__footer-label {
    font-size: 22rpx;
    color: $secondary-color;
  }

  &__enroll-btn {
    flex: 1;
    height: 80rpx;
    border-radius: 40rpx;
    display: flex;
    align-items: center;
    justify-content: center;

    &.primary {
      background-color: $primary-color;
    }

    &.enrolled {
      background-color: $success-color;
    }

    &.disabled {
      background-color: #D9D9D9;
    }
  }

  &__enroll-text {
    font-size: 30rpx;
    color: #FFFFFF;
    font-weight: 500;
  }
}
</style>
