const TOKEN_KEY = 'lecture_token'
const USER_KEY = 'lecture_user'

/** 获取Token */
export function getToken(): string {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

/** 设置Token */
export function setToken(token: string): void {
  uni.setStorageSync(TOKEN_KEY, token)
}

/** 移除Token */
export function removeToken(): void {
  uni.removeStorageSync(TOKEN_KEY)
}

/** 获取用户信息缓存 */
export function getUserCache(): any {
  try {
    const data = uni.getStorageSync(USER_KEY)
    return data ? JSON.parse(data) : null
  } catch {
    return null
  }
}

/** 设置用户信息缓存 */
export function setUserCache(user: any): void {
  uni.setStorageSync(USER_KEY, JSON.stringify(user))
}

/** 移除用户信息缓存 */
export function removeUserCache(): void {
  uni.removeStorageSync(USER_KEY)
}

/** 清除所有认证信息 */
export function clearAuth(): void {
  removeToken()
  removeUserCache()
}
