<template>
  <view class="page-search">
    <!-- 搜索栏 -->
    <view class="page-search__header">
      <view class="page-search__input-wrap">
        <text class="page-search__icon">&#x1F50D;</text>
        <input
          class="page-search__input"
          type="text"
          placeholder="搜索讲座、专家..."
          :value="keyword"
          confirm-type="search"
          focus
          @input="onInput"
          @confirm="doSearch"
        />
        <text v-if="keyword" class="page-search__clear" @click="clearKeyword">&#x2715;</text>
      </view>
      <text class="page-search__cancel" @click="goBack">取消</text>
    </view>

    <!-- 筛选 -->
    <view class="page-search__filter">
      <view
        v-for="(cat, index) in categories"
        :key="index"
        class="page-search__filter-item"
        :class="{ active: currentCategory === index }"
        @click="onCategoryChange(index)"
      >
        <text class="page-search__filter-text">{{ cat }}</text>
      </view>
    </view>

    <!-- 搜索结果 -->
    <scroll-view
      scroll-y
      class="page-search__list"
      @scrolltolower="loadMore"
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
        <EmptyState
          v-else-if="!loading && searched"
          text="未找到相关讲座"
        />
        <EmptyState
          v-else-if="!loading && !searched"
          text="输入关键词搜索讲座"
        />
        <LoadingMore :loading="loading" :finished="finished" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Lecture } from '@/types'
import { searchLectures } from '@/api/lecture'
import LectureCard from '@/components/LectureCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingMore from '@/components/LoadingMore.vue'

const categories = ['全部', '学术', '职业规划', '心理健康', '技能培训']
const categoryIds = ['all', 'academic', 'career', 'mental_health', 'skill_training']
const currentCategory = ref(0)

const keyword = ref('')
const list = ref<Lecture[]>([])
const loading = ref(false)
const finished = ref(false)
const searched = ref(false)
const page = ref(1)
const pageSize = 10

function onInput(e: any) {
  keyword.value = e.detail.value
}

function clearKeyword() {
  keyword.value = ''
  list.value = []
  searched.value = false
}

function doSearch() {
  if (!keyword.value.trim()) return
  searched.value = true
  loadData(true)
}

function onCategoryChange(index: number) {
  currentCategory.value = index
  if (searched.value) {
    loadData(true)
  }
}

async function loadData(isRefresh = false) {
  if (loading.value) return
  if (isRefresh) {
    page.value = 1
    finished.value = false
  }
  loading.value = true
  try {
    const res = await searchLectures({
      keyword: keyword.value,
      categoryId: categoryIds[currentCategory.value],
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
  }
}

function loadMore() {
  if (!finished.value && !loading.value) {
    loadData()
  }
}

function goDetail(lecture: Lecture) {
  uni.navigateTo({ url: `/pages/lecture/detail?id=${lecture.id}` })
}

function goBack() {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
.page-search {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color;

  &__header {
    display: flex;
    flex-direction: row;
    align-items: center;
    padding: 16rpx 24rpx;
    background-color: #FFFFFF;
  }

  &__input-wrap {
    flex: 1;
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

  &__clear {
    font-size: 28rpx;
    color: $secondary-color;
    padding: 8rpx;
  }

  &__cancel {
    font-size: 28rpx;
    color: $primary-color;
    margin-left: 24rpx;
    flex-shrink: 0;
  }

  &__filter {
    display: flex;
    flex-direction: row;
    padding: 16rpx 24rpx;
    background-color: #FFFFFF;
    border-bottom: 1rpx solid $border-color;
  }

  &__filter-item {
    padding: 8rpx 24rpx;
    border-radius: 24rpx;
    margin-right: 16rpx;
    background-color: #F5F5F5;

    &.active {
      background-color: rgba(24, 144, 255, 0.1);
    }
  }

  &__filter-text {
    font-size: 24rpx;
    color: $text-color;
  }

  &__filter-item.active .page-search__filter-text {
    color: $primary-color;
    font-weight: 500;
  }

  &__list {
    flex: 1;
    overflow: hidden;
  }
}
</style>
