import { post, get } from './request'
import type { Review, PageParams, PageResult } from '@/types'

/** 创建评价 */
export function createReview(data: { lectureId: number; rating: number; content: string; isAnonymous: boolean }) {
  return post<Review>('/reviews', data, { showLoading: true })
}

/** 获取讲座评价列表 */
export function getReviewList(lectureId: number, params: PageParams) {
  return get<PageResult<Review>>(`/reviews/lecture/${lectureId}`, params)
}

/** 获取我的评价 */
export function getMyReview(lectureId: number) {
  return get<Review>(`/reviews/my/${lectureId}`)
}
