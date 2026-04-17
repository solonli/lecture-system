import { get, post } from './request'
import type { Notification, PageParams, PageResult } from '@/types'

/** 获取通知列表 */
export function getNotifications(params: PageParams & { type?: string }) {
  return get<PageResult<Notification>>('/notifications', params)
}

/** 标记通知已读 */
export function markNotificationRead(id: number) {
  return post(`/notifications/${id}/read`)
}

/** 全部标记已读 */
export function markAllNotificationsRead() {
  return post('/notifications/read-all')
}

/** 获取未读数量 */
export function getUnreadCount() {
  return get<{ count: number }>('/notifications/unread-count')
}
