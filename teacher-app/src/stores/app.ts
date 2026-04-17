import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  /** 网络状态 */
  const networkType = ref('unknown')

  /** 获取网络状态 */
  function getNetworkType() {
    uni.getNetworkType({
      success: (res) => {
        networkType.value = res.networkType
      }
    })
  }

  /** 监听网络变化 */
  function onNetworkStatusChange() {
    uni.onNetworkStatusChange((res) => {
      networkType.value = res.networkType
      if (!res.isConnected) {
        uni.showToast({ title: '网络已断开', icon: 'none' })
      }
    })
  }

  return {
    networkType,
    getNetworkType,
    onNetworkStatusChange
  }
})
