import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types/api'
import type { Expert, ExpertQueryParams, ExpertFormData } from '@/types/expert'

/** 获取专家列表 */
export function getExpertList(params: ExpertQueryParams): Promise<ApiResponse<PageResult<Expert>>> {
  return get('/experts', params)
}

/** 获取专家详情 */
export function getExpertDetail(id: number): Promise<ApiResponse<Expert>> {
  return get(`/experts/${id}`)
}

/** 创建专家 */
export function createExpert(data: ExpertFormData): Promise<ApiResponse<void>> {
  return post('/experts', data)
}

/** 更新专家 */
export function updateExpert(id: number, data: ExpertFormData): Promise<ApiResponse<void>> {
  return put(`/experts/${id}`, data)
}

/** 删除专家 */
export function deleteExpert(id: number): Promise<ApiResponse<void>> {
  return del(`/experts/${id}`)
}

/** 导出专家列表 */
export function exportExperts(params: ExpertQueryParams): Promise<Blob> {
  return get('/experts/export', params, { responseType: 'blob' }) as any
}

/** 导入专家 */
export function importExperts(file: File): Promise<ApiResponse<{ success: number; fail: number }>> {
  const formData = new FormData()
  formData.append('file', file)
  return post('/experts/import', formData)
}
