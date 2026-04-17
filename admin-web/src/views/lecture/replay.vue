<template>
  <div class="lecture-replay">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="讲座标题" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="状态" prop="hasReplay">
        <el-select v-model="queryParams.hasReplay" placeholder="全部状态" clearable style="width: 150px">
          <el-option label="已上传" :value="true" />
          <el-option label="未上传" :value="false" />
        </el-select>
      </el-form-item>
    </SearchForm>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="title" label="讲座标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/lecture/detail/${row.id}`)">
              {{ row.title }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="speaker" label="主讲人" width="120" />
        <el-table-column prop="startTime" label="讲座时间" width="170" />
        <el-table-column prop="location" label="地点" width="150" />
        <el-table-column label="回放状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.replayUrl" type="success">已上传</el-tag>
            <el-tag v-else type="info">未上传</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button
              v-if="!row.replayUrl"
              type="primary"
              link
              size="small"
              @click="handleUpload(row)"
            >
              上传回放
            </el-button>
            <el-button
              v-else
              type="success"
              link
              size="small"
              @click="handlePreview(row)"
            >
              预览
            </el-button>
            <el-button
              v-if="row.replayUrl"
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        v-model:page="queryParams.page"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        @change="loadData"
      />
    </div>

    <!-- 上传回放弹窗 -->
    <el-dialog v-model="uploadDialogVisible" title="上传回放视频" width="500px">
      <el-form label-width="80px">
        <el-form-item label="讲座">
          <span>{{ currentLecture?.title }}</span>
        </el-form-item>
        <el-form-item label="视频文件">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :before-upload="handleBeforeUpload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :show-file-list="false"
            accept="video/*"
            drag
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将视频文件拖到此处，或 <em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">支持 MP4、AVI、MOV 等格式，不超过 2GB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>

    <!-- 预览弹窗 -->
    <el-dialog v-model="previewDialogVisible" title="回放预览" width="800px" append-to-body>
      <video v-if="previewUrl" :src="previewUrl" controls style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getToken } from '@/utils/auth'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getLectureList, uploadReplay } from '@/api/lecture'
import type { Lecture } from '@/types/lecture'
import { useTable } from '@/composables/useTable'

const uploadDialogVisible = ref(false)
const previewDialogVisible = ref(false)
const currentLecture = ref<Lecture | null>(null)
const previewUrl = ref('')
const uploading = ref(false)

const uploadUrl = computed(() => '/api/v1/upload/video')
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<Lecture>({
  apiFn: getLectureList,
  defaultParams: { keyword: '', hasReplay: undefined, page: 1, pageSize: 10 },
})

function handleUpload(row: Lecture) {
  currentLecture.value = row
  uploadDialogVisible.value = true
}

function handleBeforeUpload(file: File) {
  const isVideo = file.type.startsWith('video/')
  if (!isVideo) {
    ElMessage.error('只能上传视频文件')
    return false
  }
  const maxSize = 2 * 1024 * 1024 * 1024 // 2GB
  if (file.size > maxSize) {
    ElMessage.error('视频大小不能超过 2GB')
    return false
  }
  uploading.value = true
  return true
}

async function handleUploadSuccess(response: any) {
  uploading.value = false
  if (response.code === 200) {
    try {
      await uploadReplay(currentLecture.value!.id, response.data.url as any)
      ElMessage.success('上传成功')
      uploadDialogVisible.value = false
      loadData()
    } catch {
      ElMessage.error('保存失败')
    }
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function handleUploadError() {
  uploading.value = false
  ElMessage.error('上传失败')
}

function handlePreview(row: Lecture) {
  previewUrl.value = row.replayUrl
  previewDialogVisible.value = true
}

async function handleDelete(row: Lecture) {
  try {
    await ElMessageBox.confirm('确定要删除该回放视频吗？', '提示', { type: 'warning' })
    await uploadReplay(row.id, '' as any)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}
</script>

<style scoped lang="scss">
.lecture-replay {
  :deep(.el-upload-dragger) {
    width: 100%;
  }
}
</style>
