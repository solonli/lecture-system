<template>
  <div class="expert-list">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="姓名/单位" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="研究领域" prop="researchField">
        <el-select v-model="queryParams.researchField" placeholder="全部领域" clearable style="width: 150px">
          <el-option v-for="item in fields" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
      </el-form-item>
      <template #extra-buttons>
        <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
        <el-button type="warning" :icon="Upload" @click="handleImport">导入</el-button>
      </template>
    </SearchForm>

    <div class="action-bar">
      <el-button type="primary" :icon="Plus" @click="$router.push('/expert/create')">添加专家</el-button>
    </div>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column label="头像" width="80" align="center">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar">
              {{ row.name?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="title" label="职称" width="120" />
        <el-table-column prop="researchField" label="研究领域" width="150" />
        <el-table-column prop="organization" label="单位" width="180" show-overflow-tooltip />
        <el-table-column prop="lectureCount" label="讲座数" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="$router.push(`/expert/detail/${row.id}`)">查看</el-button>
            <el-button type="primary" link size="small" @click="$router.push(`/expert/edit/${row.id}`)">编辑</el-button>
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
import { ref } from 'vue'
import { Plus, Download, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getExpertList, deleteExpert } from '@/api/expert'
import type { Expert, ExpertQueryParams } from '@/types/expert'
import { useTable } from '@/composables/useTable'

const fields = ['人工智能', '大数据', '机器学习', '区块链', '物联网', '云计算', '网络安全', '其他']

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<Expert, ExpertQueryParams>({
  apiFn: getExpertList,
  defaultParams: { keyword: '', researchField: '', status: undefined, page: 1, pageSize: 10 },
})

async function handleDelete(row: Expert) {
  try {
    await ElMessageBox.confirm('确定要删除该专家吗？', '警告', { type: 'error' })
    await deleteExpert(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

function handleExport() {
  ElMessage.info('导出功能开发中...')
}

function handleImport() {
  ElMessage.info('导入功能开发中...')
}
</script>

<style scoped lang="scss">
.expert-list {
  .action-bar {
    margin-bottom: $module-gap;
  }
}
</style>
