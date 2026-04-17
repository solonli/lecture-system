<template>
  <div class="user-list">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="用户名/姓名/手机号" clearable style="width: 220px" />
      </el-form-item>
      <el-form-item label="角色" prop="role">
        <el-select v-model="queryParams.role" placeholder="全部角色" clearable style="width: 150px">
          <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <template #extra-buttons>
        <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
        <el-button type="warning" :icon="Upload" @click="handleImport">导入</el-button>
      </template>
    </SearchForm>

    <div class="action-bar">
      <div>
        <el-button type="primary" :icon="Plus" @click="handleCreate">创建用户</el-button>
        <el-button type="danger" :icon="Delete" :disabled="selectedRows.length === 0" @click="handleBatchDelete">
          批量删除
        </el-button>
      </div>
    </div>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="roles" label="角色" width="150">
          <template #default="{ row }">
            <el-tag v-for="role in row.roles" :key="role" size="small" class="tag-item">{{ role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="170" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="handleAssignRole(row)">分配角色</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination v-model:page="queryParams.page" v-model:page-size="queryParams.pageSize" :total="total" @change="loadData" />
    </div>

    <!-- 创建/编辑用户弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="roles">
          <el-checkbox-group v-model="form.roles">
            <el-checkbox v-for="item in roleOptions" :key="item.value" :value="item.value">{{ item.label }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色弹窗 -->
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="400px">
      <el-checkbox-group v-model="selectedRoles">
        <el-checkbox v-for="item in roleOptions" :key="item.value" :value="item.value">{{ item.label }}</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoleAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { Plus, Delete, Download, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getUserList, createUser, updateUser, deleteUser, batchDeleteUsers } from '@/api/user'
import type { UserInfo, UserFormData, UserQueryParams } from '@/types/user'
import { useTable } from '@/composables/useTable'

const roleOptions = [
  { label: '管理员', value: 'admin' },
  { label: '编辑', value: 'editor' },
  { label: '审核员', value: 'reviewer' },
  { label: '普通用户', value: 'user' },
]

const selectedRows = ref<UserInfo[]>([])
const dialogVisible = ref(false)
const roleDialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const currentUser = ref<UserInfo | null>(null)
const selectedRoles = ref<string[]>([])

const dialogTitle = computed(() => form.id ? '编辑用户' : '创建用户')

const form = reactive<UserFormData>({
  id: undefined,
  username: '',
  realName: '',
  password: '',
  email: '',
  phone: '',
  roles: [],
  status: 1,
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<UserInfo, UserQueryParams>({
  apiFn: getUserList,
  defaultParams: { keyword: '', role: '', status: undefined, page: 1, pageSize: 10 },
})

function handleSelectionChange(rows: UserInfo[]) {
  selectedRows.value = rows
}

function handleCreate() {
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row: UserInfo) {
  Object.assign(form, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    email: row.email,
    phone: row.phone,
    roles: [...row.roles],
    status: row.status,
  })
  dialogVisible.value = true
}

function resetForm() {
  Object.assign(form, { id: undefined, username: '', realName: '', password: '', email: '', phone: '', roles: [], status: 1 })
  formRef.value?.resetFields()
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) {
        await updateUser(form.id, form)
        ElMessage.success('修改成功')
      } else {
        await createUser(form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadData()
    } catch {} finally {
      submitting.value = false
    }
  })
}

async function handleDelete(row: UserInfo) {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '警告', { type: 'error' })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

async function handleBatchDelete() {
  try {
    await ElMessageBox.confirm(`确定要删除 ${selectedRows.value.length} 个用户吗？`, '警告', { type: 'error' })
    await batchDeleteUsers(selectedRows.value.map((r) => r.id))
    ElMessage.success('批量删除成功')
    loadData()
  } catch {}
}

async function handleStatusChange(row: UserInfo) {
  try {
    await updateUser(row.id, { ...row, password: undefined })
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch {
    row.status = row.status === 1 ? 0 : 1
  }
}

function handleAssignRole(row: UserInfo) {
  currentUser.value = row
  selectedRoles.value = [...row.roles]
  roleDialogVisible.value = true
}

async function submitRoleAssign() {
  if (!currentUser.value) return
  try {
    await updateUser(currentUser.value.id, { ...currentUser.value, roles: selectedRoles.value, password: undefined })
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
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
.user-list {
  .action-bar {
    margin-bottom: $module-gap;
  }

  .tag-item {
    margin-right: 4px;
    margin-bottom: 2px;
  }
}
</style>
