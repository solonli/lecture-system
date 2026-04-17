<template>
  <view class="page-mine-certificates">
    <scroll-view
      scroll-y
      class="page-mine-certificates__list"
      @scrolltolower="loadMore"
    >
      <view class="container">
        <view v-if="list.length > 0">
          <view v-for="item in list" :key="item.id" class="card page-mine-certificates__item">
            <view class="page-mine-certificates__header">
              <text class="page-mine-certificates__title">{{ item.lectureTitle }}</text>
              <view class="page-mine-certificates__download" @click="download(item)">
                <text class="page-mine-certificates__download-text">下载</text>
              </view>
            </view>
            <view class="page-mine-certificates__meta">
              <text class="page-mine-certificates__meta-item">证书编号: {{ item.certificateNo }}</text>
              <text class="page-mine-certificates__meta-item">颁发时间: {{ formatDate(item.createTime) }}</text>
            </view>
          </view>
        </view>
        <EmptyState v-else-if="!loading" text="暂无证书" />
        <LoadingMore :loading="loading" :finished="finished" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import type { Certificate } from '@/types'
import { getMyCertificates } from '@/api/statistics'
import { formatDate } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import LoadingMore from '@/components/LoadingMore.vue'

const list = ref<Certificate[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const pageSize = 10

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
    const res = await getMyCertificates({ page: page.value, pageSize })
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

function download(cert: Certificate) {
  uni.showLoading({ title: '下载中...' })
  uni.downloadFile({
    url: cert.downloadUrl,
    success: (res) => {
      uni.openDocument({
        filePath: res.tempFilePath,
        success: () => {
          uni.hideLoading()
        },
        fail: () => {
          uni.hideLoading()
          uni.showToast({ title: '打开失败', icon: 'none' })
        }
      })
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '下载失败', icon: 'none' })
    }
  })
}
</script>

<style lang="scss" scoped>
.page-mine-certificates {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color;

  &__list {
    flex: 1;
    overflow: hidden;
  }

  &__item {
    display: flex;
    flex-direction: column;
  }

  &__header {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16rpx;
  }

  &__title {
    flex: 1;
    font-size: 30rpx;
    font-weight: 600;
    color: $title-color;
    margin-right: 16rpx;
  }

  &__download {
    padding: 8rpx 24rpx;
    border: 2rpx solid $primary-color;
    border-radius: 24rpx;
    flex-shrink: 0;
  }

  &__download-text {
    font-size: 24rpx;
    color: $primary-color;
  }

  &__meta {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }

  &__meta-item {
    font-size: 24rpx;
    color: $secondary-color;
  }
}
</style>
