import { post, del, get } from './request'
import type { Lecture } from '@/types'

/** 报名讲座 */
export function enrollLecture(lectureId: number) {
  return post<Lecture>(`/enrollments/${lectureId}`, undefined, { showLoading: true })
}

/** 取消报名 */
export function cancelEnrollment(lectureId: number) {
  return del(`/enrollments/${lectureId}`, undefined, { showLoading: true })
}

/** 获取签到二维码 */
export function getCheckinQrcode(lectureId: number) {
  return get<{ qrcode: string; expireAt: string }>(`/enrollments/${lectureId}/qrcode`, undefined, { showLoading: true })
}

/** 签到 */
export function checkin(lectureId: number, code: string) {
  return post(`/enrollments/${lectureId}/checkin`, { code }, { showLoading: true })
}

/** 获取我的报名列表 */
export function getMyEnrollments(params: { status?: string; page: number; pageSize: number }) {
  return get('/enrollments/my', params)
}
