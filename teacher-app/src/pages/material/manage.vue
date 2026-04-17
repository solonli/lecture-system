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

    <!-- 上传按钮 -->
    <view class="action-row" v-if="currentLectureId">
      <view class="btn-primary action-btn" @tap="chooseFile">
        <text>+ 上传新资料</text>
      </view>
    </view>

    <!-- 资料列表 -->
    <view class="material-list" v-if="currentLectureId">
      <view
        class="material-item card"
        v-for="item in materialList"
        :key="item.id"
      >
        <view class="material-item__icon">
          <text>{{ getFileIcon(item.fileType) }}</text>
        </view>
        <view class="material-item__info">
          <view class="material-item__name">{{ item.fileName }}</view>
          <view class="material-item__meta">
            <text class="meta-text">{{ item.fileType }}</text>
            <text class="meta-divider">|</text>
            <text class="meta-text">{{ formatFileSize(item.fileSize) }}</text>
            <text class="meta-divider">|</text>
            <text class="meta-text">{{ formatDateTime(item.uploadedAt, 'short') }}</text>
          </view>
        </view>
        <view class="material-item__action" @tap="deleteMaterial(item.id)">
          <text class="delete-text">删除</text>
        </view>
      </view>

      <view v-if="materialList.length === 0 && !loading">
        <EmptyState text="暂无资料" />
      </view>

      <view class="load-more" v-if="loading">
        <text class="load-more__text">加载中...</text>
      </view>
      <view class="load-more" v-else-if="finished && materialList.length > 0">
        <text class="load-more__text">没有更多了</text>
      </view>
    </view>

    <view v-else>
      <EmptyState text="请先选择讲座" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMyLectureOptions } from '@/api/lecture'
import { getMaterialList, uploadMaterial, deleteMaterial as deleteMaterialApi } from '@/api/material'
import type { Material, LectureOption } from '@/types'
import { formatDateTime, formatFileSize } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'

const lectureOptions = ref<LectureOption[]>([])
const selectedLectureIndex = ref(-1)
const currentLectureId = ref<number>(0)
const materialList = ref<Material[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)

function getFileIcon(fileType: string): string {
  const type = fileType.toLowerCase()
  if (type.includes('pdf')) return '&#x1F4C4;'
  if (type.includes('word') || type.includes('doc')) return '&#x1F4DD;'
  if (type.includes('excel') || type.includes('xls')) return '&#x1F4CA;'
  if (type.includes('ppt') || type.includes('presentation')) return '&#x1F3AC;'
  if (type.includes('image') || type.includes('jpg') || type.includes('png')) return '&#x1F5BC;'
  return '&#x1F4CE;'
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
  materialList.value = []
  loadMaterials()
}

async function loadMaterials() {
  if (loading.value || !currentLectureId.value) return
  loading.value = true
  try {
    const res = await getMaterialList(currentLectureId.value, {
      page: page.value,
      pageSize: 10
    })
    materialList.value = [...materialList.value, ...res.list]
    if (materialList.value.length >= res.total) {
      finished.value = true
    }
    page.value++
  } catch (error) {
    console.error('加载资料列表失败:', error)
  } finally {
    loading.value = false
  }
}

function chooseFile() {
  // #ifdef MP-WEIXIN
  wx.chooseMessageFile({
    count: 1,
    type: 'file',
    success: async (res: any) => {
      const file = res.tempFiles[0]
      await handleUpload(file.path, file.name)
    },
    fail: () => {
      uni.showToast({ title: '选择文件失败', icon: 'none' })
    }
  })
  // #endif
  // #ifndef MP-WEIXIN
  uni.chooseFile({
    count: 1,
    success: async (res: any) => {
      const file = res.tempFiles[0]
      await handleUpload(file.path, file.name)
    },
    fail: () => {
      uni.showToast({ title: '选择文件失败', icon: 'none' })
    }
  })
  // #endif
}

async function handleUpload(filePath: string, fileName: string) {
  try {
    await uploadMaterial(currentLectureId.value, filePath, fileName)
    uni.showToast({ title: '上传成功', icon: 'success' })
    page.value = 1
    finished.value = false
    materialList.value = []
    loadMaterials()
  } catch (error) {
    uni.showToast({ title: '上传失败', icon: 'none' })
  }
}

async function deleteMaterial(id: number) {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除该资料吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await deleteMaterialApi(id)
          uni.showToast({ title: '删除成功', icon: 'success' })
          materialList.value = materialList.value.filter(item => item.id !== id)
        } catch (error) {
          uni.showToast({ title: '删除失败', icon: 'none' })
        }
      }
    }
  })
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

.action-row {
  margin-bottom: 24rpx;
}

.action-btn {
  display: flex;
  justify-content: center;
}

.material-item {
  display: flex;
  align-items: center;

  &__icon {
    width: 80rpx;
    height: 80rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 40rpx;
    background-color: $bg-color;
    border-radius: 12rpx;
    margin-right: 20rpx;
  }

  &__info {
    flex: 1;
    min-width: 0;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 500;
    color: $title-color;
    margin-bottom: 8rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__meta {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
  }

  .meta-text {
    font-size: 22rpx;
    color: $secondary-color;
  }

  .meta-divider {
    margin: 0 8rpx;
    font-size: 22rpx;
    color: $border-color;
  }

  &__action {
    padding: 12rpx 24rpx;
    margin-left: 16rpx;
  }

  .delete-text {
    font-size: 26rpx;
    color: $danger-color;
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
