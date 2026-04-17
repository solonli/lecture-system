import { post } from './request'
import type { LoginParams, LoginResult } from '@/types'

/** 用户名密码登录 */
export function login(data: LoginParams) {
  return post<LoginResult>('/auth/login', data, { showLoading: true })
}

/** 微信登录 */
export function wxLogin(code: string) {
  return post<LoginResult>('/auth/wx-login', { code }, { showLoading: true })
}

/** 退出登录 */
export function logout() {
  return post('/auth/logout')
}

/** 修改密码 */
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return post('/auth/change-password', data, { showLoading: true })
}
