import { get } from '@/utils/request'
import type { ApiResponse } from '@/types/api'
import type { StatisticsOverview } from '@/types/common'

/** 获取数据总览 */
export function getOverview(): Promise<ApiResponse<StatisticsOverview>> {
  return get('/statistics/overview')
}

/** 获取讲座统计 */
export function getLectureStatistics(params: any): Promise<ApiResponse<any>> {
  return get('/statistics/lecture', params)
}

/** 获取用户统计 */
export function getUserStatistics(params: any): Promise<ApiResponse<any>> {
  return get('/statistics/user', params)
}

/** 获取排行榜 */
export function getRanking(params: any): Promise<ApiResponse<any>> {
  return get('/statistics/ranking', params)
}
