<template>
  <div class="signin-list">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="讲座" prop="lectureId">
        <el-select v-model="queryParams.lectureId" placeholder="选择讲座" filterable clearable style="width: 250px">
          <el-option v-for="item in lectureOptions" :key="item.id" :label="item.title" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="姓名/学号" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="签到方式" prop="signInType">
        <el-select v-model="queryParams.signInType" placeholder="全部方式" clearable style="width: 130px">
          <el-option label="手动签到" :value="0" />
          <el-option label="扫码签到" :value="1" />
          <el-option label="人脸签到" :value="2" />
        </el-select>
      </el-form-item>
    </SearchForm>

    <div class="action-bar">
      <el-button type="primary" :icon="Plus" @click="handleManualSignIn">手动签到</el-button>
      <el-button type="success" :icon="Download" @click="handleExport">导出记录</el-button>
    </div>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="lectureTitle" label="讲座名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="signInTime" label="签到时间" width="170" />
        <el-table-column prop="signInType" label="签到方式" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getSignInTypeTag(row.signInType)" size="small">
              {{ getSignInTypeText(row.signInType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="签到位置" width="150" show-overflow-tooltip />
      </el-table>

      <Pagination v-model:page="queryParams.page" v-model:page-size="queryParams.pageSize" :total="total" @change="loadData" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Plus, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getLectureList } from '@/api/lecture'
import type { Lecture } from '@/types/lecture'
import { useTable } from '@/composables/useTable'

const lectureOptions = ref<Lecture[]>([])

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable({
  apiFn: (params: any) => Promise.resolve({ data: { list: [], total: 0 }, code: 200, message: '' }),
  defaultParams: { lectureId: undefined, keyword: '', signInType: undefined, page: 1, pageSize: 10 },
})

function getSignInTypeText(type: number): string {
  const map: Record<number, string> = { 0: '手动签到', 1: '扫码签到', 2: '人脸签到' }
  return map[type] || '未知'
}

function getSignInTypeTag(type: number): string {
  const map: Record<number, string> = { 0: 'info', 1: 'success', 2: 'primary' }
  return map[type] || 'info'
}

function handleManualSignIn() {
  ElMessage.info('手动签到功能开发中...')
}

function handleExport() {
  ElMessage.info('导出功能开发中...')
}

async function loadLectureOptions() {
  try {
    const res = await getLectureList({ page: 1, pageSize: 200 })
    lectureOptions.value = res.data.list
  } catch {}
}

loadLectureOptions()
</script>

<style scoped lang="scss">
.signin-list {
  .action-bar {
    margin-bottom: $module-gap;
  }
}
</style>
