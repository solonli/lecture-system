<template>
  <view class="container">
    <!-- 讲师信息 -->
    <view class="teacher-info card">
      <view class="teacher-info__avatar">
        <image
          class="avatar-img"
          :src="userStore.userInfo?.avatar || '/static/default-avatar.png'"
          mode="aspectFill"
        />
      </view>
      <view class="teacher-info__detail">
        <view class="teacher-info__name">{{ userStore.userInfo?.realName || '讲师' }}</view>
        <view class="teacher-info__title">{{ userStore.userInfo?.title || '' }}</view>
      </view>
    </view>

    <!-- 统计卡片 -->
    <view class="stats-row">
      <view class="stats-row__item">
        <StatCard
          icon="&#x1F4DA;"
          label="总讲座数"
          :value="stats.totalLectures"
          type="primary"
        />
      </view>
      <view class="stats-row__item">
        <StatCard
          icon="&#x1F465;"
          label="总报名人数"
          :value="stats.totalEnrollments"
          type="success"
        />
      </view>
    </view>
    <view class="stats-row">
      <view class="stats-row__item">
        <StatCard
          icon="&#x2B50;"
          label="平均评分"
          :value="stats.averageScore > 0 ? stats.averageScore.toFixed(1) : '-'"
          type="warning"
        />
      </view>
      <view class="stats-row__item">
        <StatCard
          icon="&#x1F4CA;"
          label="进行中"
          :value="ongoingCount"
          type="success"
        />
      </view>
    </view>

    <!-- 讲座列表 -->
    <view class="section">
      <view class="section__header">
        <text class="section__title">我的讲座</text>
      </view>

      <view v-if="lectureList.length === 0 && !loading">
        <EmptyState text="暂无讲座" />
      </view>

      <view v-else>
        <LectureCard
          v-for="item in lectureList"
          :key="item.id"
          :lecture="item"
          @click="goToDetail"
        />
      </view>

      <view class="load-more" v-if="loading">
        <text class="load-more__text">加载中...</text>
      </view>
      <view class="load-more" v-else-if="finished && lectureList.length > 0">
        <text class="load-more__text">没有更多了</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { getMyLectures, getMyLectureStats } from '@/api/lecture'
import type { Lecture, LectureStats } from '@/types'
import StatCard from '@/components/StatCard.vue'
import LectureCard from '@/components/LectureCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const userStore = useUserStore()

const lectureList = ref<Lecture[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const pageSize = 10

const stats = ref<LectureStats>({
  totalLectures: 0,
  totalEnrollments: 0,
  averageScore: 0
})

const ongoingCount = computed(() => {
  return lectureList.value.filter(l => l.status === 'ONGOING').length
})

/** 加载讲座列表 */
async function loadLectures(reset = false) {
  if (loading.value) return
  if (finished.value && !reset) return

  loading.value = true
  try {
    const res = await getMyLectures({ page: page.value, pageSize })
    if (reset) {
      lectureList.value = res.list
    } else {
      lectureList.value = [...lectureList.value, ...res.list]
    }
    if (lectureList.value.length >= res.total) {
      finished.value = true
    }
    page.value++
  } catch (error) {
    console.error('加载讲座列表失败:', error)
  } finally {
    loading.value = false
  }
}

/** 加载统计数据 */
async function loadStats() {
  try {
    const res = await getMyLectureStats()
    stats.value = res
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

/** 跳转讲座详情 */
function goToDetail(lecture: Lecture) {
  uni.navigateTo({ url: `/pages/lecture/detail?id=${lecture.id}` })
}

onMounted(() => {
  loadLectures()
  loadStats()
})

onPullDownRefresh(() => {
  page.value = 1
  finished.value = false
  loadLectures(true).then(() => {
    loadStats()
    uni.stopPullDownRefresh()
  })
})

onReachBottom(() => {
  loadLectures()
})
</script>

<style lang="scss" scoped>
.teacher-info {
  display: flex;
  align-items: center;
  padding: 32rpx;

  &__avatar {
    margin-right: 24rpx;
  }

  .avatar-img {
    width: 100rpx;
    height: 100rpx;
    border-radius: 50%;
    background-color: $bg-color;
  }

  &__name {
    font-size: 34rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 8rpx;
  }

  &__title {
    font-size: 26rpx;
    color: $secondary-color;
  }
}

.stats-row {
  display: flex;
  gap: 20rpx;
  margin-bottom: 20rpx;

  &__item {
    flex: 1;
  }
}

.section {
  margin-top: 16rpx;

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
    padding: 0 8rpx;
  }

  &__title {
    font-size: 32rpx;
    font-weight: 600;
    color: $title-color;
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
