<template>
  <div class="expert-create">
    <el-card shadow="never">
      <template #header>
        <div class="flex-between">
          <span class="card-header-title">{{ isEdit ? '编辑专家' : '添加专家' }}</span>
          <el-button :icon="ArrowLeft" @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="expert-form">
        <el-row :gutter="24">
          <el-col :span="16">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="职称" prop="title">
              <el-input v-model="form.title" placeholder="请输入职称" />
            </el-form-item>
            <el-form-item label="研究领域" prop="researchField">
              <el-select v-model="form.researchField" placeholder="请选择研究领域" style="width: 100%">
                <el-option v-for="item in fields" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
            <el-form-item label="单位" prop="organization">
              <el-input v-model="form.organization" placeholder="请输入所在单位" />
            </el-form-item>
            <el-form-item label="院系/部门" prop="department">
              <el-input v-model="form.department" placeholder="请输入院系或部门" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="头像">
              <ImageUpload v-model="form.avatars" :limit="1" :max-size="2" list-type="picture-card" tip="建议尺寸 200x200px" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="个人简介" prop="bio">
          <el-input v-model="form.bio" type="textarea" :rows="4" placeholder="请输入个人简介" maxlength="500" show-word-limit />
        </el-form-item>

        <el-form-item label="主要成就">
          <div class="tags-container">
            <el-tag v-for="(item, index) in form.achievements" :key="index" closable class="tag-item" @close="form.achievements.splice(index, 1)">
              {{ item }}
            </el-tag>
            <el-input v-if="inputVisible" ref="inputRef" v-model="inputValue" size="small" style="width: 150px" @keyup.enter="handleConfirm" @blur="handleConfirm" />
            <el-button v-else size="small" :icon="Plus" @click="inputVisible = true">添加成就</el-button>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '添加专家' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { createExpert, updateExpert, getExpertDetail } from '@/api/expert'
import type { ExpertFormData } from '@/types/expert'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const inputRef = ref()
const inputVisible = ref(false)
const inputValue = ref('')
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)
const fields = ['人工智能', '大数据', '机器学习', '区块链', '物联网', '云计算', '网络安全', '其他']

const form = reactive<ExpertFormData>({
  name: '',
  avatar: '',
  avatars: [],
  title: '',
  researchField: '',
  organization: '',
  department: '',
  email: '',
  phone: '',
  bio: '',
  achievements: [],
  status: 1,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  title: [{ required: true, message: '请输入职称', trigger: 'blur' }],
  researchField: [{ required: true, message: '请选择研究领域', trigger: 'change' }],
  organization: [{ required: true, message: '请输入所在单位', trigger: 'blur' }],
}

function handleConfirm() {
  if (inputValue.value && !form.achievements.includes(inputValue.value)) {
    form.achievements.push(inputValue.value)
  }
  inputVisible.value = false
  inputValue.value = ''
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = { ...form, avatar: form.avatars[0] || '' }
      if (isEdit.value) {
        await updateExpert(Number(route.params.id), data)
        ElMessage.success('修改成功')
      } else {
        await createExpert(data)
        ElMessage.success('添加成功')
      }
      router.push('/expert/list')
    } catch {
      ElMessage.error('操作失败')
    } finally {
      submitting.value = false
    }
  })
}

async function loadDetail() {
  if (!route.params.id) return
  try {
    const res = await getExpertDetail(Number(route.params.id))
    Object.assign(form, { ...res.data, avatars: res.data.avatar ? [res.data.avatar] : [] })
  } catch {}
}

onMounted(() => {
  if (isEdit.value) loadDetail()
})
</script>

<style scoped lang="scss">
.expert-create {
  .card-header-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $title-color;
  }

  .expert-form {
    max-width: 900px;
  }

  .tags-container {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    align-items: center;
  }

  .tag-item {
    margin: 0;
  }
}
</style>
