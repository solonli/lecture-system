<template>
  <div class="review-list">
    <SearchForm :model-value="queryParams" @search="handleSearch" @reset="handleReset">
      <el-form-item label="讲座" prop="lectureId">
        <el-select v-model="queryParams.lectureId" placeholder="选择讲座" filterable clearable style="width: 250px">
          <el-option v-for="item in lectureOptions" :key="item.id" :label="item.title" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键词" prop="keyword">
        <el-input v-model="queryParams.keyword" placeholder="用户名/内容" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="评分" prop="rating">
        <el-select v-model="queryParams.rating" placeholder="全部评分" clearable style="width: 120px">
          <el-option v-for="i in 5" :key="i" :label="`${i}星`" :value="i" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
          <el-option label="待审核" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已隐藏" :value="2" />
        </el-select>
      </el-form-item>
    </SearchForm>

    <div class="table-area">
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="lectureTitle" label="讲座名称" width="180" show-overflow-tooltip />
        <el-table-column prop="userName" label="评价用户" width="120" />
        <el-table-column prop="rating" label="评分" width="140" align="center">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="评价时间" width="170" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'info' : 'warning'" size="small">
              {{ row.status === 1 ? '已发布' : row.status === 2 ? '已隐藏' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleReply(row)">回复</el-button>
            <el-button v-if="row.status === 0" type="success" link size="small" @click="handleShow(row)">发布</el-button>
            <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleHide(row)">隐藏</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination v-model:page="queryParams.page" v-model:page-size="queryParams.pageSize" :total="total" @change="loadData" />
    </div>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyDialogVisible" title="回复评价" width="500px">
      <div class="reply-original">
        <p><strong>{{ currentReview?.userName }}</strong> 的评价：</p>
        <p class="reply-content">{{ currentReview?.content }}</p>
      </div>
      <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" maxlength="500" show-word-limit />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import SearchForm from '@/components/SearchForm.vue'
import Pagination from '@/components/Pagination.vue'
import { getReviewList, replyReview, hideReview, showReview, deleteReview } from '@/api/review'
import { getLectureList } from '@/api/lecture'
import type { Review, ReviewQueryParams } from '@/types/common'
import type { Lecture } from '@/types/lecture'
import { useTable } from '@/composables/useTable'

const lectureOptions = ref<Lecture[]>([])
const replyDialogVisible = ref(false)
const replyContent = ref('')
const replying = ref(false)
const currentReview = ref<Review | null>(null)

const { loading, tableData, total, queryParams, loadData, handleSearch, handleReset } = useTable<Review, ReviewQueryParams>({
  apiFn: getReviewList,
  defaultParams: { lectureId: undefined, keyword: '', rating: undefined, status: undefined, page: 1, pageSize: 10 },
})

function handleReply(row: Review) {
  currentReview.value = row
  replyContent.value = row.reply || ''
  replyDialogVisible.value = true
}

async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await replyReview(currentReview.value!.id, replyContent.value)
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    loadData()
  } catch {} finally {
    replying.value = false
  }
}

async function handleShow(row: Review) {
  try {
    await showReview(row.id)
    ElMessage.success('已发布')
    loadData()
  } catch {}
}

async function handleHide(row: Review) {
  try {
    await hideReview(row.id)
    ElMessage.success('已隐藏')
    loadData()
  } catch {}
}

async function handleDelete(row: Review) {
  try {
    await ElMessageBox.confirm('确定要删除该评价吗？', '警告', { type: 'error' })
    await deleteReview(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

async function loadLectureOptions() {
  try {
    const res = await getLectureList({ page: 1, pageSize: 200 })
    lectureOptions.value = res.data.list
  } catch {}
}

loadLectureOptions()
</script>

<style scoped lang="scss">
.review-list {
  .reply-original {
    margin-bottom: 16px;
    padding: 12px;
    background: $bg-color;
    border-radius: $border-radius-md;
  }

  .reply-content {
    color: $text-color;
    margin-top: 4px;
  }
}
</style>
