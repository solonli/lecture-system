<template>
  <div class="notification-list">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="通知标题" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width: 130px">
          <el-option label="系统通知" :value="0" />
          <el-option label="讲座通知" :value="1" />
          <el-option label="报名通知" :value="2" />
          <el-option label="提醒通知" :value="3" />
        </el-select>
      </el-form-item>
    </SearchForm>

    <div class="action-bar">
      <el-button type="primary" :icon="Plus" @click="handleSend">发送通知</el-button>
    </div>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="title" label="通知标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="target" label="发送对象" width="150" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">
              {{ row.status === 1 ? '已发送' : '待发送' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sendTime" label="发送时间" width="170" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination v-model:page="queryParams.page" v-model:page-size="queryParams.pageSize" :total="total" @change="loadData" />
    </div>

    <!-- 发送通知弹窗 -->
    <el-dialog v-model="sendDialogVisible" title="发送通知" width="600px">
      <el-form ref="sendFormRef" :model="sendForm" :rules="sendRules" label-width="80px">
        <el-form-item label="通知标题" prop="title">
          <el-input v-model="sendForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知类型" prop="type">
          <el-select v-model="sendForm.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="系统通知" :value="0" />
            <el-option label="讲座通知" :value="1" />
            <el-option label="报名通知" :value="2" />
            <el-option label="提醒通知" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="发送对象" prop="target">
          <el-select v-model="sendForm.target" placeholder="请选择发送对象" style="width: 100%">
            <el-option label="全部用户" value="all" />
            <el-option label="已报名用户" value="enrolled" />
            <el-option label="未报名用户" value="not_enrolled" />
          </el-select>
        </el-form-item>
        <el-form-item label="通知内容" prop="content">
          <el-input v-model="sendForm.content" type="textarea" :rows="6" placeholder="请输入通知内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSend">发送</el-button>
      </template>
    </el-dialog>

    <!-- 查看通知弹窗 -->
    <el-dialog v-model="viewDialogVisible" title="通知详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="标题">{{ currentNotification?.title }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ getTypeText(currentNotification?.type || 0) }}</el-descriptions-item>
        <el-descriptions-item label="发送对象">{{ currentNotification?.target }}</el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ currentNotification?.sendTime }}</el-descriptions-item>
        <el-descriptions-item label="内容">
          <div style="white-space: pre-wrap;">{{ currentNotification?.content }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getNotificationList, sendNotification, deleteNotification } from '@/api/notification'
import type { Notification } from '@/types/common'
import { useTable } from '@/composables/useTable'

const sendDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const currentNotification = ref<Notification | null>(null)
const sendFormRef = ref<FormInstance>()

const sendForm = reactive({ title: '', type: 0, target: 'all', content: '' })
const sendRules: FormRules = {
  title: [{ required: true, message: '请输入通知标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }],
}

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<Notification>({
  apiFn: getNotificationList,
  defaultParams: { keyword: '', type: undefined, page: 1, pageSize: 10 },
})

function getTypeText(type: number): string {
  const map: Record<number, string> = { 0: '系统通知', 1: '讲座通知', 2: '报名通知', 3: '提醒通知' }
  return map[type] || '未知'
}

function getTypeTag(type: number): string {
  const map: Record<number, string> = { 0: 'info', 1: 'primary', 2: 'success', 3: 'warning' }
  return map[type] || 'info'
}

function handleSend() {
  Object.assign(sendForm, { title: '', type: 0, target: 'all', content: '' })
  sendDialogVisible.value = true
}

async function submitSend() {
  if (!sendFormRef.value) return
  await sendFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await sendNotification(sendForm)
      ElMessage.success('通知已发送')
      sendDialogVisible.value = false
      loadData()
    } catch {}
  })
}

function handleView(row: Notification) {
  currentNotification.value = row
  viewDialogVisible.value = true
}

async function handleDelete(row: Notification) {
  try {
    await ElMessageBox.confirm('确定要删除该通知吗？', '警告', { type: 'error' })
    await deleteNotification(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}
</script>

<style scoped lang="scss">
.notification-list {
  .action-bar {
    margin-bottom: $module-gap;
  }
}
</style>
