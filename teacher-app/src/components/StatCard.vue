<template>
  <view class="stat-card" :class="[`stat-card--${type}`]">
    <view class="stat-card__icon">
      <text>{{ icon }}</text>
    </view>
    <view class="stat-card__content">
      <view class="stat-card__value">{{ value }}</view>
      <view class="stat-card__label">{{ label }}</view>
    </view>
  </view>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  icon: string
  label: string
  value: string | number
  type?: 'primary' | 'success' | 'warning' | 'danger'
}>(), {
  type: 'primary'
})
</script>

<style lang="scss" scoped>
.stat-card {
  display: flex;
  align-items: center;
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);

  &__icon {
    width: 80rpx;
    height: 80rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
    font-size: 36rpx;
  }

  &__content {
    flex: 1;
  }

  &__value {
    font-size: 40rpx;
    font-weight: 700;
    line-height: 1.2;
    margin-bottom: 4rpx;
  }

  &__label {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &--primary {
    .stat-card__icon {
      background-color: rgba($primary-color, 0.1);
    }
    .stat-card__value {
      color: $primary-color;
    }
  }

  &--success {
    .stat-card__icon {
      background-color: rgba($success-color, 0.1);
    }
    .stat-card__value {
      color: $success-color;
    }
  }

  &--warning {
    .stat-card__icon {
      background-color: rgba($warning-color, 0.1);
    }
    .stat-card__value {
      color: $warning-color;
    }
  }

  &--danger {
    .stat-card__icon {
      background-color: rgba($danger-color, 0.1);
    }
    .stat-card__value {
      color: $danger-color;
    }
  }
}
</style>
