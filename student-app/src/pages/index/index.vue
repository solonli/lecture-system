<template>
  <view class="page-index">
    <!-- 搜索栏 -->
    <SearchBar @click="goSearch" />

    <!-- 分类Tab -->
    <TabBar :tabs="categories" :currentIndex="currentCategory" @change="onCategoryChange" />

    <!-- 讲座列表 -->
    <scroll-view
      scroll-y
      class="page-index__list"
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="container">
        <view v-if="list.length > 0">
          <LectureCard
            v-for="item in list"
            :key="item.id"
            :lecture="item"
            @click="goDetail"
            @collect="handleCollect"
          />
        </view>
        <EmptyState v-else-if="!loading" text="暂无讲座" />
        <LoadingMore :loading="loading" :finished="finished" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import type { Lecture } from '@/types'
import { getLectureList } from '@/api/lecture'
import { collectLecture, uncollectLecture } from '@/api/collection'
import { useAuth } from '@/composables/useAuth'
import SearchBar from '@/components/SearchBar.vue'
import TabBar from '@/components/TabBar.vue'
import LectureCard from '@/components/LectureCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingMore from '@/components/LoadingMore.vue'

const categories = ['全部', '学术', '职业规划', '心理健康', '技能培训']
const categoryIds = ['all', 'academic', 'career', 'mental_health', 'skill_training']
const currentCategory = ref(0)

const list = ref<Lecture[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const page = ref(1)
const pageSize = 10

const { requireAuth } = useAuth()

onMounted(() => {
  loadData(true)
})

async function loadData(isRefresh = false) {
  if (loading.value) return
  if (isRefresh) {
    page.value = 1
    finished.value = false
  }
  loading.value = true
  try {
    const res = await getLectureList({
      page: page.value,
      pageSize,
      categoryId: categoryIds[currentCategory.value]
    })
    const result = res.data
    if (isRefresh) {
      list.value = result.list
    } else {
      list.value = [...list.value, ...result.list]
    }
    if (list.value.length >= result.total) {
      finished.value = true
    } else {
      page.value++
    }
  } catch {
    if (isRefresh) list.value = []
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function onRefresh() {
  refreshing.value = true
  loadData(true)
}

function loadMore() {
  if (!finished.value && !loading.value) {
    loadData()
  }
}

function onCategoryChange(index: number) {
  currentCategory.value = index
  loadData(true)
}

function goSearch() {
  uni.navigateTo({ url: '/pages/search/index' })
}

function goDetail(lecture: Lecture) {
  uni.navigateTo({ url: `/pages/lecture/detail?id=${lecture.id}` })
}

async function handleCollect(lecture: Lecture) {
  if (!requireAuth()) return
  try {
    if (lecture.isCollected) {
      await uncollectLecture(lecture.id)
      lecture.isCollected = false
      uni.showToast({ title: '已取消收藏', icon: 'none' })
    } else {
      await collectLecture(lecture.id)
      lecture.isCollected = true
      uni.showToast({ title: '已收藏', icon: 'none' })
    }
  } catch {
    // 错误已在request中处理
  }
}
</script>

<style lang="scss" scoped>
.page-index {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color;

  &__list {
    flex: 1;
    overflow: hidden;
  }
}
</style>
