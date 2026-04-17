import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { getToken } from '@/utils/auth'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

/** 静态路由 */
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true },
  },
  {
    path: '/redirect/:path(.*)',
    component: () => import('@/components/Layout.vue'),
    children: [
      {
        path: '',
        component: () => import('@/views/login/index.vue'),
        meta: { title: '重定向' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '404', hidden: true },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 }),
})

/** 白名单路由 */
const whiteList = ['/login']

/** 路由守卫 */
router.beforeEach(async (to, _from, next) => {
  NProgress.start()

  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 讲座管理系统` : '讲座管理系统'

  const token = getToken()

  if (token) {
    if (to.path === '/login') {
      // 已登录状态访问登录页，重定向到首页
      next({ path: '/' })
      NProgress.done()
    } else {
      const userStore = useUserStore()
      const permissionStore = usePermissionStore()

      if (userStore.roles.length > 0) {
        // 已获取用户信息，直接放行
        next()
      } else {
        try {
          // 获取用户信息
          const userInfo = await userStore.getUserInfo()
          const roles = userInfo.roles

          // 根据角色生成动态路由
          const accessRoutes = permissionStore.generateRoutes(roles)
          accessRoutes.forEach((route) => {
            router.addRoute(route)
          })

          // 添加 404 路由
          router.addRoute({
            path: '/:pathMatch(.*)*',
            name: 'NotFound',
            redirect: '/404',
            meta: { title: '404', hidden: true },
          })

          // 重新导航到目标路由
          next({ ...to, replace: true })
        } catch (error) {
          // 获取用户信息失败，清除 token 并跳转登录页
          userStore.resetState()
          next(`/login?redirect=${to.path}`)
          NProgress.done()
        }
      }
    }
  } else {
    // 未登录
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
