import { post } from './request'
import type { LoginParams, LoginResult, UserInfo } from '@/types'

/** 用户登录 */
export function login(data: LoginParams) {
  return post<LoginResult>('/auth/login', data, { showLoading: true })
}

/** 获取当前用户信息 */
export function getCurrentUser() {
  return post<UserInfo>('/auth/current-user')
}

/** 修改密码 */
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return post<void>('/auth/change-password', data, { showLoading: true })
}

/** 退出登录 */
export function logout() {
  return post<void>('/auth/logout')
}
