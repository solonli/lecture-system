<template>
  <view class="page-comment-list">
    <!-- 评论列表 -->
    <scroll-view
      scroll-y
      class="page-comment-list__scroll"
      @scrolltolower="loadMore"
    >
      <view class="container">
        <view v-if="list.length > 0">
          <view v-for="comment in list" :key="comment.id" class="page-comment-list__item card">
            <view class="page-comment-list__header">
              <image
                class="page-comment-list__avatar"
                :src="comment.userAvatar || '/static/default-avatar.png'"
                mode="aspectFill"
              />
              <view class="page-comment-list__info">
                <text class="page-comment-list__name">{{ comment.userName }}</text>
                <text class="page-comment-list__time">{{ formatRelativeTime(comment.createTime) }}</text>
              </view>
            </view>
            <text class="page-comment-list__content">{{ comment.content }}</text>
            <view class="page-comment-list__actions">
              <text class="page-comment-list__action" @click="handleLike(comment)">
                {{ comment.isLiked ? '&#x2764;' : '&#x2661;' }} {{ comment.likeCount }}
              </text>
              <text class="page-comment-list__action" @click="handleReply(comment)">回复</text>
            </view>

            <!-- 回复列表 -->
            <view v-if="comment.replies && comment.replies.length > 0" class="page-comment-list__replies">
              <view v-for="reply in comment.replies" :key="reply.id" class="page-comment-list__reply">
                <text class="page-comment-list__reply-name">{{ reply.userName }}</text>
                <text v-if="reply.replyToName" class="page-comment-list__reply-to"> 回复 {{ reply.replyToName }}</text>
                <text class="page-comment-list__reply-content">{{ reply.content }}</text>
              </view>
            </view>
          </view>
        </view>
        <EmptyState v-else-if="!loading" text="暂无评论" />
        <LoadingMore :loading="loading" :finished="finished" />
      </view>
    </scroll-view>

    <!-- 底部输入框 -->
    <view class="page-comment-list__footer safe-bottom">
      <view class="page-comment-list__input-wrap">
        <input
          class="page-comment-list__input"
          type="text"
          :placeholder="replyPlaceholder"
          v-model="inputContent"
          :focus="inputFocus"
          confirm-type="send"
          @confirm="submitComment"
          @blur="inputFocus = false"
        />
        <view class="page-comment-list__send" @click="submitComment">
          <text class="page-comment-list__send-text">发送</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { Comment } from '@/types'
import { getCommentList, createComment, likeComment, unlikeComment } from '@/api/comment'
import { useAuth } from '@/composables/useAuth'
import { formatRelativeTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import LoadingMore from '@/components/LoadingMore.vue'

const lectureId = ref(0)
const list = ref<Comment[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const pageSize = 10

const inputContent = ref('')
const inputFocus = ref(false)
const replyTo = ref<Comment | null>(null)

const { requireAuth } = useAuth()

const replyPlaceholder = computed(() => {
  if (replyTo.value) {
    return `回复 ${replyTo.value.userName}...`
  }
  return '写评论...'
})

onLoad((options: any) => {
  if (options?.id) {
    lectureId.value = Number(options.id)
    loadData(true)
  }
})

async function loadData(isRefresh = false) {
  if (loading.value) return
  if (isRefresh) {
    page.value = 1
    finished.value = false
  }
  loading.value = true
  try {
    const res = await getCommentList(lectureId.value, { page: page.value, pageSize })
    const result = res.data
    if (isRefresh) {
      list.value = result.list
    } else {
      list.value = [...list.value, ...result.list]
    }
    if (list.value.length >= result.total) {
      finished.value = true
    } else {
      page.value++
    }
  } catch {
    if (isRefresh) list.value = []
  } finally {
    loading.value = false
  }
}

function loadMore() {
  if (!finished.value && !loading.value) {
    loadData()
  }
}

function handleReply(comment: Comment) {
  if (!requireAuth()) return
  replyTo.value = comment
  inputFocus.value = true
}

async function handleLike(comment: Comment) {
  if (!requireAuth()) return
  try {
    if (comment.isLiked) {
      await unlikeComment(comment.id)
      comment.isLiked = false
      comment.likeCount--
    } else {
      await likeComment(comment.id)
      comment.isLiked = true
      comment.likeCount++
    }
  } catch {
    // 错误已在request中处理
  }
}

async function submitComment() {
  if (!requireAuth()) return
  if (!inputContent.value.trim()) {
    uni.showToast({ title: '请输入评论内容', icon: 'none' })
    return
  }
  try {
    await createComment({
      lectureId: lectureId.value,
      content: inputContent.value,
      parentId: replyTo.value?.id
    })
    uni.showToast({ title: '评论成功', icon: 'success' })
    inputContent.value = ''
    replyTo.value = null
    loadData(true)
  } catch {
    // 错误已在request中处理
  }
}
</script>

<style lang="scss" scoped>
.page-comment-list {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: $bg-color;

  &__scroll {
    flex: 1;
    overflow: hidden;
  }

  &__item {
    margin-bottom: 0;
  }

  &__header {
    display: flex;
    flex-direction: row;
    align-items: center;
    margin-bottom: 16rpx;
  }

  &__avatar {
    width: 64rpx;
    height: 64rpx;
    border-radius: 50%;
    margin-right: 16rpx;
  }

  &__info {
    flex: 1;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 500;
    color: $title-color;
    display: block;
    margin-bottom: 4rpx;
  }

  &__time {
    font-size: 22rpx;
    color: $secondary-color;
  }

  &__content {
    font-size: 28rpx;
    color: $text-color;
    line-height: 1.6;
    margin-bottom: 16rpx;
    display: block;
  }

  &__actions {
    display: flex;
    flex-direction: row;
    gap: 32rpx;
    margin-bottom: 16rpx;
  }

  &__action {
    font-size: 24rpx;
    color: $secondary-color;
  }

  &__replies {
    background-color: #F5F5F5;
    border-radius: 12rpx;
    padding: 16rpx;
  }

  &__reply {
    margin-bottom: 12rpx;

    &:last-child {
      margin-bottom: 0;
    }
  }

  &__reply-name {
    font-size: 26rpx;
    color: $primary-color;
    font-weight: 500;
  }

  &__reply-to {
    font-size: 26rpx;
    color: $secondary-color;
  }

  &__reply-content {
    font-size: 26rpx;
    color: $text-color;
  }

  &__footer {
    background-color: #FFFFFF;
    border-top: 1rpx solid $border-color;
    padding: 16rpx 24rpx;
  }

  &__input-wrap {
    display: flex;
    flex-direction: row;
    align-items: center;
    gap: 16rpx;
  }

  &__input {
    flex: 1;
    height: 72rpx;
    background-color: #F5F5F5;
    border-radius: 36rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
  }

  &__send {
    padding: 12rpx 32rpx;
    background-color: $primary-color;
    border-radius: 36rpx;
    flex-shrink: 0;
  }

  &__send-text {
    font-size: 28rpx;
    color: #FFFFFF;
  }
}
</style>
