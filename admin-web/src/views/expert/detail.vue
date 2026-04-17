<template>
  <div class="expert-detail">
    <el-card shadow="never">
      <template #header>
        <div class="flex-between">
          <span class="card-header-title">专家详情</span>
          <div>
            <el-button :icon="ArrowLeft" @click="$router.back()">返回</el-button>
            <el-button type="primary" :icon="Edit" @click="$router.push(`/expert/edit/${expert?.id}`)">编辑</el-button>
          </div>
        </div>
      </template>

      <div class="expert-profile" v-loading="loading">
        <div class="profile-header">
          <el-avatar :size="100" :src="expert?.avatar">
            {{ expert?.name?.charAt(0) }}
          </el-avatar>
          <div class="profile-info">
            <h2>{{ expert?.name }}</h2>
            <p class="profile-title">{{ expert?.title }} | {{ expert?.organization }} - {{ expert?.department }}</p>
            <p class="profile-field">研究领域：{{ expert?.researchField }}</p>
            <el-tag :type="expert?.status === 1 ? 'success' : 'info'">
              {{ expert?.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </div>
        </div>

        <el-divider />

        <el-descriptions :column="2" border>
          <el-descriptions-item label="邮箱">{{ expert?.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ expert?.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="讲座数量">{{ expert?.lectureCount }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ expert?.createTime }}</el-descriptions-item>
          <el-descriptions-item label="个人简介" :span="2">
            {{ expert?.bio || '暂无简介' }}
          </el-descriptions-item>
          <el-descriptions-item label="主要成就" :span="2">
            <div v-if="expert?.achievements?.length">
              <el-tag v-for="(item, index) in expert.achievements" :key="index" class="tag-item" type="primary">{{ item }}</el-tag>
            </div>
            <span v-else class="text-muted">暂无</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, Edit } from '@element-plus/icons-vue'
import { getExpertDetail } from '@/api/expert'
import type { Expert } from '@/types/expert'

const route = useRoute()
const loading = ref(false)
const expert = ref<Expert | null>(null)

async function loadDetail() {
  loading.value = true
  try {
    const res = await getExpertDetail(Number(route.params.id))
    expert.value = res.data
  } catch {} finally {
    loading.value = false
  }
}

onMounted(() => loadDetail())
</script>

<style scoped lang="scss">
.expert-detail {
  .card-header-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $title-color;
  }

  .profile-header {
    display: flex;
    gap: 24px;
    align-items: flex-start;
  }

  .profile-info {
    h2 {
      font-size: $font-size-lg;
      color: $title-color;
      margin: 0 0 8px 0;
    }
  }

  .profile-title {
    font-size: $font-size-base;
    color: $text-color;
    margin: 0 0 4px 0;
  }

  .profile-field {
    font-size: $font-size-base;
    color: $secondary-text-color;
    margin: 0 0 8px 0;
  }

  .tag-item {
    margin-right: 8px;
    margin-bottom: 4px;
  }

  .text-muted {
    color: $secondary-text-color;
  }
}
</style>
