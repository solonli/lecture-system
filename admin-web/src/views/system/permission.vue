<template>
  <div class="system-permission">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="flex-between">
              <span class="card-header-title">角色列表</span>
              <el-button type="primary" size="small" :icon="Plus" @click="handleCreateRole">创建角色</el-button>
            </div>
          </template>
          <el-table :data="roleList" stripe highlight-current-row @current-change="handleRoleSelect">
            <el-table-column prop="name" label="角色名称" width="120" />
            <el-table-column prop="code" label="角色编码" width="120" />
            <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditRole(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteRole(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span class="card-header-title">权限配置 - {{ currentRole?.name || '请选择角色' }}</span>
          </template>
          <div v-if="currentRole">
            <el-tree
              ref="treeRef"
              :data="permissionTree"
              show-checkbox
              node-key="id"
              :default-checked-keys="currentRole.permissions"
              :props="{ label: 'label', children: 'children' }"
              default-expand-all
            />
            <div class="permission-actions">
              <el-button type="primary" @click="handleSavePermissions">保存权限</el-button>
            </div>
          </div>
          <el-empty v-else description="请先选择左侧的角色" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, createRole, updateRole, deleteRole } from '@/api/user'
import type { Role } from '@/types/user'

const roleList = ref<Role[]>([])
const currentRole = ref<Role | null>(null)
const treeRef = ref()

const permissionTree = [
  {
    id: 'lecture', label: '讲座管理',
    children: [
      { id: 'lecture:view', label: '查看讲座' },
      { id: 'lecture:create', label: '创建讲座' },
      { id: 'lecture:edit', label: '编辑讲座' },
      { id: 'lecture:delete', label: '删除讲座' },
      { id: 'lecture:publish', label: '发布讲座' },
    ],
  },
  {
    id: 'expert', label: '专家管理',
    children: [
      { id: 'expert:view', label: '查看专家' },
      { id: 'expert:create', label: '创建专家' },
      { id: 'expert:edit', label: '编辑专家' },
      { id: 'expert:delete', label: '删除专家' },
    ],
  },
  {
    id: 'enrollment', label: '报名管理',
    children: [
      { id: 'enrollment:view', label: '查看报名' },
      { id: 'enrollment:audit', label: '审核报名' },
      { id: 'enrollment:export', label: '导出名单' },
    ],
  },
  {
    id: 'user', label: '用户管理',
    children: [
      { id: 'user:view', label: '查看用户' },
      { id: 'user:create', label: '创建用户' },
      { id: 'user:edit', label: '编辑用户' },
      { id: 'user:delete', label: '删除用户' },
      { id: 'user:role', label: '分配角色' },
    ],
  },
  {
    id: 'statistics', label: '数据统计',
    children: [
      { id: 'statistics:view', label: '查看统计' },
      { id: 'statistics:export', label: '导出数据' },
    ],
  },
  {
    id: 'system', label: '系统设置',
    children: [
      { id: 'system:settings', label: '全局设置' },
      { id: 'system:permission', label: '权限管理' },
    ],
  },
]

async function loadRoles() {
  try {
    const res = await getRoleList()
    roleList.value = res.data
  } catch {}
}

function handleRoleSelect(row: Role | null) {
  currentRole.value = row
}

function handleCreateRole() {
  ElMessage.info('创建角色功能开发中...')
}

function handleEditRole(row: Role) {
  ElMessage.info('编辑角色功能开发中...')
}

async function handleDeleteRole(row: Role) {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '警告', { type: 'error' })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    if (currentRole.value?.id === row.id) currentRole.value = null
    loadRoles()
  } catch {}
}

async function handleSavePermissions() {
  if (!currentRole.value) return
  const checkedKeys = treeRef.value?.getCheckedKeys() || []
  try {
    await updateRole(currentRole.value.id, { permissions: checkedKeys })
    ElMessage.success('权限保存成功')
  } catch {}
}

onMounted(() => loadRoles())
</script>

<style scoped lang="scss">
.system-permission {
  .card-header-title {
    font-size: $font-size-base;
    font-weight: 600;
    color: $title-color;
  }

  .permission-actions {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid $border-color;
    text-align: right;
  }
}
</style>
