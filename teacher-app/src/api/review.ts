import { get } from './request'
import type { Review, ReviewStats, PageParams, PageResult } from '@/types'

/** 获取讲座评价列表 */
export function getReviewList(lectureId: number, params: PageParams) {
  return get<PageResult<Review>>('/teacher/reviews', { lectureId, ...params })
}

/** 获取讲座评价统计 */
export function getReviewStats(lectureId: number) {
  return get<ReviewStats>(`/teacher/reviews/stats/${lectureId}`)
}
