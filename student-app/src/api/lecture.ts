import { get } from './request'
import type { Lecture, PageParams, PageResult, SearchParams } from '@/types'

/** 获取讲座列表 */
export function getLectureList(params: PageParams & { categoryId?: string; status?: string }) {
  return get<PageResult<Lecture>>('/lectures', params)
}

/** 获取讲座详情 */
export function getLectureDetail(id: number) {
  return get<Lecture>(`/lectures/${id}`, undefined, { showLoading: true })
}

/** 搜索讲座 */
export function searchLectures(params: SearchParams) {
  return get<PageResult<Lecture>>('/lectures/search', params)
}

/** 获取推荐讲座 */
export function getRecommendLectures(params: PageParams) {
  return get<PageResult<Lecture>>('/lectures/recommend', params)
}

/** 获取最新讲座 */
export function getLatestLectures(params: PageParams) {
  return get<PageResult<Lecture>>('/lectures/latest', params)
}
