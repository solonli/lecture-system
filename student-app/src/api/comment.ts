import { post, get } from './request'
import type { Comment, PageParams, PageResult } from '@/types'

/** 获取评论列表 */
export function getCommentList(lectureId: number, params: PageParams) {
  return get<PageResult<Comment>>(`/comments/lecture/${lectureId}`, params)
}

/** 发表评论 */
export function createComment(data: { lectureId: number; content: string; parentId?: number }) {
  return post<Comment>('/comments', data, { showLoading: true })
}

/** 点赞评论 */
export function likeComment(commentId: number) {
  return post(`/comments/${commentId}/like`)
}

/** 取消点赞 */
export function unlikeComment(commentId: number) {
  return post(`/comments/${commentId}/unlike`)
}
