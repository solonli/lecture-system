<template>
  <div class="lecture-list">
    <!-- 搜索区域 -->
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="讲座标题/主讲人" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="queryParams.category" placeholder="全部分类" clearable style="width: 150px">
          <el-option v-for="item in categories" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 150px">
          <el-option label="草稿" :value="0" />
          <el-option label="待审核" :value="1" />
          <el-option label="已发布" :value="2" />
          <el-option label="报名中" :value="3" />
          <el-option label="进行中" :value="4" />
          <el-option label="已结束" :value="5" />
          <el-option label="已取消" :value="6" />
        </el-select>
      </el-form-item>
      <el-form-item label="时间" prop="timeRange">
        <el-date-picker
          v-model="timeRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 240px"
        />
      </el-form-item>
      <template #extra-buttons>
        <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
      </template>
    </SearchForm>

    <!-- 操作栏 -->
    <div class="action-bar">
      <div class="action-left">
        <el-button type="primary" :icon="Plus" @click="$router.push('/lecture/create')">创建讲座</el-button>
        <el-button
          type="warning"
          :icon="Upload"
          :disabled="selectedRows.length === 0"
          @click="handleBatchPublish"
        >
          批量发布
        </el-button>
        <el-button
          type="danger"
          :icon="Delete"
          :disabled="selectedRows.length === 0"
          @click="handleBatchCancel"
        >
          批量取消
        </el-button>
      </div>
      <div class="action-right">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button value="table">列表</el-radio-button>
          <el-radio-button value="calendar">日历</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-area">
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="title" label="讲座标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/lecture/detail/${row.id}`)">
              {{ row.title }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="speaker" label="主讲人" width="100" align="center" />
        <el-table-column prop="startTime" label="开始时间" width="170" align="center" />
        <el-table-column prop="location" label="地点" width="150" show-overflow-tooltip />
        <el-table-column label="报名/容量" width="100" align="center">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.enrolledCount >= row.capacity }">
              {{ row.enrolledCount }}/{{ row.capacity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLectureStatusType(row.status)" size="small">
              {{ formatLectureStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="$router.push(`/lecture/edit/${row.id}`)">
              编辑
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              type="success"
              link
              size="small"
              @click="handlePublish(row)"
            >
              发布
            </el-button>
            <el-button
              v-if="row.status === 2 || row.status === 3"
              type="warning"
              link
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        v-model:page="queryParams.page"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Plus, Delete, Upload, Download } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { formatLectureStatus, getLectureStatusType } from '@/utils/format'
import { getLectureList, publishLecture, cancelLecture, deleteLecture, batchPublishLectures, batchCancelLectures } from '@/api/lecture'
import type { Lecture, LectureQueryParams } from '@/types/lecture'
import { useTable } from '@/composables/useTable'

const categories = ['科技', '计算机', '人文', '创业', '教育', '其他']
const viewMode = ref('table')
const timeRange = ref<string[]>([])
const selectedRows = ref<Lecture[]>([])

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<Lecture, LectureQueryParams>({
  apiFn: getLectureList,
  defaultParams: { keyword: '', category: '', status: undefined, page: 1, pageSize: 10 },
})

function handleSelectionChange(rows: Lecture[]) {
  selectedRows.value = rows
}

async function handlePublish(row: Lecture) {
  try {
    await ElMessageBox.confirm('确定要发布该讲座吗？', '提示', { type: 'warning' })
    await publishLecture(row.id)
    ElMessage.success('发布成功')
    loadData()
  } catch {}
}

async function handleCancel(row: Lecture) {
  try {
    await ElMessageBox.confirm('确定要取消该讲座吗？', '提示', { type: 'warning' })
    await cancelLecture(row.id)
    ElMessage.success('已取消')
    loadData()
  } catch {}
}

async function handleDelete(row: Lecture) {
  try {
    await ElMessageBox.confirm('确定要删除该讲座吗？此操作不可恢复。', '警告', { type: 'error' })
    await deleteLecture(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

async function handleBatchPublish() {
  try {
    await ElMessageBox.confirm(`确定要批量发布 ${selectedRows.value.length} 个讲座吗？`, '提示', { type: 'warning' })
    await batchPublishLectures(selectedRows.value.map((r) => r.id))
    ElMessage.success('批量发布成功')
    loadData()
  } catch {}
}

async function handleBatchCancel() {
  try {
    await ElMessageBox.confirm(`确定要批量取消 ${selectedRows.value.length} 个讲座吗？`, '提示', { type: 'warning' })
    await batchCancelLectures(selectedRows.value.map((r) => r.id))
    ElMessage.success('批量取消成功')
    loadData()
  } catch {}
}

function handleExport() {
  ElMessage.info('导出功能开发中...')
}
</script>

<style scoped lang="scss">
.lecture-list {
  .action-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $module-gap;
  }

  .action-left {
    display: flex;
    gap: 8px;
  }

  .text-danger {
    color: $danger-color;
    font-weight: 600;
  }
}
</style>
