import { ref, onMounted } from 'vue'
import type { PageResult, PageParams } from '@/types'

/**
 * 通用列表加载组合式函数
 * @param fetchFn 数据获取函数
 * @param defaultParams 默认请求参数
 */
export function useList<T>(
  fetchFn: (params: any) => Promise<PageResult<T>>,
  defaultParams: Record<string, any> = {}
) {
  const list = ref<T[]>([]) as any
  const loading = ref(false)
  const finished = ref(false)
  const refreshing = ref(false)
  const page = ref(1)
  const pageSize = ref(10)
  const total = ref(0)

  /** 加载数据 */
  async function loadData(params?: Record<string, any>, reset = false) {
    if (loading.value) return

    if (reset) {
      page.value = 1
      finished.value = false
      list.value = []
    }

    if (finished.value && !reset) return

    loading.value = true
    try {
      const result = await fetchFn({
        ...defaultParams,
        ...params,
        page: page.value,
        pageSize: pageSize.value
      })

      if (reset) {
        list.value = result.list
      } else {
        list.value = [...list.value, ...result.list]
      }

      total.value = result.total

      if (list.value.length >= result.total) {
        finished.value = true
      }

      page.value++
    } catch (error) {
      console.error('加载数据失败:', error)
    } finally {
      loading.value = false
      refreshing.value = false
    }
  }

  /** 下拉刷新 */
  async function onRefresh(params?: Record<string, any>) {
    refreshing.value = true
    await loadData(params, true)
  }

  /** 加载更多 */
  async function loadMore(params?: Record<string, any>) {
    await loadData(params)
  }

  /** 重置列表 */
  function resetList() {
    list.value = []
    page.value = 1
    finished.value = false
    total.value = 0
  }

  return {
    list,
    loading,
    finished,
    refreshing,
    page,
    pageSize,
    total,
    loadData,
    onRefresh,
    loadMore,
    resetList
  }
}
