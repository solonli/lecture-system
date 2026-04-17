<template>
  <view class="login-page">
    <view class="login-container">
      <!-- Logo 区域 -->
      <view class="login-header">
        <view class="login-logo">&#x1F393;</view>
        <view class="login-title">讲座系统</view>
        <view class="login-subtitle">讲师端</view>
      </view>

      <!-- 登录表单 -->
      <view class="login-form">
        <view class="form-item">
          <view class="form-item__icon">&#x1F464;</view>
          <input
            class="form-item__input"
            type="text"
            placeholder="请输入用户名"
            v-model="form.username"
            :maxlength="30"
          />
        </view>

        <view class="form-item">
          <view class="form-item__icon">&#x1F512;</view>
          <input
            class="form-item__input"
            type="password"
            placeholder="请输入密码"
            v-model="form.password"
            :maxlength="30"
            @confirm="handleLogin"
          />
        </view>

        <view class="login-btn" :class="{ 'login-btn--disabled': submitting }" @tap="handleLogin">
          <text v-if="!submitting">登 录</text>
          <text v-else>登录中...</text>
        </view>
      </view>

      <!-- 底部信息 -->
      <view class="login-footer">
        <text class="login-footer__text">讲座管理系统 v1.0.0</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const submitting = ref(false)

const form = reactive({
  username: '',
  password: ''
})

function validate(): boolean {
  if (!form.username.trim()) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return false
  }
  if (!form.password.trim()) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return false
  }
  return true
}

async function handleLogin() {
  if (!validate()) return
  if (submitting.value) return

  submitting.value = true
  try {
    await userStore.login(form.username.trim(), form.password.trim())
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/index/index' })
    }, 500)
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1890FF 0%, #096DD9 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-container {
  width: 100%;
  padding: 0 60rpx;
}

.login-header {
  text-align: center;
  margin-bottom: 80rpx;
}

.login-logo {
  font-size: 100rpx;
  margin-bottom: 24rpx;
}

.login-title {
  font-size: 48rpx;
  font-weight: 700;
  color: #FFFFFF;
  margin-bottom: 12rpx;
}

.login-subtitle {
  font-size: 30rpx;
  color: rgba(255, 255, 255, 0.8);
}

.login-form {
  background-color: #FFFFFF;
  border-radius: 24rpx;
  padding: 48rpx 40rpx;
  box-shadow: 0 8rpx 40rpx rgba(0, 0, 0, 0.1);
}

.form-item {
  display: flex;
  align-items: center;
  border-bottom: 2rpx solid $border-color;
  padding: 16rpx 0;
  margin-bottom: 24rpx;

  &:last-of-type {
    margin-bottom: 48rpx;
  }

  &__icon {
    font-size: 32rpx;
    margin-right: 20rpx;
  }

  &__input {
    flex: 1;
    height: 72rpx;
    font-size: 30rpx;
    color: $title-color;
  }
}

.login-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #1890FF 0%, #096DD9 100%);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: 600;
  color: #FFFFFF;

  &--disabled {
    opacity: 0.6;
  }

  &::after {
    border: none;
  }
}

.login-footer {
  text-align: center;
  margin-top: 60rpx;

  &__text {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.6);
  }
}
</style>
