<template>
  <div class="file-upload-container">
    <el-upload
      ref="uploadRef"
      :action="uploadUrl"
      :headers="uploadHeaders"
      :before-upload="handleBeforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-progress="handleProgress"
      :on-remove="handleRemove"
      :file-list="fileList"
      :limit="limit"
      :accept="accept"
      :multiple="multiple"
      :drag="drag"
      :disabled="disabled"
      :show-file-list="showFileList"
    >
      <template v-if="drag">
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip" v-if="tip">{{ tip }}</div>
        </template>
      </template>
      <template v-else>
        <el-button :type="btnType" :icon="UploadFilled" :disabled="disabled">
          {{ btnText }}
        </el-button>
        <template #tip>
          <div class="el-upload__tip" v-if="tip">{{ tip }}</div>
        </template>
      </template>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'
import type { UploadFile, UploadRawFile } from 'element-plus'

const props = withDefaults(defineProps<{
  modelValue?: string[]
  uploadUrl?: string
  accept?: string
  limit?: number
  maxSize?: number // MB
  multiple?: boolean
  drag?: boolean
  disabled?: boolean
  showFileList?: boolean
  tip?: string
  btnText?: string
  btnType?: 'primary' | 'default' | 'success' | 'warning' | 'danger'
}>(), {
  modelValue: () => [],
  uploadUrl: '/api/v1/upload/file',
  accept: '',
  limit: 5,
  maxSize: 50,
  multiple: false,
  drag: false,
  disabled: false,
  showFileList: true,
  tip: '',
  btnText: '上传文件',
  btnType: 'primary',
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string[]): void
  (e: 'success', response: any): void
  (e: 'error', error: any): void
}>()

const uploadRef = ref()
const fileList = ref<UploadFile[]>([])

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`,
}))

function handleBeforeUpload(file: UploadRawFile) {
  // 检查文件大小
  if (props.maxSize && file.size / 1024 / 1024 > props.maxSize) {
    ElMessage.error(`文件大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

function handleSuccess(response: any, _file: UploadFile) {
  if (response.code === 200) {
    const urls = [...props.modelValue, response.data.url]
    emit('update:modelValue', urls)
    emit('success', response.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function handleError(error: any) {
  ElMessage.error('上传失败')
  emit('error', error)
}

function handleProgress(event: any) {
  // 上传进度
}

function handleRemove(file: UploadFile) {
  const urls = props.modelValue.filter((url) => url !== file.url)
  emit('update:modelValue', urls)
}
</script>

<style scoped lang="scss">
.file-upload-container {
  :deep(.el-upload-dragger) {
    border-radius: $border-radius-md;
  }

  :deep(.el-upload__tip) {
    color: $secondary-text-color;
    font-size: $font-size-xs;
    margin-top: 4px;
  }
}
</style>
