<template>
  <div class="enrollment-list">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="讲座" prop="lectureId">
        <el-select v-model="queryParams.lectureId" placeholder="选择讲座" filterable clearable style="width: 250px">
          <el-option v-for="item in lectureOptions" :key="item.id" :label="item.title" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="姓名/学号" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 130px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已取消" :value="3" />
          <el-option label="已签到" :value="4" />
        </el-select>
      </el-form-item>
      <template #extra-buttons>
        <el-button type="success" :icon="Download" @click="handleExport">导出名单</el-button>
      </template>
    </SearchForm>

    <div class="action-bar">
      <div>
        <el-button type="success" :icon="Select" :disabled="selectedRows.length === 0" @click="handleBatchApprove">
          批量通过
        </el-button>
        <el-button type="danger" :icon="CloseBold" :disabled="selectedRows.length === 0" @click="handleBatchReject">
          批量拒绝
        </el-button>
      </div>
    </div>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="department" label="院系" width="150" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="enrollTime" label="报名时间" width="170" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getEnrollmentStatusType(row.status)" size="small">
              {{ formatEnrollmentStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link size="small" @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" link size="small" @click="handleReject(row)">拒绝</el-button>
            </template>
            <el-button v-if="row.status === 1" type="primary" link size="small" @click="handleAddBlacklist(row)">
              加入黑名单
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination v-model:page="queryParams.page" v-model:page-size="queryParams.pageSize" :total="total" @change="loadData" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Select, CloseBold, Download } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getEnrollmentList, approveEnrollment, rejectEnrollment, batchApproveEnrollments, batchRejectEnrollments, addToBlacklist } from '@/api/enrollment'
import { getLectureList } from '@/api/lecture'
import { formatEnrollmentStatus, getEnrollmentStatusType } from '@/utils/format'
import type { Enrollment, EnrollmentQueryParams } from '@/types/common'
import type { Lecture } from '@/types/lecture'
import { useTable } from '@/composables/useTable'

const lectureOptions = ref<Lecture[]>([])
const selectedRows = ref<Enrollment[]>([])

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<Enrollment, EnrollmentQueryParams>({
  apiFn: getEnrollmentList,
  defaultParams: { lectureId: undefined, keyword: '', status: undefined, page: 1, pageSize: 10 },
})

function handleSelectionChange(rows: Enrollment[]) {
  selectedRows.value = rows
}

async function loadLectureOptions() {
  try {
    const res = await getLectureList({ page: 1, pageSize: 200, status: undefined })
    lectureOptions.value = res.data.list
  } catch {}
}

async function handleApprove(row: Enrollment) {
  try {
    await approveEnrollment(row.id)
    ElMessage.success('已通过')
    loadData()
  } catch {}
}

async function handleReject(row: Enrollment) {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝报名', { confirmButtonText: '确定', cancelButtonText: '取消', inputPlaceholder: '请输入拒绝原因' })
    await rejectEnrollment(row.id, value)
    ElMessage.success('已拒绝')
    loadData()
  } catch {}
}

async function handleBatchApprove() {
  try {
    await ElMessageBox.confirm(`确定批量通过 ${selectedRows.value.length} 条报名？`, '提示', { type: 'warning' })
    await batchApproveEnrollments(selectedRows.value.map((r) => r.id))
    ElMessage.success('批量通过成功')
    loadData()
  } catch {}
}

async function handleBatchReject() {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '批量拒绝', { confirmButtonText: '确定', cancelButtonText: '取消' })
    await batchRejectEnrollments(selectedRows.value.map((r) => r.id), value)
    ElMessage.success('批量拒绝成功')
    loadData()
  } catch {}
}

async function handleAddBlacklist(row: Enrollment) {
  try {
    const { value } = await ElMessageBox.prompt('请输入加入黑名单的原因', '加入黑名单', { confirmButtonText: '确定', cancelButtonText: '取消' })
    await addToBlacklist(row.userId, value)
    ElMessage.success('已加入黑名单')
  } catch {}
}

function handleExport() {
  ElMessage.info('导出功能开发中...')
}

loadLectureOptions()
</script>

<style scoped lang="scss">
.enrollment-list {
  .action-bar {
    margin-bottom: $module-gap;
  }
}
</style>
