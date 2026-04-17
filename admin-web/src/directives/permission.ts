import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/stores/user'

/**
 * 权限指令 v-permission
 * 用法: v-permission="'admin'" 或 v-permission="['admin', 'editor']"
 */
const permissionDirective: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const { value } = binding
    const userStore = useUserStore()

    if (value) {
      const permissions = userStore.permissions
      const requiredPermissions = Array.isArray(value) ? value : [value]

      const hasPermission = requiredPermissions.some((permission) =>
        permissions.includes(permission)
      )

      if (!hasPermission) {
        // 没有权限则移除元素
        el.parentNode?.removeChild(el)
      }
    }
  },

  updated(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const { value } = binding
    const userStore = useUserStore()

    if (value) {
      const permissions = userStore.permissions
      const requiredPermissions = Array.isArray(value) ? value : [value]

      const hasPermission = requiredPermissions.some((permission) =>
        permissions.includes(permission)
      )

      if (!hasPermission && el.parentNode) {
        el.parentNode.removeChild(el)
      }
    }
  },
}

/**
 * 角色指令 v-role
 * 用法: v-role="'admin'" 或 v-role="['admin', 'editor']"
 */
const roleDirective: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const { value } = binding
    const userStore = useUserStore()

    if (value) {
      const roles = userStore.roles
      const requiredRoles = Array.isArray(value) ? value : [value]

      const hasRole = requiredRoles.some((role) => roles.includes(role))

      if (!hasRole) {
        el.parentNode?.removeChild(el)
      }
    }
  },
}

export { permissionDirective, roleDirective }

export default {
  install(app: any) {
    app.directive('permission', permissionDirective)
    app.directive('role', roleDirective)
  },
}
