import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo, UserStatistics } from '@/types'
import { getToken, setToken, clearAuth, getUserCache, setUserCache } from '@/utils/auth'
import { login as loginApi, logout as logoutApi } from '@/api/auth'
import { getUserStatistics } from '@/api/statistics'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref<UserInfo | null>(getUserCache())
  const statistics = ref<UserStatistics>({
    enrolledCount: 0,
    checkedCount: 0,
    reviewedCount: 0,
    collectedCount: 0
  })

  const isLoggedIn = computed(() => !!token.value)

  /** 检查登录状态 */
  function checkLogin() {
    const t = getToken()
    if (t) {
      token.value = t
      userInfo.value = getUserCache()
    }
  }

  /** 登录 */
  async function login(username: string, password: string) {
    const res = await loginApi({ username, password })
    token.value = res.data.token
    userInfo.value = res.data.userInfo
    setToken(res.data.token)
    setUserCache(res.data.userInfo)
    return res.data
  }

  /** 退出登录 */
  async function logout() {
    try {
      await logoutApi()
    } catch {
      // 忽略退出登录错误
    }
    token.value = ''
    userInfo.value = null
    clearAuth()
  }

  /** 获取用户统计 */
  async function fetchStatistics() {
    try {
      const res = await getUserStatistics()
      statistics.value = res.data
    } catch {
      // 忽略错误
    }
  }

  return {
    token,
    userInfo,
    statistics,
    isLoggedIn,
    checkLogin,
    login,
    logout,
    fetchStatistics
  }
})
