<template>
  <view class="container">
    <!-- 讲师信息卡片 -->
    <view class="profile-card card">
      <view class="profile-card__header">
        <view class="profile-card__avatar">
          <image
            class="avatar-img"
            :src="userStore.userInfo?.avatar || '/static/default-avatar.png'"
            mode="aspectFill"
          />
        </view>
        <view class="profile-card__info">
          <view class="profile-card__name">{{ userStore.userInfo?.realName || '讲师' }}</view>
          <view class="profile-card__title">{{ userStore.userInfo?.title || '' }}</view>
          <view class="profile-card__field" v-if="userStore.userInfo?.researchField">
            研究领域：{{ userStore.userInfo.researchField }}
          </view>
        </view>
      </view>
    </view>

    <!-- 功能列表 -->
    <view class="menu-list card">
      <view class="menu-item" @tap="handleChangePassword">
        <view class="menu-item__left">
          <text class="menu-item__icon">&#x1F512;</text>
          <text class="menu-item__text">修改密码</text>
        </view>
        <text class="menu-item__arrow">></text>
      </view>

      <view class="menu-divider"></view>

      <view class="menu-item" @tap="handleAbout">
        <view class="menu-item__left">
          <text class="menu-item__icon">&#x2139;</text>
          <text class="menu-item__text">关于</text>
        </view>
        <text class="menu-item__arrow">></text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section">
      <view class="btn-danger logout-btn" @tap="handleLogout">
        <text>退出登录</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

function handleChangePassword() {
  uni.navigateTo({ url: '/pages/mine/change-password' })
}

function handleAbout() {
  uni.showModal({
    title: '关于',
    content: '讲座系统讲师端 v1.0.0',
    showCancel: false
  })
}

function handleLogout() {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.profile-card {
  &__header {
    display: flex;
    align-items: center;
  }

  &__avatar {
    margin-right: 24rpx;
  }

  .avatar-img {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    background-color: $bg-color;
  }

  &__info {
    flex: 1;
  }

  &__name {
    font-size: 36rpx;
    font-weight: 700;
    color: $title-color;
    margin-bottom: 8rpx;
  }

  &__title {
    font-size: 28rpx;
    color: $primary-color;
    margin-bottom: 8rpx;
  }

  &__field {
    font-size: 24rpx;
    color: $secondary-color;
  }
}

.menu-list {
  padding: 0;
}

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 24rpx;

  &__left {
    display: flex;
    align-items: center;
  }

  &__icon {
    font-size: 32rpx;
    margin-right: 16rpx;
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

.menu-divider {
  height: 2rpx;
  background-color: $border-color;
  margin: 0 24rpx;
}

.logout-section {
  margin-top: 60rpx;
  padding: 0 24rpx;
}

.logout-btn {
  display: flex;
  justify-content: center;
}
</style>
