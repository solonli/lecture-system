import { ref, reactive } from 'vue'
import type { PageResult } from '@/types'

interface UseListOptions<T, P> {
  fetchFn: (params: P) => Promise<{ data: PageResult<T> }>
  defaultParams: P
  pageSize?: number
}

export function useList<T, P extends Record<string, any>>(options: UseListOptions<T, P>) {
  const { fetchFn, defaultParams, pageSize = 10 } = options

  const list = ref<T[]>([]) as { value: T[] }
  const loading = ref(false)
  const finished = ref(false)
  const refreshing = ref(false)
  const page = ref(1)
  const params = reactive({ ...defaultParams })

  /** 加载数据 */
  async function loadData(isRefresh = false) {
    if (loading.value) return

    if (isRefresh) {
      page.value = 1
      finished.value = false
      refreshing.value = true
    }

    loading.value = true
    try {
      const res = await fetchFn({
        ...params,
        page: page.value,
        pageSize
      } as P)

      const result = res.data
      if (isRefresh) {
        list.value = result.list
      } else {
        list.value = [...list.value, ...result.list]
      }

      if (list.value.length >= result.total) {
        finished.value = true
      } else {
        page.value++
      }
    } catch {
      if (isRefresh) {
        list.value = []
      }
    } finally {
      loading.value = false
      refreshing.value = false
    }
  }

  /** 重置参数并刷新 */
  function resetAndLoad(newParams?: Partial<P>) {
    if (newParams) {
      Object.assign(params, newParams)
    }
    loadData(true)
  }

  return {
    list,
    loading,
    finished,
    refreshing,
    params,
    loadData,
    resetAndLoad
  }
}
