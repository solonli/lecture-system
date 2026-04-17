<template>
  <view class="page-login">
    <view class="page-login__content">
      <!-- Logo -->
      <view class="page-login__logo-wrap">
        <text class="page-login__logo-icon">&#x1F4DA;</text>
        <text class="page-login__logo-text">讲座管理系统</text>
      </view>

      <!-- 表单 -->
      <view class="page-login__form">
        <view class="page-login__input-wrap">
          <text class="page-login__input-icon">&#x1F464;</text>
          <input
            class="page-login__input"
            type="text"
            placeholder="请输入用户名"
            v-model="username"
          />
        </view>
        <view class="page-login__input-wrap">
          <text class="page-login__input-icon">&#x1F512;</text>
          <input
            class="page-login__input"
            type="password"
            placeholder="请输入密码"
            v-model="password"
            @confirm="handleLogin"
          />
        </view>

        <!-- 登录按钮 -->
        <view class="page-login__btn btn-primary" @click="handleLogin">
          <text>登录</text>
        </view>

        <!-- 微信登录 -->
        <view class="page-login__wx-btn" @click="handleWxLogin">
          <text class="page-login__wx-icon">&#x1F4AC;</text>
          <text class="page-login__wx-text">微信一键登录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const username = ref('')
const password = ref('')
const loading = ref(false)

async function handleLogin() {
  if (!username.value.trim()) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!password.value.trim()) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }
  if (loading.value) return
  loading.value = true
  try {
    await userStore.login(username.value, password.value)
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch {
    // 错误已在request中处理
  } finally {
    loading.value = false
  }
}

function handleWxLogin() {
  // 预留微信登录
  uni.showToast({ title: '微信登录功能开发中', icon: 'none' })
}
</script>

<style lang="scss" scoped>
.page-login {
  min-height: 100vh;
  background-color: #FFFFFF;
  display: flex;
  flex-direction: column;
  align-items: center;

  &__content {
    width: 100%;
    padding: 0 48rpx;
  }

  &__logo-wrap {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 120rpx 0 80rpx;
  }

  &__logo-icon {
    font-size: 100rpx;
    margin-bottom: 24rpx;
  }

  &__logo-text {
    font-size: 40rpx;
    font-weight: 600;
    color: $title-color;
  }

  &__form {
    display: flex;
    flex-direction: column;
  }

  &__input-wrap {
    display: flex;
    flex-direction: row;
    align-items: center;
    border-bottom: 2rpx solid $border-color;
    padding: 24rpx 0;
    margin-bottom: 16rpx;
  }

  &__input-icon {
    font-size: 32rpx;
    margin-right: 16rpx;
  }

  &__input {
    flex: 1;
    font-size: 30rpx;
    color: $title-color;
    height: 48rpx;
  }

  &__btn {
    margin-top: 48rpx;
    text-align: center;
  }

  &__wx-btn {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: center;
    margin-top: 32rpx;
    padding: 24rpx;
    border: 2rpx solid #07C160;
    border-radius: 44rpx;
  }

  &__wx-icon {
    font-size: 36rpx;
    margin-right: 12rpx;
  }

  &__wx-text {
    font-size: 30rpx;
    color: #07C160;
    font-weight: 500;
  }
}
</style>
