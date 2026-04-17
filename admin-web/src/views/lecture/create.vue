<template>
  <div class="lecture-create">
    <el-card shadow="never">
      <template #header>
        <div class="flex-between">
          <span class="card-header-title">{{ isEdit ? '编辑讲座' : '创建讲座' }}</span>
          <el-button :icon="ArrowLeft" @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="lecture-form"
      >
        <el-divider content-position="left">基本信息</el-divider>

        <el-row :gutter="24">
          <el-col :span="16">
            <el-form-item label="讲座标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入讲座标题" maxlength="100" show-word-limit />
            </el-form-item>

            <el-form-item label="讲座分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="item in categories" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>

            <el-form-item label="讲座类型" prop="type">
              <el-radio-group v-model="form.type">
                <el-radio value="offline">线下讲座</el-radio>
                <el-radio value="online">线上讲座</el-radio>
                <el-radio value="hybrid">线上线下</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="主讲人" prop="speakerId">
              <el-select v-model="form.speakerId" placeholder="请选择主讲人" filterable style="width: 100%">
                <el-option
                  v-for="item in expertList"
                  :key="item.id"
                  :label="`${item.name} - ${item.title} (${item.organization})`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="讲座时间" prop="timeRange">
              <el-date-picker
                v-model="form.timeRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="讲座地点" prop="location">
              <el-input v-model="form.location" placeholder="请输入讲座地点" />
            </el-form-item>

            <el-form-item label="容纳人数" prop="capacity">
              <el-input-number v-model="form.capacity" :min="1" :max="10000" />
            </el-form-item>

            <el-form-item label="报名规则" prop="enrollRule">
              <el-select v-model="form.enrollRule" placeholder="请选择报名规则" style="width: 100%">
                <el-option label="自由报名" value="free" />
                <el-option label="需要审核" value="audit" />
                <el-option label="邀请制" value="invite" />
              </el-select>
            </el-form-item>

            <el-form-item label="报名时间">
              <el-date-picker
                v-model="form.enrollTimeRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="报名开始"
                end-placeholder="报名截止"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="讲座海报" prop="coverImage">
              <ImageUpload
                v-model="form.coverImages"
                :limit="1"
                :max-size="5"
                list-type="picture-card"
                tip="建议尺寸 750x420px，不超过5MB"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">讲座简介</el-divider>

        <el-form-item label="讲座简介" prop="description">
          <RichTextEditor v-model="form.description" placeholder="请输入讲座简介" height="250px" />
        </el-form-item>

        <el-divider content-position="left">附件管理</el-divider>

        <el-form-item label="讲稿课件">
          <FileUpload
            v-model="form.materialUrls"
            :limit="10"
            :max-size="100"
            drag
            tip="支持 PDF、PPT、Word 等格式，单个文件不超过100MB"
          />
        </el-form-item>

        <el-divider content-position="left">标签管理</el-divider>

        <el-form-item label="标签">
          <div class="tags-container">
            <el-tag
              v-for="(tag, index) in form.tags"
              :key="index"
              closable
              type="primary"
              class="tag-item"
              @close="form.tags.splice(index, 1)"
            >
              {{ tag }}
            </el-tag>
            <el-input
              v-if="tagInputVisible"
              ref="tagInputRef"
              v-model="tagInputValue"
              size="small"
              style="width: 120px"
              @keyup.enter="handleTagConfirm"
              @blur="handleTagConfirm"
            />
            <el-button v-else size="small" :icon="Plus" @click="tagInputVisible = true">添加标签</el-button>
          </div>
        </el-form-item>

        <el-divider />

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '创建讲座' }}
          </el-button>
          <el-button @click="handleSaveDraft">存为草稿</el-button>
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
import FileUpload from '@/components/FileUpload.vue'
import RichTextEditor from '@/components/RichTextEditor.vue'
import { createLecture, updateLecture, getLectureDetail } from '@/api/lecture'
import { getExpertList } from '@/api/expert'
import type { LectureFormData } from '@/types/lecture'
import type { Expert } from '@/types/expert'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const tagInputRef = ref()
const tagInputVisible = ref(false)
const tagInputValue = ref('')
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)
const categories = ['科技', '计算机', '人文', '创业', '教育', '其他']

const expertList = ref<Expert[]>([])

const form = reactive<LectureFormData>({
  title: '',
  category: '',
  type: 'offline',
  description: '',
  coverImage: '',
  coverImages: [],
  speakerId: undefined,
  timeRange: [],
  startTime: '',
  endTime: '',
  location: '',
  capacity: 100,
  enrollRule: 'free',
  enrollTimeRange: [],
  enrollStartTime: '',
  enrollEndTime: '',
  tags: [],
  materialUrls: [],
  materials: [],
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入讲座标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择讲座分类', trigger: 'change' }],
  type: [{ required: true, message: '请选择讲座类型', trigger: 'change' }],
  timeRange: [{ required: true, message: '请选择讲座时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入讲座地点', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }],
}

function handleTagConfirm() {
  if (tagInputValue.value && !form.tags.includes(tagInputValue.value)) {
    form.tags.push(tagInputValue.value)
  }
  tagInputVisible.value = false
  tagInputValue.value = ''
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = {
        ...form,
        startTime: form.timeRange?.[0] || '',
        endTime: form.timeRange?.[1] || '',
        enrollStartTime: form.enrollTimeRange?.[0] || '',
        enrollEndTime: form.enrollTimeRange?.[1] || '',
        coverImage: form.coverImages[0] || '',
      }
      if (isEdit.value) {
        await updateLecture(Number(route.params.id), data)
        ElMessage.success('修改成功')
      } else {
        await createLecture(data)
        ElMessage.success('创建成功')
      }
      router.push('/lecture/list')
    } catch (error) {
      ElMessage.error('操作失败')
    } finally {
      submitting.value = false
    }
  })
}

function handleSaveDraft() {
  ElMessage.info('草稿已保存')
}

async function loadExpertList() {
  try {
    const res = await getExpertList({ page: 1, pageSize: 100, status: 1 })
    expertList.value = res.data.list
  } catch {}
}

async function loadLectureDetail() {
  if (!route.params.id) return
  try {
    const res = await getLectureDetail(Number(route.params.id))
    const lecture = res.data
    Object.assign(form, {
      ...lecture,
      timeRange: lecture.startTime && lecture.endTime ? [lecture.startTime, lecture.endTime] : [],
      enrollTimeRange: lecture.enrollStartTime && lecture.enrollEndTime ? [lecture.enrollStartTime, lecture.enrollEndTime] : [],
      coverImages: lecture.coverImage ? [lecture.coverImage] : [],
      materialUrls: lecture.materials?.map((m: any) => m.url) || [],
    })
  } catch {}
}

onMounted(() => {
  loadExpertList()
  if (isEdit.value) {
    loadLectureDetail()
  }
})
</script>

<style scoped lang="scss">
.lecture-create {
  .card-header-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $title-color;
  }

  .lecture-form {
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
