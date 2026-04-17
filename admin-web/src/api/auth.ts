import { post, get } from '@/utils/request'
import type { LoginParams, LoginResult, UserInfo } from '@/types/user'
import type { ApiResponse } from '@/types/api'

/** 用户登录 */
export function login(data: LoginParams): Promise<ApiResponse<LoginResult>> {
  return post('/auth/login', data)
}

/** 用户登出 */
export function logout(): Promise<ApiResponse<void>> {
  return post('/auth/logout')
}

/** 获取当前用户信息 */
export function getUserInfo(): Promise<ApiResponse<UserInfo>> {
  return get('/auth/user-info')
}

/** 刷新 Token */
export function refreshToken(refreshToken: string): Promise<ApiResponse<LoginResult>> {
  return post('/auth/refresh-token', { refreshToken })
}

/** 修改密码 */
export function changePassword(data: { oldPassword: string; newPassword: string }): Promise<ApiResponse<void>> {
  return post('/auth/change-password', data)
}
