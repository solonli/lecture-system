const TOKEN_KEY = 'teacher_token'
const USER_KEY = 'teacher_user_info'

/**
 * 获取 Token
 */
export function getToken(): string {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

/**
 * 设置 Token
 */
export function setToken(token: string): void {
  uni.setStorageSync(TOKEN_KEY, token)
}

/**
 * 移除 Token
 */
export function removeToken(): void {
  uni.removeStorageSync(TOKEN_KEY)
}

/**
 * 获取用户信息
 */
export function getUserInfo<T = any>(): T | null {
  const info = uni.getStorageSync(USER_KEY)
  return info ? JSON.parse(info) : null
}

/**
 * 设置用户信息
 */
export function setUserInfo(info: object): void {
  uni.setStorageSync(USER_KEY, JSON.stringify(info))
}

/**
 * 移除用户信息
 */
export function removeUserInfo(): void {
  uni.removeStorageSync(USER_KEY)
}

/**
 * 清除所有认证信息
 */
export function clearAuth(): void {
  removeToken()
  removeUserInfo()
}

/**
 * 检查是否已登录
 */
export function isLoggedIn(): boolean {
  return !!getToken()
}
