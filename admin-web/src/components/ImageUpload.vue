<template>
  <div class="image-upload-container">
    <el-upload
      ref="uploadRef"
      :action="uploadUrl"
      :headers="uploadHeaders"
      :before-upload="handleBeforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-remove="handleRemove"
      :on-preview="handlePreview"
      :file-list="fileList"
      :limit="limit"
      :accept="acceptTypes"
      :list-type="listType"
      :disabled="disabled"
      :class="{ 'is-limit': fileList.length >= limit }"
    >
      <template v-if="listType === 'picture-card'">
        <el-icon><Plus /></el-icon>
      </template>
      <template v-else>
        <el-button type="primary" :icon="UploadFilled" :disabled="disabled">
          {{ btnText }}
        </el-button>
      </template>
      <template #tip>
        <div class="el-upload__tip" v-if="tip">{{ tip }}</div>
      </template>
    </el-upload>

    <!-- 图片预览弹窗 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="600px" append-to-body>
      <img :src="previewUrl" alt="预览" style="width: 100%;" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { Plus, UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'
import type { UploadFile, UploadRawFile } from 'element-plus'

const props = withDefaults(defineProps<{
  modelValue?: string[]
  uploadUrl?: string
  limit?: number
  maxSize?: number // MB
  disabled?: boolean
  listType?: 'picture-card' | 'picture' | 'text'
  tip?: string
  btnText?: string
}>(), {
  modelValue: () => [],
  uploadUrl: '/api/v1/upload/image',
  limit: 1,
  maxSize: 5,
  disabled: false,
  listType: 'picture-card',
  tip: '',
  btnText: '上传图片',
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string[]): void
  (e: 'success', response: any): void
}>()

const acceptTypes = '.jpg,.jpeg,.png,.gif,.webp'
const uploadRef = ref()
const fileList = ref<UploadFile[]>([])
const previewVisible = ref(false)
const previewUrl = ref('')

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`,
}))

// 初始化文件列表
watch(
  () => props.modelValue,
  (val) => {
    fileList.value = val.map((url, index) => ({
      name: `image-${index}`,
      url,
      uid: index,
    })) as UploadFile[]
  },
  { immediate: true }
)

function handleBeforeUpload(file: UploadRawFile) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (props.maxSize && file.size / 1024 / 1024 > props.maxSize) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

function handleSuccess(response: any) {
  if (response.code === 200) {
    const urls = [...props.modelValue, response.data.url]
    emit('update:modelValue', urls)
    emit('success', response.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function handleError() {
  ElMessage.error('上传失败')
}

function handleRemove(file: UploadFile) {
  const urls = props.modelValue.filter((url) => url !== file.url)
  emit('update:modelValue', urls)
}

function handlePreview(file: UploadFile) {
  previewUrl.value = file.url || ''
  previewVisible.value = true
}
</script>

<style scoped lang="scss">
.image-upload-container {
  :deep(.el-upload--picture-card) {
    width: 120px;
    height: 120px;
    border-radius: $border-radius-md;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  :deep(.el-upload-list--picture-card .el-upload-list__item) {
    width: 120px;
    height: 120px;
    border-radius: $border-radius-md;
  }

  &.is-limit {
    :deep(.el-upload--picture-card) {
      display: none;
    }
  }

  :deep(.el-upload__tip) {
    color: $secondary-text-color;
    font-size: $font-size-xs;
    margin-top: 4px;
  }
}
</style>
