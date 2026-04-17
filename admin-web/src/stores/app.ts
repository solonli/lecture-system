import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 侧边栏折叠状态
  const sidebarCollapsed = ref(false)

  // 设备类型
  const device = ref<'desktop' | 'mobile'>('desktop')

  // 主题
  const theme = ref<'light' | 'dark'>('light')

  // 全局加载状态
  const loading = ref(false)

  // 切换侧边栏
  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  // 设置设备类型
  function setDevice(val: 'desktop' | 'mobile') {
    device.value = val
  }

  // 设置主题
  function setTheme(val: 'light' | 'dark') {
    theme.value = val
    document.documentElement.setAttribute('data-theme', val)
  }

  // 设置加载状态
  function setLoading(val: boolean) {
    loading.value = val
  }

  return {
    sidebarCollapsed,
    device,
    theme,
    loading,
    toggleSidebar,
    setDevice,
    setTheme,
    setLoading,
  }
})
