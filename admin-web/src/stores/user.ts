import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo as getUserInfoApi, refreshToken as refreshTokenApi } from '@/api/auth'
import { setToken, removeToken, setRefreshToken, getRefreshToken } from '@/utils/auth'
import type { LoginParams, UserInfo } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref<string>('')
  const refreshTokenValue = ref<string>('')
  const userInfo = ref<UserInfo | null>(null)
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])

  // Getters
  const isLoggedIn = computed(() => !!token.value)

  const hasRole = computed(() => {
    return (role: string) => roles.value.includes(role)
  })

  const hasPermission = computed(() => {
    return (permission: string) => permissions.value.includes(permission)
  })

  const isAdmin = computed(() => roles.value.includes('admin'))

  // Actions
  async function login(loginData: LoginParams) {
    const res = await loginApi(loginData)
    token.value = res.data.token
    refreshTokenValue.value = res.data.refreshToken
    setToken(res.data.token)
    setRefreshToken(res.data.refreshToken)
    return res
  }

  async function getUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = res.data
    roles.value = res.data.roles || []
    permissions.value = res.data.permissions || []
    return res.data
  }

  async function logout() {
    try {
      await logoutApi()
    } catch {
      // 忽略登出接口错误
    } finally {
      token.value = ''
      refreshTokenValue.value = ''
      userInfo.value = null
      roles.value = []
      permissions.value = []
      removeToken()
    }
  }

  async function refreshTokenAction() {
    const rt = getRefreshToken()
    if (!rt) {
      await logout()
      return
    }
    try {
      const res = await refreshTokenApi(rt)
      token.value = res.data.token
      refreshTokenValue.value = res.data.refreshToken
      setToken(res.data.token)
      setRefreshToken(res.data.refreshToken)
    } catch {
      await logout()
    }
  }

  function resetState() {
    token.value = ''
    refreshTokenValue.value = ''
    userInfo.value = null
    roles.value = []
    permissions.value = []
    removeToken()
  }

  return {
    token,
    refreshTokenValue,
    userInfo,
    roles,
    permissions,
    isLoggedIn,
    hasRole,
    hasPermission,
    isAdmin,
    login,
    getUserInfo,
    logout,
    refreshTokenAction,
    resetState,
  }
})
