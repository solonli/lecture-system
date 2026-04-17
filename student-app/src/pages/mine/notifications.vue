<template>
  <view class="page-mine-notifications">
    <!-- Tab切换 -->
    <TabBar :tabs="tabs" :currentIndex="currentTab" @change="onTabChange" />

    <!-- 通知列表 -->
    <scroll-view
      scroll-y
      class="page-mine-notifications__list"
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="container">
        <view v-if="list.length > 0">
          <view
            v-for="item in list"
            :key="item.id"
            class="card page-mine-notifications__item"
            :class="{ unread: !item.isRead }"
            @click="markRead(item)"
          >
            <view class="page-mine-notifications__header">
              <view class="page-mine-notifications__dot" :class="{ show: !item.isRead }" />
              <text class="page-mine-notifications__type">{{ typeText(item.type) }}</text>
              <text class="page-mine-notifications__time">{{ formatRelativeTime(item.createTime) }}</text>
            </view>
            <text class="page-mine-notifications__title">{{ item.title }}</text>
            <text class="page-mine-notifications__content text-ellipsis-2">{{ item.content }}</text>
          </view>
        </view>
        <EmptyState v-else-if="!loading" text="暂无消息" />
        <LoadingMore :loading="loading" :finished="finished" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import type { Notification } from '@/types'
import { getNotifications, markNotificationRead } from '@/api/notification'
import { formatRelativeTime } from '@/utils/format'
import TabBar from '@/components/TabBar.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingMore from '@/components/LoadingMore.vue'

const tabs = ['全部', '系统通知', '讲座通知', '报名通知']
const typeMap = ['', 'system', 'lecture', 'enrollment']
const currentTab = ref(0)

const list = ref<Notification[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const page = ref(1)
const pageSize = 10

onMounted(() => {
  loadData(true)
})

function typeText(type: string): string {
  const map: Record<string, string> = {
    system: '系统通知',
    lecture: '讲座通知',
    enrollment: '报名通知'
  }
  return map[type] || '通知'
}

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
    const res = await getNotifications({
      type: typeMap[currentTab.value],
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

async function markRead(item: Notification) {
  if (!item.isRead) {
    try {
      await markNotificationRead(item.id)
      item.isRead = true
    } catch {
      // 忽略
    }
  }
}
</script>

<style lang="scss" scoped>
.page-mine-notifications {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color;

  &__list {
    flex: 1;
    overflow: hidden;
  }

  &__item {
    &.unread {
      background-color: rgba(24, 144, 255, 0.02);
    }
  }

  &__header {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 12rpx;
  }

  &__dot {
    width: 12rpx;
    height: 12rpx;
    border-radius: 50%;
    background-color: transparent;
    margin-right: 8rpx;

    &.show {
      background-color: $danger-color;
    }
  }

  &__type {
    font-size: 22rpx;
    color: $primary-color;
    background-color: rgba(24, 144, 255, 0.1);
    padding: 2rpx 12rpx;
    border-radius: 8rpx;
    margin-right: 16rpx;
  }

  &__time {
    font-size: 22rpx;
    color: $secondary-color;
    margin-left: auto;
  }

  &__title {
    font-size: 28rpx;
    font-weight: 600;
    color: $title-color;
    margin-bottom: 8rpx;
    display: block;
  }

  &__content {
    font-size: 26rpx;
    color: $text-color;
    line-height: 1.6;
  }
}
</style>
