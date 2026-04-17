import { get } from './request'
import type { Enrollment, PageParams, PageResult } from '@/types'

/** 获取讲座报名名单 */
export function getEnrollmentList(lectureId: number, params: PageParams & { keyword?: string }) {
  return get<PageResult<Enrollment>>('/teacher/enrollments', { lectureId, ...params })
}

/** 导出报名名单 */
export function exportEnrollments(lectureId: number) {
  return get<Blob>(`/teacher/enrollments/export`, { lectureId })
}
