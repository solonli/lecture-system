<template>
  <view class="container">
    <!-- 讲座选择 -->
    <view class="selector card">
      <picker
        :range="lectureOptions"
        range-key="title"
        :value="selectedLectureIndex"
        @change="onLectureChange"
      >
        <view class="selector__content">
          <text class="selector__label">选择讲座：</text>
          <text class="selector__value">
            {{ selectedLectureIndex >= 0 ? lectureOptions[selectedLectureIndex].title : '请选择讲座' }}
          </text>
          <text class="selector__arrow">></text>
        </view>
      </picker>
    </view>

    <!-- 通知表单 -->
    <view class="form card" v-if="currentLectureId">
      <view class="form-item">
        <view class="form-item__label">
          <text class="required">*</text>
          通知标题
        </view>
        <input
          class="form-item__input"
          type="text"
          placeholder="请输入通知标题"
          v-model="form.title"
          maxlength="50"
        />
      </view>

      <view class="form-item">
        <view class="form-item__label">
          <text class="required">*</text>
          通知内容
        </view>
        <textarea
          class="form-item__textarea"
          placeholder="请输入通知内容"
          v-model="form.content"
          maxlength="500"
          :auto-height="false"
          :show-confirm-bar="false"
        />
        <view class="form-item__count">{{ form.content.length }}/500</view>
      </view>

      <view class="form-item">
        <view class="form-item__label">接收对象</view>
        <view class="form-item__text">该讲座所有已报名用户</view>
      </view>
    </view>

    <!-- 发送按钮 -->
    <view class="submit-area safe-bottom" v-if="currentLectureId">
      <view class="btn-primary submit-btn" @tap="handleSubmit">
        <text>发送通知</text>
      </view>
    </view>

    <view v-if="!currentLectureId">
      <EmptyState text="请先选择讲座" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMyLectureOptions } from '@/api/lecture'
import { sendNotification } from '@/api/notification'
import type { LectureOption } from '@/types'
import EmptyState from '@/components/EmptyState.vue'

const lectureOptions = ref<LectureOption[]>([])
const selectedLectureIndex = ref(-1)
const currentLectureId = ref<number>(0)
const submitting = ref(false)

const form = reactive({
  title: '',
  content: ''
})

async function loadLectureOptions() {
  try {
    const res = await getMyLectureOptions()
    lectureOptions.value = res
  } catch (error) {
    console.error('加载讲座列表失败:', error)
  }
}

function onLectureChange(e: any) {
  selectedLectureIndex.value = Number(e.detail.value)
  currentLectureId.value = lectureOptions.value[selectedLectureIndex.value].id
}

function validate(): boolean {
  if (!form.title.trim()) {
    uni.showToast({ title: '请输入通知标题', icon: 'none' })
    return false
  }
  if (!form.content.trim()) {
    uni.showToast({ title: '请输入通知内容', icon: 'none' })
    return false
  }
  return true
}

async function handleSubmit() {
  if (!validate()) return
  if (submitting.value) return

  submitting.value = true
  try {
    await sendNotification({
      lectureId: currentLectureId.value,
      title: form.title.trim(),
      content: form.content.trim()
    })
    uni.showToast({ title: '发送成功', icon: 'success' })
    form.title = ''
    form.content = ''
  } catch (error) {
    console.error('发送通知失败:', error)
  } finally {
    submitting.value = false
  }
}

onLoad((options) => {
  loadLectureOptions()
  if (options?.lectureId) {
    currentLectureId.value = Number(options.lectureId)
  }
})
</script>

<style lang="scss" scoped>
.selector {
  &__content {
    display: flex;
    align-items: center;
    padding: 8rpx 0;
  }

  &__label {
    font-size: 28rpx;
    color: $text-color;
    margin-right: 16rpx;
  }

  &__value {
    flex: 1;
    font-size: 28rpx;
    color: $title-color;
    font-weight: 500;
  }

  &__arrow {
    font-size: 28rpx;
    color: $secondary-color;
  }
}

.form {
  &-item {
    margin-bottom: 32rpx;

    &:last-child {
      margin-bottom: 0;
    }

    &__label {
      font-size: 28rpx;
      color: $title-color;
      font-weight: 500;
      margin-bottom: 16rpx;

      .required {
        color: $danger-color;
        margin-right: 4rpx;
      }
    }

    &__input {
      width: 100%;
      height: 80rpx;
      background-color: $bg-color;
      border-radius: 12rpx;
      padding: 0 24rpx;
      font-size: 28rpx;
      color: $title-color;
    }

    &__textarea {
      width: 100%;
      min-height: 240rpx;
      background-color: $bg-color;
      border-radius: 12rpx;
      padding: 20rpx 24rpx;
      font-size: 28rpx;
      color: $title-color;
      line-height: 1.6;
    }

    &__count {
      text-align: right;
      font-size: 22rpx;
      color: $secondary-color;
      margin-top: 8rpx;
    }

    &__text {
      font-size: 26rpx;
      color: $secondary-color;
      line-height: 80rpx;
    }
  }
}

.submit-area {
  padding: 32rpx 0;
}

.submit-btn {
  display: flex;
  justify-content: center;
}
</style>
