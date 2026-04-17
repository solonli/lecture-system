import { get, post } from './request'
import type { SigninRecord, SigninStats, PageParams, PageResult } from '@/types'

/** 获取签到记录列表 */
export function getSigninList(lectureId: number, params: PageParams) {
  return get<PageResult<SigninRecord>>('/teacher/signins', { lectureId, ...params })
}

/** 获取签到统计 */
export function getSigninStats(lectureId: number) {
  return get<SigninStats>(`/teacher/signins/stats/${lectureId}`)
}

/** 生成签到码 */
export function generateSigninCode(lectureId: number) {
  return post<{ code: string; expireTime: string }>('/teacher/signins/generate-code', { lectureId }, { showLoading: true })
}

/** 手动签到 */
export function manualSignin(lectureId: number, userId: number) {
  return post<void>('/teacher/signins/manual', { lectureId, userId }, { showLoading: true })
}
