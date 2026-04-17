import { get, post } from './request'
import type { Lecture, LectureStats, LectureOption, PageParams, PageResult } from '@/types'

/** 获取讲师的讲座列表 */
export function getMyLectures(params: PageParams) {
  return get<PageResult<Lecture>>('/teacher/lectures', params)
}

/** 获取讲师的讲座统计 */
export function getMyLectureStats() {
  return get<LectureStats>('/teacher/lectures/stats')
}

/** 获取讲座详情 */
export function getLectureDetail(id: number) {
  return get<Lecture>(`/teacher/lectures/${id}`)
}

/** 获取讲师的讲座选项列表（用于下拉选择） */
export function getMyLectureOptions() {
  return get<LectureOption[]>('/teacher/lectures/options')
}
