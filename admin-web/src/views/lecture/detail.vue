<template>
  <div class="lecture-detail">
    <el-card shadow="never">
      <template #header>
        <div class="flex-between">
          <span class="card-header-title">讲座详情</span>
          <div>
            <el-button :icon="ArrowLeft" @click="$router.back()">返回</el-button>
            <el-button type="primary" :icon="Edit" @click="$router.push(`/lecture/edit/${lecture?.id}`)">编辑</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border v-loading="loading">
        <el-descriptions-item label="讲座标题" :span="2">
          <h3>{{ lecture?.title }}</h3>
        </el-descriptions-item>
        <el-descriptions-item label="讲座分类">
          <el-tag>{{ lecture?.category }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="讲座类型">{{ lecture?.type }}</el-descriptions-item>
        <el-descriptions-item label="主讲人">{{ lecture?.speaker }}</el-descriptions-item>
        <el-descriptions-item label="主讲人职称">{{ lecture?.speakerTitle }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ lecture?.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ lecture?.endTime }}</el-descriptions-item>
        <el-descriptions-item label="讲座地点" :span="2">{{ lecture?.location }}</el-descriptions-item>
        <el-descriptions-item label="容纳人数">{{ lecture?.capacity }}</el-descriptions-item>
        <el-descriptions-item label="已报名人数">
          <span :style="{ color: lecture && lecture.enrolledCount >= lecture.capacity ? '#FF4D4F' : '' }">
            {{ lecture?.enrolledCount }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="签到人数">{{ lecture?.signCount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="lecture ? getLectureStatusType(lecture.status) : 'info'">
            {{ lecture ? formatLectureStatus(lecture.status) : '' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="报名时间">
          {{ lecture?.enrollStartTime }} ~ {{ lecture?.enrollEndTime }}
        </el-descriptions-item>
        <el-descriptions-item label="标签" :span="2">
          <el-tag v-for="tag in lecture?.tags" :key="tag" class="tag-item" type="primary">{{ tag }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="讲座简介" :span="2">
          <div class="description-content" v-html="lecture?.description"></div>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 附件列表 -->
    <el-card shadow="never" class="mt-16" v-if="lecture?.materials?.length">
      <template #header>
        <span class="card-header-title">讲稿课件</span>
      </template>
      <el-table :data="lecture.materials" stripe>
        <el-table-column prop="name" label="文件名" min-width="200" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="size" label="大小" width="120">
          <template #default="{ row }">{{ formatFileSize(row.size) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, Edit } from '@element-plus/icons-vue'
import { getLectureDetail } from '@/api/lecture'
import { formatLectureStatus, getLectureStatusType, formatFileSize } from '@/utils/format'
import type { Lecture } from '@/types/lecture'

const route = useRoute()
const loading = ref(false)
const lecture = ref<Lecture | null>(null)

async function loadDetail() {
  loading.value = true
  try {
    const res = await getLectureDetail(Number(route.params.id))
    lecture.value = res.data
  } catch {} finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped lang="scss">
.lecture-detail {
  .card-header-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $title-color;
  }

  .mt-16 {
    margin-top: $module-gap;
  }

  .tag-item {
    margin-right: 8px;
    margin-bottom: 4px;
  }

  .description-content {
    line-height: 1.8;
    color: $text-color;

    :deep(img) {
      max-width: 100%;
    }
  }
}
</style>
