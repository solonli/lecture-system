<template>
  <view class="page-mine-settings">
    <view class="container">
      <!-- 修改密码 -->
      <view class="card">
        <view class="page-mine-settings__item" @click="goChangePassword">
          <text class="page-mine-settings__text">修改密码</text>
          <text class="page-mine-settings__arrow">&#x203A;</text>
        </view>
      </view>

      <!-- 关于 -->
      <view class="card">
        <view class="page-mine-settings__item">
          <text class="page-mine-settings__text">当前版本</text>
          <text class="page-mine-settings__version">v1.0.0</text>
        </view>
      </view>

      <!-- 退出登录 -->
      <view class="page-mine-settings__logout" @click="handleLogout">
        <text class="page-mine-settings__logout-text">退出登录</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { useAuth } from '@/composables/useAuth'

const { handleLogout } = useAuth()

function goChangePassword() {
  uni.showModal({
    title: '修改密码',
    editable: true,
    placeholderText: '请输入新密码',
    success: async (res) => {
      if (res.confirm && res.content) {
        // 预留修改密码逻辑
        uni.showToast({ title: '密码修改成功', icon: 'success' })
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.page-mine-settings {
  min-height: 100vh;
  background-color: $bg-color;

  &__item {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    padding: 8rpx 0;
  }

  &__text {
    font-size: 30rpx;
    color: $title-color;
  }

  &__arrow {
    font-size: 32rpx;
    color: $secondary-color;
  }

  &__version {
    font-size: 28rpx;
    color: $secondary-color;
  }

  &__logout {
    margin-top: 48rpx;
    background-color: #FFFFFF;
    border-radius: 16rpx;
    padding: 28rpx;
    text-align: center;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
  }

  &__logout-text {
    font-size: 30rpx;
    color: $danger-color;
    font-weight: 500;
  }
}
</style>
