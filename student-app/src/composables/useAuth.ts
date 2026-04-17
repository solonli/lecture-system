import { ref, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { clearAuth } from '@/utils/auth'

export function useAuth() {
  const userStore = useUserStore()

  const isLoggedIn = computed(() => userStore.isLoggedIn)
  const userInfo = computed(() => userStore.userInfo)

  /** 需要登录的操作，未登录则跳转登录页 */
  function requireAuth(): boolean {
    if (!userStore.isLoggedIn) {
      uni.navigateTo({ url: '/pages/login/index' })
      return false
    }
    return true
  }

  /** 退出登录 */
  async function handleLogout() {
    await uni.showModal({
      title: '提示',
      content: '确定退出登录吗？'
    })
    await userStore.logout()
    uni.reLaunch({ url: '/pages/index/index' })
  }

  return {
    isLoggedIn,
    userInfo,
    requireAuth,
    handleLogout
  }
}
