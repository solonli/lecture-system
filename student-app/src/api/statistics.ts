import { get } from './request'
import type { UserStatistics, Certificate, PageParams, PageResult } from '@/types'

/** 获取用户统计 */
export function getUserStatistics() {
  return get<UserStatistics>('/statistics/user')
}

/** 获取我的证书列表 */
export function getMyCertificates(params: PageParams) {
  return get<PageResult<Certificate>>('/statistics/certificates', params)
}
