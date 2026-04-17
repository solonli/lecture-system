import { post, del, get } from './request'
import type { Collection, Lecture, PageParams, PageResult } from '@/types'

/** 收藏讲座 */
export function collectLecture(lectureId: number) {
  return post<Collection>(`/collections/${lectureId}`, undefined, { showLoading: true })
}

/** 取消收藏 */
export function uncollectLecture(lectureId: number) {
  return del(`/collections/${lectureId}`, undefined, { showLoading: true })
}

/** 获取我的收藏列表 */
export function getMyCollections(params: PageParams) {
  return get<PageResult<Collection>>('/collections/my', params)
}

/** 检查是否已收藏 */
export function checkCollected(lectureId: number) {
  return get<{ collected: boolean }>(`/collections/check/${lectureId}`)
}
