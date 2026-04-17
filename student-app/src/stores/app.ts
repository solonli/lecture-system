import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  /** 网络状态 */
  const networkType = ref('unknown')
  /** 系统信息 */
  const statusBarHeight = ref(0)

  /** 初始化 */
  function init() {
    const sysInfo = uni.getSystemInfoSync()
    statusBarHeight.value = sysInfo.statusBarHeight || 0
    uni.getNetworkType({
      success: (res) => {
        networkType.value = res.networkType
      }
    })
  }

  return {
    networkType,
    statusBarHeight,
    init
  }
})
