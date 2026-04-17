import { get } from './request'
import type { Expert, PageParams, PageResult } from '@/types'

/** 获取专家列表 */
export function getExpertList(params: PageParams & { keyword?: string }) {
  return get<PageResult<Expert>>('/experts', params)
}

/** 获取专家详情 */
export function getExpertDetail(id: number) {
  return get<Expert>(`/experts/${id}`, undefined, { showLoading: true })
}
