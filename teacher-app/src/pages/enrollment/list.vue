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

    <!-- 搜索栏 -->
    <view class="search-bar card" v-if="currentLectureId">
      <input
        class="search-bar__input"
        type="text"
        placeholder="搜索用户姓名"
        v-model="keyword"
        confirm-type="search"
        @confirm="onSearch"
      />
    </view>

    <!-- 操作按钮 -->
    <view class="action-row" v-if="currentLectureId">
      <view class="btn-primary action-btn" @tap="exportList">
        <text>导出名单</text>
      </view>
    </view>

    <!-- 报名列表 -->
    <view class="enrollment-list" v-if="currentLectureId">
      <view
        class="enrollment-item card"
        v-for="item in enrollmentList"
        :key="item.id"
      >
        <view class="enrollment-item__header">
          <view class="enrollment-item__avatar">
            <image
              class="avatar-img"
              :src="item.userAvatar || '/static/default-avatar.png'"
              mode="aspectFill"
            />
          </view>
          <view class="enrollment-item__info">
            <view class="enrollment-item__name">{{ item.userName }}</view>
            <view class="enrollment-item__time">
              报名时间：{{ formatDateTime(item.enrolledAt, 'full') }}
            </view>
          </view>
          <view :class="['tag', getEnrollmentStatusTag(item.status)]">
            {{ getEnrollmentStatusText(item.status) }}
          </view>
        </view>
      </view>

      <view v-if="enrollmentList.length === 0 && !loading">
        <EmptyState text="暂无报名记录" />
      </view>

      <view class="load-more" v-if="loading">
        <text class="load-more__text">加载中...</text>
      </view>
      <view class="load-more" v-else-if="finished && enrollmentList.length > 0">
        <text class="load-more__text">没有更多了</text>
      </view>
    </view>

    <view v-else>
      <EmptyState text="请先选择讲座" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMyLectureOptions } from '@/api/lecture'
import { getEnrollmentList, exportEnrollments } from '@/api/enrollment'
import type { Enrollment, LectureOption } from '@/types'
import { formatDateTime, getEnrollmentStatusText } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const lectureOptions = ref<LectureOption[]>([])
const selectedLectureIndex = ref(-1)
const currentLectureId = ref<number>(0)
const keyword = ref('')
const enrollmentList = ref<Enrollment[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)

function getEnrollmentStatusTag(status: string): string {
  const map: Record<string, string> = {
    ENROLLED: 'tag-primary',
    CANCELLED: 'tag-danger',
    CHECKED_IN: 'tag-success'
  }
  return map[status] || 'tag-primary'
}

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
  page.value = 1
  finished.value = false
  enrollmentList.value = []
  loadEnrollments()
}

async function loadEnrollments() {
  if (loading.value || !currentLectureId.value) return
  loading.value = true
  try {
    const res = await getEnrollmentList(currentLectureId.value, {
      page: page.value,
      pageSize: 10,
      keyword: keyword.value || undefined
    })
    enrollmentList.value = [...enrollmentList.value, ...res.list]
    if (enrollmentList.value.length >= res.total) {
      finished.value = true
    }
    page.value++
  } catch (error) {
    console.error('加载报名列表失败:', error)
  } finally {
    loading.value = false
  }
}

function onSearch() {
  page.value = 1
  finished.value = false
  enrollmentList.value = []
  loadEnrollments()
}

async function exportList() {
  try {
    await exportEnrollments(currentLectureId.value)
    uni.showToast({ title: '导出成功', icon: 'success' })
  } catch (error) {
    console.error('导出失败:', error)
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

.search-bar {
  &__input {
    width: 100%;
    height: 72rpx;
    background-color: $bg-color;
    border-radius: 12rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
  }
}

.action-row {
  margin-bottom: 24rpx;
}

.action-btn {
  display: flex;
  justify-content: center;
}

.enrollment-item {
  &__header {
    display: flex;
    align-items: center;
  }

  &__avatar {
    margin-right: 20rpx;
  }

  .avatar-img {
    width: 72rpx;
    height: 72rpx;
    border-radius: 50%;
    background-color: $bg-color;
  }

  &__info {
    flex: 1;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 500;
    color: $title-color;
    margin-bottom: 8rpx;
  }

  &__time {
    font-size: 24rpx;
    color: $secondary-color;
  }
}

.load-more {
  display: flex;
  justify-content: center;
  padding: 32rpx 0;

  &__text {
    font-size: 24rpx;
    color: $secondary-color;
  }
}
</style>
