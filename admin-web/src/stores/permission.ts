import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from './user'

/** 动态路由配置 */
export const asyncRoutes: RouteRecordRaw[] = [
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/index.vue'),
    meta: { title: '仪表盘', icon: 'Odometer', affix: true },
  },
  {
    path: '/lecture',
    name: 'Lecture',
    redirect: '/lecture/list',
    meta: { title: '讲座管理', icon: 'Reading' },
    children: [
      {
        path: 'list',
        name: 'LectureList',
        component: () => import('@/views/lecture/list.vue'),
        meta: { title: '讲座列表', icon: 'List' },
      },
      {
        path: 'create',
        name: 'LectureCreate',
        component: () => import('@/views/lecture/create.vue'),
        meta: { title: '创建讲座', icon: 'Plus', hidden: true },
      },
      {
        path: 'edit/:id',
        name: 'LectureEdit',
        component: () => import('@/views/lecture/create.vue'),
        meta: { title: '编辑讲座', icon: 'Edit', hidden: true },
      },
      {
        path: 'detail/:id',
        name: 'LectureDetail',
        component: () => import('@/views/lecture/detail.vue'),
        meta: { title: '讲座详情', icon: 'View', hidden: true },
      },
      {
        path: 'calendar',
        name: 'LectureCalendar',
        component: () => import('@/views/lecture/calendar.vue'),
        meta: { title: '讲座日历', icon: 'Calendar' },
      },
      {
        path: 'replay',
        name: 'LectureReplay',
        component: () => import('@/views/lecture/replay.vue'),
        meta: { title: '回放管理', icon: 'VideoPlay' },
      },
    ],
  },
  {
    path: '/expert',
    name: 'Expert',
    redirect: '/expert/list',
    meta: { title: '专家管理', icon: 'UserFilled' },
    children: [
      {
        path: 'list',
        name: 'ExpertList',
        component: () => import('@/views/expert/list.vue'),
        meta: { title: '专家列表', icon: 'List' },
      },
      {
        path: 'create',
        name: 'ExpertCreate',
        component: () => import('@/views/expert/create.vue'),
        meta: { title: '添加专家', icon: 'Plus', hidden: true },
      },
      {
        path: 'edit/:id',
        name: 'ExpertEdit',
        component: () => import('@/views/expert/create.vue'),
        meta: { title: '编辑专家', icon: 'Edit', hidden: true },
      },
      {
        path: 'detail/:id',
        name: 'ExpertDetail',
        component: () => import('@/views/expert/detail.vue'),
        meta: { title: '专家详情', icon: 'View', hidden: true },
      },
    ],
  },
  {
    path: '/enrollment',
    name: 'Enrollment',
    redirect: '/enrollment/list',
    meta: { title: '报名管理', icon: 'Tickets' },
    children: [
      {
        path: 'list',
        name: 'EnrollmentList',
        component: () => import('@/views/enrollment/list.vue'),
        meta: { title: '报名列表', icon: 'List' },
      },
      {
        path: 'blacklist',
        name: 'Blacklist',
        component: () => import('@/views/enrollment/blacklist.vue'),
        meta: { title: '黑名单管理', icon: 'CircleClose' },
      },
    ],
  },
  {
    path: '/signin',
    name: 'SignIn',
    redirect: '/signin/list',
    meta: { title: '签到管理', icon: 'Checked' },
    children: [
      {
        path: 'list',
        name: 'SignInList',
        component: () => import('@/views/signin/list.vue'),
        meta: { title: '签到记录', icon: 'List' },
      },
    ],
  },
  {
    path: '/review',
    name: 'Review',
    redirect: '/review/list',
    meta: { title: '评价管理', icon: 'ChatDotRound' },
    children: [
      {
        path: 'list',
        name: 'ReviewList',
        component: () => import('@/views/review/list.vue'),
        meta: { title: '评价列表', icon: 'List' },
      },
    ],
  },
  {
    path: '/user',
    name: 'User',
    redirect: '/user/list',
    meta: { title: '用户管理', icon: 'User', roles: ['admin'] },
    children: [
      {
        path: 'list',
        name: 'UserList',
        component: () => import('@/views/user/list.vue'),
        meta: { title: '用户列表', icon: 'List', roles: ['admin'] },
      },
      {
        path: 'role',
        name: 'UserRole',
        component: () => import('@/views/user/role.vue'),
        meta: { title: '角色管理', icon: 'Setting', roles: ['admin'] },
      },
      {
        path: 'log',
        name: 'UserLog',
        component: () => import('@/views/user/log.vue'),
        meta: { title: '操作日志', icon: 'Document', roles: ['admin'] },
      },
    ],
  },
  {
    path: '/statistics',
    name: 'Statistics',
    redirect: '/statistics/overview',
    meta: { title: '数据统计', icon: 'DataAnalysis' },
    children: [
      {
        path: 'overview',
        name: 'StatisticsOverview',
        component: () => import('@/views/statistics/overview.vue'),
        meta: { title: '数据总览', icon: 'PieChart' },
      },
      {
        path: 'lecture',
        name: 'StatisticsLecture',
        component: () => import('@/views/statistics/lecture.vue'),
        meta: { title: '讲座统计', icon: 'TrendCharts' },
      },
      {
        path: 'user',
        name: 'StatisticsUser',
        component: () => import('@/views/statistics/user.vue'),
        meta: { title: '用户统计', icon: 'Histogram' },
      },
      {
        path: 'ranking',
        name: 'StatisticsRanking',
        component: () => import('@/views/statistics/ranking.vue'),
        meta: { title: '排行榜', icon: 'Trophy' },
      },
    ],
  },
  {
    path: '/notification',
    name: 'Notification',
    redirect: '/notification/template',
    meta: { title: '通知管理', icon: 'Bell' },
    children: [
      {
        path: 'template',
        name: 'NotificationTemplate',
        component: () => import('@/views/notification/template.vue'),
        meta: { title: '通知模板', icon: 'Document' },
      },
      {
        path: 'list',
        name: 'NotificationList',
        component: () => import('@/views/notification/list.vue'),
        meta: { title: '通知列表', icon: 'List' },
      },
    ],
  },
  {
    path: '/system',
    name: 'System',
    redirect: '/system/settings',
    meta: { title: '系统设置', icon: 'Tools', roles: ['admin'] },
    children: [
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/system/settings.vue'),
        meta: { title: '全局设置', icon: 'Setting', roles: ['admin'] },
      },
      {
        path: 'permission',
        name: 'SystemPermission',
        component: () => import('@/views/system/permission.vue'),
        meta: { title: '权限管理', icon: 'Lock', roles: ['admin'] },
      },
    ],
  },
]

export const usePermissionStore = defineStore('permission', () => {
  const routes = ref<RouteRecordRaw[]>([])
  const addedRoutes = ref<RouteRecordRaw[]>([])

  /** 根据角色过滤路由 */
  function filterRoutes(role: string[]): RouteRecordRaw[] {
    const filter = (routeList: RouteRecordRaw[]): RouteRecordRaw[] => {
      return routeList.filter((route) => {
        if (route.meta?.roles) {
          if (!role.some((r) => route.meta!.roles!.includes(r))) {
            return false
          }
        }
        if (route.children) {
          route.children = filter(route.children)
        }
        return true
      })
    }
    return filter(asyncRoutes)
  }

  /** 生成路由 */
  function generateRoutes(role: string[]) {
    const accessedRoutes = filterRoutes(role)
    addedRoutes.value = accessedRoutes
    routes.value = accessedRoutes
    return accessedRoutes
  }

  /** 重置路由 */
  function resetRoutes() {
    routes.value = []
    addedRoutes.value = []
  }

  return {
    routes,
    addedRoutes,
    filterRoutes,
    generateRoutes,
    resetRoutes,
  }
})
