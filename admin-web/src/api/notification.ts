import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, PageResult, QueryParams } from '@/types/api'
import type { Notification, NotificationTemplate } from '@/types/common'

/** 获取通知列表 */
export function getNotificationList(params: QueryParams): Promise<ApiResponse<PageResult<Notification>>> {
  return get('/notifications', params)
}

/** 发送通知 */
export function sendNotification(data: Partial<Notification>): Promise<ApiResponse<void>> {
  return post('/notifications', data)
}

/** 删除通知 */
export function deleteNotification(id: number): Promise<ApiResponse<void>> {
  return del(`/notifications/${id}`)
}

/** 获取通知模板列表 */
export function getTemplateList(): Promise<ApiResponse<NotificationTemplate[]>> {
  return get('/notification-templates')
}

/** 创建通知模板 */
export function createTemplate(data: Partial<NotificationTemplate>): Promise<ApiResponse<void>> {
  return post('/notification-templates', data)
}

/** 更新通知模板 */
export function updateTemplate(id: number, data: Partial<NotificationTemplate>): Promise<ApiResponse<void>> {
  return put(`/notification-templates/${id}`, data)
}

/** 删除通知模板 */
export function deleteTemplate(id: number): Promise<ApiResponse<void>> {
  return del(`/notification-templates/${id}`)
}
