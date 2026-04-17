<template>
  <div class="stat-card" :class="[`stat-card--${type}`]">
    <div class="stat-card__icon">
      <el-icon :size="40">
        <component :is="icon" />
      </el-icon>
    </div>
    <div class="stat-card__content">
      <div class="stat-card__title">{{ title }}</div>
      <div class="stat-card__value">
        <span class="stat-card__number">{{ displayValue }}</span>
        <span v-if="suffix" class="stat-card__suffix">{{ suffix }}</span>
      </div>
      <div v-if="trend !== undefined" class="stat-card__trend" :class="trendClass">
        <el-icon v-if="trend > 0"><Top /></el-icon>
        <el-icon v-else-if="trend < 0"><Bottom /></el-icon>
        <span>{{ Math.abs(trend) }}%</span>
        <span class="stat-card__trend-label">较上周</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Top, Bottom } from '@element-plus/icons-vue'

const props = withDefaults(defineProps<{
  title: string
  value: number | string
  icon?: any
  type?: 'primary' | 'success' | 'warning' | 'danger'
  suffix?: string
  trend?: number
}>(), {
  icon: null,
  type: 'primary',
  suffix: '',
})

const displayValue = computed(() => {
  if (typeof props.value === 'number') {
    return props.value.toLocaleString()
  }
  return props.value
})

const trendClass = computed(() => {
  if (props.trend === undefined) return ''
  return props.trend > 0 ? 'trend-up' : 'trend-down'
})
</script>

<style scoped lang="scss">
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: $white;
  border-radius: $border-radius-lg;
  box-shadow: $card-shadow;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: $hover-shadow;
  }

  &--primary .stat-card__icon {
    background: rgba(24, 144, 255, 0.1);
    color: $primary-color;
  }

  &--success .stat-card__icon {
    background: rgba(82, 196, 26, 0.1);
    color: $success-color;
  }

  &--warning .stat-card__icon {
    background: rgba(250, 173, 20, 0.1);
    color: $warning-color;
  }

  &--danger .stat-card__icon {
    background: rgba(255, 77, 79, 0.1);
    color: $danger-color;
  }

  &__icon {
    width: 64px;
    height: 64px;
    border-radius: $border-radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__content {
    flex: 1;
    min-width: 0;
  }

  &__title {
    font-size: $font-size-base;
    color: $secondary-text-color;
    margin-bottom: 4px;
  }

  &__value {
    display: flex;
    align-items: baseline;
    gap: 4px;
  }

  &__number {
    font-size: 28px;
    font-weight: 600;
    color: $title-color;
    line-height: 1.2;
  }

  &__suffix {
    font-size: $font-size-sm;
    color: $secondary-text-color;
  }

  &__trend {
    display: flex;
    align-items: center;
    gap: 2px;
    margin-top: 4px;
    font-size: $font-size-xs;

    &.trend-up {
      color: $success-color;
    }

    &.trend-down {
      color: $danger-color;
    }

    &-label {
      color: $secondary-text-color;
      margin-left: 4px;
    }
  }
}
</style>
