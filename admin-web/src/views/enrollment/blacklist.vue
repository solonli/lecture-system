<template>
  <div class="blacklist-page">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="姓名/学号" clearable style="width: 200px" />
      </el-form-item>
    </SearchForm>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="studentName" label="姓名" width="120" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="department" label="院系" width="150" />
        <el-table-column prop="reason" label="拉黑原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="拉黑时间" width="170" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleRemove(row)">移出黑名单</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination v-model:page="queryParams.page" v-model:page-size="queryParams.pageSize" :total="total" @change="loadData" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getBlacklist, removeFromBlacklist } from '@/api/enrollment'
import { useTable } from '@/composables/useTable'

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable({
  apiFn: getBlacklist,
  defaultParams: { keyword: '', page: 1, pageSize: 10 },
})

async function handleRemove(row: any) {
  try {
    await ElMessageBox.confirm('确定要将该用户移出黑名单吗？', '提示', { type: 'warning' })
    await removeFromBlacklist(row.id)
    ElMessage.success('已移出黑名单')
    loadData()
  } catch {}
}
</script>

<style scoped lang="scss">
.blacklist-page {
  // styles
}
</style>
