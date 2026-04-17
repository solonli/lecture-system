<template>
  <view class="page-expert-list">
    <!-- 搜索 -->
    <view class="page-expert-list__search">
      <view class="page-expert-list__input-wrap">
        <text class="page-expert-list__icon">&#x1F50D;</text>
        <input
          class="page-expert-list__input"
          type="text"
          placeholder="搜索专家..."
          :value="keyword"
          confirm-type="search"
          @input="onInput"
          @confirm="doSearch"
        />
      </view>
    </view>

    <!-- 专家列表 -->
    <scroll-view
      scroll-y
      class="page-expert-list__list"
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="container">
        <view v-if="list.length > 0">
          <ExpertCard
            v-for="item in list"
            :key="item.id"
            :expert="item"
            @click="goDetail"
          />
        </view>
        <EmptyState v-else-if="!loading" text="暂无专家" />
        <LoadingMore :loading="loading" :finished="finished" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import type { Expert } from '@/types'
import { getExpertList } from '@/api/expert'
import ExpertCard from '@/components/ExpertCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingMore from '@/components/LoadingMore.vue'

const keyword = ref('')
const list = ref<Expert[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const page = ref(1)
const pageSize = 10

onMounted(() => {
  loadData(true)
})

function onInput(e: any) {
  keyword.value = e.detail.value
}

function doSearch() {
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
    const res = await getExpertList({
      page: page.value,
      pageSize,
      keyword: keyword.value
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

function goDetail(expert: Expert) {
  uni.navigateTo({ url: `/pages/expert/detail?id=${expert.id}` })
}
</script>

<style lang="scss" scoped>
.page-expert-list {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color;

  &__search {
    padding: 16rpx 24rpx;
    background-color: #FFFFFF;
  }

  &__input-wrap {
    display: flex;
    flex-direction: row;
    align-items: center;
    background-color: #F5F5F5;
    border-radius: 36rpx;
    padding: 0 24rpx;
    height: 72rpx;
  }

  &__icon {
    font-size: 28rpx;
    margin-right: 12rpx;
  }

  &__input {
    flex: 1;
    font-size: 28rpx;
    color: $title-color;
  }

  &__list {
    flex: 1;
    overflow: hidden;
  }
}
</style>
