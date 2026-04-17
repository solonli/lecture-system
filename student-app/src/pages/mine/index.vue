<template>
  <view class="page-mine">
    <!-- 用户信息 -->
    <view class="page-mine__header">
      <view class="page-mine__user" @click="goLogin">
        <image
          class="page-mine__avatar"
          :src="userInfo?.avatar || '/static/default-avatar.png'"
          mode="aspectFill"
        />
        <view class="page-mine__user-info">
          <text class="page-mine__name">{{ userInfo?.name || '未登录' }}</text>
          <text class="page-mine__student-no">{{ userInfo?.studentNo || '点击登录' }}</text>
        </view>
        <text class="page-mine__arrow">&#x203A;</text>
      </view>
    </view>

    <!-- 统计 -->
    <view class="page-mine__stats container">
      <view class="page-mine__stat-item" @click="goLectures">
        <text class="page-mine__stat-value">{{ statistics.enrolledCount }}</text>
        <text class="page-mine__stat-label">已报名</text>
      </view>
      <view class="page-mine__stat-item" @click="goLectures">
        <text class="page-mine__stat-value">{{ statistics.checkedCount }}</text>
        <text class="page-mine__stat-label">已签到</text>
      </view>
      <view class="page-mine__stat-item" @click="goLectures">
        <text class="page-mine__stat-value">{{ statistics.reviewedCount }}</text>
        <text class="page-mine__stat-label">已评价</text>
      </view>
      <view class="page-mine__stat-item" @click="goCollections">
        <text class="page-mine__stat-value">{{ statistics.collectedCount }}</text>
        <text class="page-mine__stat-label">收藏</text>
      </view>
    </view>

    <!-- 功能列表 -->
    <view class="container">
      <view class="card page-mine__menu">
        <view class="page-mine__menu-item" @click="goLectures">
          <text class="page-mine__menu-icon">&#x1F4DA;</text>
          <text class="page-mine__menu-text">我的讲座</text>
          <text class="page-mine__menu-arrow">&#x203A;</text>
        </view>
        <view class="divider" />
        <view class="page-mine__menu-item" @click="goCollections">
          <text class="page-mine__menu-icon">&#x2764;</text>
          <text class="page-mine__menu-text">我的收藏</text>
          <text class="page-mine__menu-arrow">&#x203A;</text>
        </view>
        <view class="divider" />
        <view class="page-mine__menu-item" @click="goCertificates">
          <text class="page-mine__menu-icon">&#x1F4DC;</text>
          <text class="page-mine__menu-text">我的证书</text>
          <text class="page-mine__menu-arrow">&#x203A;</text>
        </view>
        <view class="divider" />
        <view class="page-mine__menu-item" @click="goNotifications">
          <text class="page-mine__menu-icon">&#x1F514;</text>
          <text class="page-mine__menu-text">消息中心</text>
          <text class="page-mine__menu-arrow">&#x203A;</text>
        </view>
        <view class="divider" />
        <view class="page-mine__menu-item" @click="goSettings">
          <text class="page-mine__menu-icon">&#x2699;</text>
          <text class="page-mine__menu-text">设置</text>
          <text class="page-mine__menu-arrow">&#x203A;</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { useAuth } from '@/composables/useAuth'

const userStore = useUserStore()
const { isLoggedIn, userInfo } = useAuth()

const statistics = computed(() => userStore.statistics)

onShow(() => {
  if (isLoggedIn.value) {
    userStore.fetchStatistics()
  }
})

function goLogin() {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
  }
}

function goLectures() {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url: '/pages/mine/lectures' })
}

function goCollections() {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url: '/pages/mine/collections' })
}

function goCertificates() {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url: '/pages/mine/certificates' })
}

function goNotifications() {
  uni.navigateTo({ url: '/pages/mine/notifications' })
}

function goSettings() {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url: '/pages/mine/settings' })
}
</script>

<style lang="scss" scoped>
.page-mine {
  min-height: 100vh;
  background-color: $bg-color;

  &__header {
    background: linear-gradient(180deg, #1890FF 0%, #FFFFFF 100%);
    padding: 48rpx 24rpx 64rpx;
  }

  &__user {
    display: flex;
    flex-direction: row;
    align-items: center;
  }

  &__avatar {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    border: 4rpx solid rgba(255, 255, 255, 0.5);
    margin-right: 24rpx;
  }

  &__user-info {
    flex: 1;
  }

  &__name {
    font-size: 36rpx;
    font-weight: 600;
    color: #FFFFFF;
    display: block;
    margin-bottom: 8rpx;
  }

  &__student-no {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.8);
  }

  &__arrow {
    font-size: 36rpx;
    color: rgba(255, 255, 255, 0.8);
  }

  &__stats {
    display: flex;
    flex-direction: row;
    justify-content: space-around;
    background-color: #FFFFFF;
    border-radius: 16rpx;
    padding: 32rpx 0;
    margin-top: -32rpx;
    margin-bottom: 24rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
  }

  &__stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  &__stat-value {
    font-size: 44rpx;
    font-weight: 600;
    color: $primary-color;
    margin-bottom: 8rpx;
  }

  &__stat-label {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__menu {
    padding: 0;
  }

  &__menu-item {
    display: flex;
    flex-direction: row;
    align-items: center;
    padding: 28rpx 24rpx;
  }

  &__menu-icon {
    font-size: 36rpx;
    margin-right: 20rpx;
  }

  &__menu-text {
    flex: 1;
    font-size: 30rpx;
    color: $title-color;
  }

  &__menu-arrow {
    font-size: 32rpx;
    color: $secondary-color;
  }
}
</style>
