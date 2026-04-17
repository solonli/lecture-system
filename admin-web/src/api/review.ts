import { get, post, del } from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types/api'
import type { Review, ReviewQueryParams } from '@/types/common'

/** 获取评价列表 */
export function getReviewList(params: ReviewQueryParams): Promise<ApiResponse<PageResult<Review>>> {
  return get('/reviews', params)
}

/** 获取评价详情 */
export function getReviewDetail(id: number): Promise<ApiResponse<Review>> {
  return get(`/reviews/${id}`)
}

/** 回复评价 */
export function replyReview(id: number, content: string): Promise<ApiResponse<void>> {
  return post(`/reviews/${id}/reply`, { content })
}

/** 隐藏评价 */
export function hideReview(id: number): Promise<ApiResponse<void>> {
  return post(`/reviews/${id}/hide`)
}

/** 显示评价 */
export function showReview(id: number): Promise<ApiResponse<void>> {
  return post(`/reviews/${id}/show`)
}

/** 删除评价 */
export function deleteReview(id: number): Promise<ApiResponse<void>> {
  return del(`/reviews/${id}`)
}
