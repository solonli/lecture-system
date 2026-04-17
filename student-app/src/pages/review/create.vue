<template>
  <view class="page-review-create">
    <view class="page-review-create__content container">
      <!-- 讲座信息 -->
      <view class="card">
        <text class="page-review-create__lecture-title">{{ lecture.title }}</text>
      </view>

      <!-- 星级评分 -->
      <view class="card">
        <text class="page-review-create__label">评分</text>
        <view class="page-review-create__stars">
          <view
            v-for="index in 5"
            :key="index"
            class="page-review-create__star"
            @click="rating = index"
          >
            <text
              class="page-review-create__star-icon"
              :class="{ active: index <= rating }"
            >&#x2605;</text>
          </view>
          <text class="page-review-create__rating-text">{{ ratingText }}</text>
        </view>
      </view>

      <!-- 评价内容 -->
      <view class="card">
        <text class="page-review-create__label">评价内容</text>
        <textarea
          class="page-review-create__textarea"
          placeholder="请输入您的评价..."
          :maxlength="500"
          v-model="content"
        />
        <text class="page-review-create__count">{{ content.length }}/500</text>
      </view>

      <!-- 匿名切换 -->
      <view class="card page-review-create__anonymous">
        <text class="page-review-create__anonymous-label">匿名评价</text>
        <switch :checked="isAnonymous" @change="isAnonymous = !isAnonymous" color="#1890FF" />
      </view>

      <!-- 提交按钮 -->
      <view class="page-review-create__submit" @click="handleSubmit">
        <text class="page-review-create__submit-text">提交评价</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { Lecture } from '@/types'
import { getLectureDetail } from '@/api/lecture'
import { createReview } from '@/api/review'

const lecture = ref<Lecture>({} as Lecture)
const lectureId = ref(0)
const rating = ref(5)
const content = ref('')
const isAnonymous = ref(false)

const ratingTexts = ['', '很差', '较差', '一般', '较好', '很好']
const ratingText = computed(() => ratingTexts[rating.value])

onLoad((options: any) => {
  if (options?.id) {
    lectureId.value = Number(options.id)
    loadDetail()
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

async function handleSubmit() {
  if (rating.value === 0) {
    uni.showToast({ title: '请选择评分', icon: 'none' })
    return
  }
  if (!content.value.trim()) {
    uni.showToast({ title: '请输入评价内容', icon: 'none' })
    return
  }
  try {
    await createReview({
      lectureId: lectureId.value,
      rating: rating.value,
      content: content.value,
      isAnonymous: isAnonymous.value
    })
    uni.showToast({ title: '评价成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch {
    // 错误已在request中处理
  }
}
</script>

<style lang="scss" scoped>
.page-review-create {
  min-height: 100vh;
  background-color: $bg-color;

  &__content {
    padding-top: 24rpx;
  }

  &__lecture-title {
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
  }

  &__label {
    font-size: 28rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 20rpx;
    display: block;
  }

  &__stars {
    display: flex;
    flex-direction: row;
    align-items: center;
  }

  &__star {
    margin-right: 12rpx;
  }

  &__star-icon {
    font-size: 56rpx;
    color: $border-color;

    &.active {
      color: $warning-color;
    }
  }

  &__rating-text {
    font-size: 28rpx;
    color: $secondary-color;
    margin-left: 16rpx;
  }

  &__textarea {
    width: 100%;
    height: 240rpx;
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.6;
    background-color: #F5F5F5;
    border-radius: 12rpx;
    padding: 20rpx;
    box-sizing: border-box;
  }

  &__count {
    font-size: 24rpx;
    color: $secondary-color;
    text-align: right;
    display: block;
    margin-top: 8rpx;
  }

  &__anonymous {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }

  &__anonymous-label {
    font-size: 28rpx;
    color: $title-color;
  }

  &__submit {
    margin-top: 48rpx;
    margin-bottom: 48rpx;
  }

  &__submit-text {
    font-size: 32rpx;
    color: #FFFFFF;
    font-weight: 500;
  }
}
</style>
