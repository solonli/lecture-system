<template>
  <div class="log-page">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="操作人" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="用户名" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="时间范围">
        <el-date-picker
          v-model="timeRange"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 360px"
        />
      </el-form-item>
    </SearchForm>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="operation" label="操作描述" width="200" show-overflow-tooltip />
        <el-table-column prop="method" label="请求方法" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getMethodType(row.method)" size="small">{{ row.method }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="url" label="请求URL" min-width="250" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="duration" label="耗时" width="100" align="center">
          <template #default="{ row }">
            <span :class="{ 'text-slow': row.duration > 1000 }">{{ row.duration }}ms</span>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="结果" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.result === 'success' ? 'success' : 'danger'" size="small">
              {{ row.result === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="170" />
      </el-table>

      <Pagination v-model:page="queryParams.page" v-model:page-size="queryParams.pageSize" :total="total" @change="loadData" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getOperationLogs } from '@/api/user'
import type { OperationLog } from '@/types/user'
import { useTable } from '@/composables/useTable'

const timeRange = ref<string[]>([])

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<OperationLog>({
  apiFn: getOperationLogs,
  defaultParams: { keyword: '', page: 1, pageSize: 10 },
})

function getMethodType(method: string): string {
  const map: Record<string, string> = { GET: '', POST: 'success', PUT: 'warning', DELETE: 'danger' }
  return map[method] || 'info'
}
</script>

<style scoped lang="scss">
.log-page {
  .text-slow {
    color: $danger-color;
    font-weight: 600;
  }
}
</style>
