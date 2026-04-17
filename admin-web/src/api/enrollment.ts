import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types/api'
import type { Enrollment, EnrollmentQueryParams } from '@/types/common'

/** 获取报名列表 */
export function getEnrollmentList(params: EnrollmentQueryParams): Promise<ApiResponse<PageResult<Enrollment>>> {
  return get('/enrollments', params)
}

/** 审核报名 - 通过 */
export function approveEnrollment(id: number): Promise<ApiResponse<void>> {
  return post(`/enrollments/${id}/approve`)
}

/** 审核报名 - 拒绝 */
export function rejectEnrollment(id: number, reason: string): Promise<ApiResponse<void>> {
  return post(`/enrollments/${id}/reject`, { reason })
}

/** 批量审核通过 */
export function batchApproveEnrollments(ids: number[]): Promise<ApiResponse<void>> {
  return post('/enrollments/batch-approve', { ids })
}

/** 批量审核拒绝 */
export function batchRejectEnrollments(ids: number[], reason: string): Promise<ApiResponse<void>> {
  return post('/enrollments/batch-reject', { ids, reason })
}

/** 导出报名名单 */
export function exportEnrollments(params: EnrollmentQueryParams): Promise<Blob> {
  return get('/enrollments/export', params, { responseType: 'blob' }) as any
}

/** 添加到黑名单 */
export function addToBlacklist(userId: number, reason: string): Promise<ApiResponse<void>> {
  return post('/blacklist', { userId, reason })
}

/** 从黑名单移除 */
export function removeFromBlacklist(id: number): Promise<ApiResponse<void>> {
  return del(`/blacklist/${id}`)
}

/** 获取黑名单列表 */
export function getBlacklist(params: any): Promise<ApiResponse<PageResult<any>>> {
  return get('/blacklist', params)
}
