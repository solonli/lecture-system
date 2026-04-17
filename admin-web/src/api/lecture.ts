import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types/api'
import type { Lecture, LectureQueryParams, LectureFormData, LectureCategory } from '@/types/lecture'

/** 获取讲座列表 */
export function getLectureList(params: LectureQueryParams): Promise<ApiResponse<PageResult<Lecture>>> {
  return get('/lectures', params)
}

/** 获取讲座详情 */
export function getLectureDetail(id: number): Promise<ApiResponse<Lecture>> {
  return get(`/lectures/${id}`)
}

/** 创建讲座 */
export function createLecture(data: LectureFormData): Promise<ApiResponse<void>> {
  return post('/lectures', data)
}

/** 更新讲座 */
export function updateLecture(id: number, data: LectureFormData): Promise<ApiResponse<void>> {
  return put(`/lectures/${id}`, data)
}

/** 删除讲座 */
export function deleteLecture(id: number): Promise<ApiResponse<void>> {
  return del(`/lectures/${id}`)
}

/** 发布讲座 */
export function publishLecture(id: number): Promise<ApiResponse<void>> {
  return post(`/lectures/${id}/publish`)
}

/** 取消讲座 */
export function cancelLecture(id: number): Promise<ApiResponse<void>> {
  return post(`/lectures/${id}/cancel`)
}

/** 批量发布讲座 */
export function batchPublishLectures(ids: number[]): Promise<ApiResponse<void>> {
  return post('/lectures/batch-publish', { ids })
}

/** 批量取消讲座 */
export function batchCancelLectures(ids: number[]): Promise<ApiResponse<void>> {
  return post('/lectures/batch-cancel', { ids })
}

/** 获取讲座分类列表 */
export function getCategoryList(): Promise<ApiResponse<LectureCategory[]>> {
  return get('/lecture-categories')
}

/** 获取日历数据 */
export function getCalendarData(year: number, month: number): Promise<ApiResponse<Lecture[]>> {
  return get('/lectures/calendar', { year, month })
}

/** 上传回放视频 */
export function uploadReplay(id: number, file: File): Promise<ApiResponse<void>> {
  const formData = new FormData()
  formData.append('file', file)
  return post(`/lectures/${id}/replay`, formData)
}
