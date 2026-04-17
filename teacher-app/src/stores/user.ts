import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { UserInfo } from '@/types'
import { login as loginApi, getCurrentUser } from '@/api/auth'
import { getToken, setToken, setUserInfo, clearAuth, isLoggedIn } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<UserInfo | null>(null)
  const token = ref('')

  /** 检查登录状态 */
  function checkLogin() {
    const savedToken = getToken()
    if (savedToken) {
      token.value = savedToken
      // 从本地存储恢复用户信息
      const storedInfo = uni.getStorageSync('teacher_user_info')
      if (storedInfo) {
        userInfo.value = JSON.parse(storedInfo)
      }
    }
  }

  /** 登录 */
  async function login(username: string, password: string) {
    const res = await loginApi({ username, password })
    token.value = res.token
    userInfo.value = res.userInfo
    setToken(res.token)
    setUserInfo(res.userInfo)
    return res
  }

  /** 获取最新用户信息 */
  async function fetchUserInfo() {
    const res = await getCurrentUser()
    userInfo.value = res
    setUserInfo(res)
    return res
  }

  /** 退出登录 */
  function logout() {
    token.value = ''
    userInfo.value = null
    clearAuth()
    uni.reLaunch({ url: '/pages/login/index' })
  }

  /** 是否已登录 */
  const loggedIn = ref(isLoggedIn())

  return {
    userInfo,
    token,
    loggedIn,
    checkLogin,
    login,
    fetchUserInfo,
    logout
  }
})
