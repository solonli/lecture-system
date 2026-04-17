import { post } from './request'
import type { NotificationParams } from '@/types'

/** 发送通知 */
export function sendNotification(data: NotificationParams) {
  return post<void>('/teacher/notifications/send', data, { showLoading: true })
}
