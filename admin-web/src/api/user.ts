import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, PageResult, QueryParams } from '@/types/api'
import type { UserInfo, UserFormData, UserQueryParams, Role, OperationLog } from '@/types/user'

/** 获取用户列表 */
export function getUserList(params: UserQueryParams): Promise<ApiResponse<PageResult<UserInfo>>> {
  return get('/users', params)
}

/** 获取用户详情 */
export function getUserDetail(id: number): Promise<ApiResponse<UserInfo>> {
  return get(`/users/${id}`)
}

/** 创建用户 */
export function createUser(data: UserFormData): Promise<ApiResponse<void>> {
  return post('/users', data)
}

/** 更新用户 */
export function updateUser(id: number, data: UserFormData): Promise<ApiResponse<void>> {
  return put(`/users/${id}`, data)
}

/** 删除用户 */
export function deleteUser(id: number): Promise<ApiResponse<void>> {
  return del(`/users/${id}`)
}

/** 批量删除用户 */
export function batchDeleteUsers(ids: number[]): Promise<ApiResponse<void>> {
  return post('/users/batch-delete', { ids })
}

/** 导入用户 */
export function importUsers(file: File): Promise<ApiResponse<{ success: number; fail: number }>> {
  const formData = new FormData()
  formData.append('file', file)
  return post('/users/import', formData)
}

/** 导出用户 */
export function exportUsers(params: UserQueryParams): Promise<Blob> {
  return get('/users/export', params, { responseType: 'blob' }) as any
}

/** 获取角色列表 */
export function getRoleList(): Promise<ApiResponse<Role[]>> {
  return get('/roles')
}

/** 创建角色 */
export function createRole(data: Partial<Role>): Promise<ApiResponse<void>> {
  return post('/roles', data)
}

/** 更新角色 */
export function updateRole(id: number, data: Partial<Role>): Promise<ApiResponse<void>> {
  return put(`/roles/${id}`, data)
}

/** 删除角色 */
export function deleteRole(id: number): Promise<ApiResponse<void>> {
  return del(`/roles/${id}`)
}

/** 获取操作日志 */
export function getOperationLogs(params: QueryParams): Promise<ApiResponse<PageResult<OperationLog>>> {
  return get('/operation-logs', params)
}
