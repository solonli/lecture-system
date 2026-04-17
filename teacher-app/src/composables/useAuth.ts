import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { isLoggedIn } from '@/utils/auth'

/**
 * 认证相关组合式函数
 */
export function useAuth() {
  const userStore = useUserStore()

  const isLoggedIn = computed(() => !!userStore.token && !!userStore.userInfo)
  const userInfo = computed(() => userStore.userInfo)

  /** 检查登录状态，未登录则跳转登录页 */
  function requireAuth(): boolean {
    if (!isLoggedIn.value) {
      uni.navigateTo({ url: '/pages/login/index' })
      return false
    }
    return true
  }

  /** 登录 */
  async function login(username: string, password: string) {
    return userStore.login(username, password)
  }

  /** 退出登录 */
  function logout() {
    userStore.logout()
  }

  return {
    isLoggedIn,
    userInfo,
    requireAuth,
    login,
    logout
  }
}
