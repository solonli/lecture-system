<template>
  <div class="notification-template">
    <div class="action-bar">
      <el-button type="primary" :icon="Plus" @click="handleCreate">创建模板</el-button>
    </div>

    <div class="table-area">
      <el-table v-loading="loading" :data="templateList" stripe border>
        <el-table-column prop="name" label="模板名称" width="180" />
        <el-table-column prop="code" label="模板编码" width="150" />
        <el-table-column prop="title" label="通知标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="variables" label="变量" width="200">
          <template #default="{ row }">
            <el-tag v-for="v in row.variables" :key="v" size="small" class="tag-item">{{ v }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="currentTemplate?.id ? '编辑模板' : '创建模板'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="模板编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入模板编码" :disabled="!!currentTemplate?.id" />
        </el-form-item>
        <el-form-item label="通知类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="系统通知" :value="0" />
            <el-option label="讲座通知" :value="1" />
            <el-option label="报名通知" :value="2" />
            <el-option label="提醒通知" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="通知标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入通知内容，支持变量如 {{ lectureTitle }}" />
        </el-form-item>
        <el-form-item label="变量">
          <el-tag v-for="v in form.variables" :key="v" closable class="tag-item" @close="form.variables = form.variables.filter(x => x !== v)">{{ v }}</el-tag>
          <el-input v-if="varInputVisible" ref="varInputRef" v-model="varInputValue" size="small" style="width: 120px" @keyup.enter="handleVarConfirm" @blur="handleVarConfirm" />
          <el-button v-else size="small" :icon="Plus" @click="varInputVisible = true">添加变量</el-button>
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
import { getTemplateList, createTemplate, updateTemplate, deleteTemplate } from '@/api/notification'
import type { NotificationTemplate } from '@/types/common'

const loading = ref(false)
const templateList = ref<NotificationTemplate[]>([])
const dialogVisible = ref(false)
const currentTemplate = ref<NotificationTemplate | null>(null)
const formRef = ref<FormInstance>()
const varInputVisible = ref(false)
const varInputValue = ref('')
const varInputRef = ref()

const form = reactive({
  name: '',
  code: '',
  title: '',
  content: '',
  type: 0,
  variables: [] as string[],
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入模板编码', trigger: 'blur' }],
  title: [{ required: true, message: '请输入通知标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }],
}

function getTypeText(type: number): string {
  const map: Record<number, string> = { 0: '系统通知', 1: '讲座通知', 2: '报名通知', 3: '提醒通知' }
  return map[type] || '未知'
}

function getTypeTag(type: number): string {
  const map: Record<number, string> = { 0: 'info', 1: 'primary', 2: 'success', 3: 'warning' }
  return map[type] || 'info'
}

function handleVarConfirm() {
  if (varInputValue.value && !form.variables.includes(varInputValue.value)) {
    form.variables.push(varInputValue.value)
  }
  varInputVisible.value = false
  varInputValue.value = ''
}

function handleCreate() {
  currentTemplate.value = null
  Object.assign(form, { name: '', code: '', title: '', content: '', type: 0, variables: [] })
  dialogVisible.value = true
}

function handleEdit(row: NotificationTemplate) {
  currentTemplate.value = row
  Object.assign(form, { name: row.name, code: row.code, title: row.title, content: row.content, type: row.type, variables: [...row.variables] })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (currentTemplate.value?.id) {
        await updateTemplate(currentTemplate.value.id, form)
        ElMessage.success('修改成功')
      } else {
        await createTemplate(form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadTemplates()
    } catch {}
  })
}

async function handleDelete(row: NotificationTemplate) {
  try {
    await ElMessageBox.confirm('确定要删除该模板吗？', '警告', { type: 'error' })
    await deleteTemplate(row.id)
    ElMessage.success('删除成功')
    loadTemplates()
  } catch {}
}

async function loadTemplates() {
  loading.value = true
  try {
    const res = await getTemplateList()
    templateList.value = res.data
  } catch {} finally {
    loading.value = false
  }
}

onMounted(() => loadTemplates())
</script>

<style scoped lang="scss">
.notification-template {
  .action-bar {
    margin-bottom: $module-gap;
  }

  .tag-item {
    margin-right: 4px;
    margin-bottom: 4px;
  }
}
</style>
