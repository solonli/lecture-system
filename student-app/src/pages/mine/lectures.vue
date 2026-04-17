<template>
  <view class="page-mine-lectures">
    <!-- Tab切换 -->
    <TabBar :tabs="tabs" :currentIndex="currentTab" @change="onTabChange" />

    <!-- 列表 -->
    <scroll-view
      scroll-y
      class="page-mine-lectures__list"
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
          />
        </view>
        <EmptyState v-else-if="!loading" text="暂无讲座记录" />
        <LoadingMore :loading="loading" :finished="finished" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import type { Lecture } from '@/types'
import { getMyEnrollments } from '@/api/enrollment'
import TabBar from '@/components/TabBar.vue'
import LectureCard from '@/components/LectureCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingMore from '@/components/LoadingMore.vue'

const tabs = ['全部', '已报名', '已签到', '已缺席', '已结束']
const statusMap = ['', 'enrolled', 'checked', 'absent', 'ended']
const currentTab = ref(0)

const list = ref<Lecture[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const page = ref(1)
const pageSize = 10

onMounted(() => {
  loadData(true)
})

function onTabChange(index: number) {
  currentTab.value = index
  loadData(true)
}

async function loadData(isRefresh = false) {
  if (loading.value) return
  if (isRefresh) {
    page.value = 1
    finished.value = false
  }
  loading.value = true
  try {
    const res = await getMyEnrollments({
      status: statusMap[currentTab.value],
      page: page.value,
      pageSize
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

function goDetail(lecture: Lecture) {
  uni.navigateTo({ url: `/pages/lecture/detail?id=${lecture.id}` })
}
</script>

<style lang="scss" scoped>
.page-mine-lectures {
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
