import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import type { LoginParams } from '@/types/user'

export function useAuth() {
  const route = useRoute()
  const router = useRouter()
  const userStore = useUserStore()

  const isLoggedIn = computed(() => userStore.isLoggedIn)
  const userInfo = computed(() => userStore.userInfo)
  const isAdmin = computed(() => userStore.isAdmin)

  async function handleLogin(loginData: LoginParams) {
    try {
      await userStore.login(loginData)
      ElMessage.success('登录成功')
      const redirect = (route.query.redirect as string) || '/'
      router.push(redirect)
    } catch (error: any) {
      ElMessage.error(error.message || '登录失败')
      throw error
    }
  }

  async function handleLogout() {
    try {
      await userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch (error: any) {
      ElMessage.error(error.message || '退出失败')
    }
  }

  function checkPermission(permission: string): boolean {
    return userStore.hasPermission(permission)
  }

  function checkRole(role: string): boolean {
    return userStore.hasRole(role)
  }

  return {
    isLoggedIn,
    userInfo,
    isAdmin,
    handleLogin,
    handleLogout,
    checkPermission,
    checkRole,
  }
}
