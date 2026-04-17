<template>
  <div class="role-page">
    <div class="action-bar">
      <el-button type="primary" :icon="Plus" @click="handleCreate">创建角色</el-button>
    </div>

    <div class="table-area">
      <el-table v-loading="loading" :data="roleList" stripe border>
        <el-table-column prop="name" label="角色名称" width="150" />
        <el-table-column prop="code" label="角色编码" width="150" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 创建/编辑角色弹窗 -->
    <el-dialog v-model="dialogVisible" :title="currentRole?.id ? '编辑角色' : '创建角色'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入角色编码" :disabled="!!currentRole?.id" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="权限">
          <el-tree
            ref="treeRef"
            :data="permissionTree"
            show-checkbox
            node-key="id"
            :default-checked-keys="form.permissions"
            :props="{ label: 'label', children: 'children' }"
          />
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
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getRoleList, createRole, updateRole, deleteRole } from '@/api/user'
import type { Role } from '@/types/user'

const loading = ref(false)
const roleList = ref<Role[]>([])
const dialogVisible = ref(false)
const currentRole = ref<Role | null>(null)
const formRef = ref<FormInstance>()
const treeRef = ref()

const form = reactive({
  name: '',
  code: '',
  description: '',
  permissions: [] as string[],
  status: 1,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
}

const permissionTree = [
  {
    id: 'lecture',
    label: '讲座管理',
    children: [
      { id: 'lecture:view', label: '查看讲座' },
      { id: 'lecture:create', label: '创建讲座' },
      { id: 'lecture:edit', label: '编辑讲座' },
      { id: 'lecture:delete', label: '删除讲座' },
      { id: 'lecture:publish', label: '发布讲座' },
    ],
  },
  {
    id: 'expert',
    label: '专家管理',
    children: [
      { id: 'expert:view', label: '查看专家' },
      { id: 'expert:create', label: '创建专家' },
      { id: 'expert:edit', label: '编辑专家' },
      { id: 'expert:delete', label: '删除专家' },
    ],
  },
  {
    id: 'enrollment',
    label: '报名管理',
    children: [
      { id: 'enrollment:view', label: '查看报名' },
      { id: 'enrollment:audit', label: '审核报名' },
      { id: 'enrollment:export', label: '导出名单' },
    ],
  },
  {
    id: 'user',
    label: '用户管理',
    children: [
      { id: 'user:view', label: '查看用户' },
      { id: 'user:create', label: '创建用户' },
      { id: 'user:edit', label: '编辑用户' },
      { id: 'user:delete', label: '删除用户' },
      { id: 'user:role', label: '分配角色' },
    ],
  },
  {
    id: 'statistics',
    label: '数据统计',
    children: [
      { id: 'statistics:view', label: '查看统计' },
      { id: 'statistics:export', label: '导出数据' },
    ],
  },
]

async function loadRoles() {
  loading.value = true
  try {
    const res = await getRoleList()
    roleList.value = res.data
  } catch {} finally {
    loading.value = false
  }
}

function handleCreate() {
  currentRole.value = null
  Object.assign(form, { name: '', code: '', description: '', permissions: [], status: 1 })
  dialogVisible.value = true
}

function handleEdit(role: Role) {
  currentRole.value = role
  Object.assign(form, { name: role.name, code: role.code, description: role.description, permissions: role.permissions, status: role.status })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    const checkedKeys = treeRef.value?.getCheckedKeys() || []
    const data = { ...form, permissions: checkedKeys }
    try {
      if (currentRole.value?.id) {
        await updateRole(currentRole.value.id, data)
        ElMessage.success('修改成功')
      } else {
        await createRole(data)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadRoles()
    } catch {}
  })
}

async function handleDelete(role: Role) {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '警告', { type: 'error' })
    await deleteRole(role.id)
    ElMessage.success('删除成功')
    loadRoles()
  } catch {}
}

onMounted(() => loadRoles())
</script>

<style scoped lang="scss">
.role-page {
  .action-bar {
    margin-bottom: $module-gap;
  }
}
</style>
