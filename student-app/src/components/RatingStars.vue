<template>
  <view class="rating-stars">
    <view
      v-for="index in 5"
      :key="index"
      class="rating-stars__star"
      @click="handleClick(index)"
    >
      <text
        class="rating-stars__icon"
        :class="{ active: index <= modelValue }"
      >&#x2605;</text>
    </view>
    <text v-if="showText" class="rating-stars__text">{{ ratingText }}</text>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  modelValue: number
  size?: number
  showText?: boolean
  readonly?: boolean
}>(), {
  size: 32,
  showText: false,
  readonly: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: number): void
}>()

const ratingTexts = ['', '很差', '较差', '一般', '较好', '很好']

const ratingText = computed(() => ratingTexts[props.modelValue] || '')

function handleClick(index: number) {
  if (props.readonly) return
  emit('update:modelValue', index)
}
</script>

<style lang="scss" scoped>
.rating-stars {
  display: flex;
  flex-direction: row;
  align-items: center;

  &__star {
    margin-right: 4rpx;
  }

  &__icon {
    font-size: 32rpx;
    color: $border-color;

    &.active {
      color: $warning-color;
    }
  }

  &__text {
    font-size: 24rpx;
    color: $secondary-color;
    margin-left: 12rpx;
  }
}
</style>
