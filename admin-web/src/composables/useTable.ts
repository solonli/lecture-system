import { ref, reactive, onMounted } from 'vue'
import type { PageResult, QueryParams } from '@/types/api'

interface UseTableOptions<T, Q extends QueryParams> {
  apiFn: (params: Q) => Promise<{ data: PageResult<T> }>
  defaultParams?: Partial<Q>
  immediate?: boolean
}

export function useTable<T extends Record<string, any>, Q extends QueryParams = QueryParams>(
  options: UseTableOptions<T, Q>
) {
  const { apiFn, defaultParams = {}, immediate = true } = options

  const loading = ref(false)
  const tableData = ref<T[]>([]) as any
  const total = ref(0)
  const queryParams = reactive<Q>({
    page: 1,
    pageSize: 10,
    ...defaultParams,
  } as Q)

  async function loadData() {
    loading.value = true
    try {
      const res = await apiFn(queryParams)
      tableData.value = res.data.list
      total.value = res.data.total
    } catch (error) {
      console.error('加载数据失败:', error)
      tableData.value = []
      total.value = 0
    } finally {
      loading.value = false
    }
  }

  function handleSearch() {
    queryParams.page = 1
    loadData()
  }

  function handleReset() {
    Object.assign(queryParams, {
      page: 1,
      pageSize: queryParams.pageSize,
      ...defaultParams,
    })
    loadData()
  }

  function handlePageChange(page: number) {
    queryParams.page = page
    loadData()
  }

  function handleSizeChange(pageSize: number) {
    queryParams.pageSize = pageSize
    queryParams.page = 1
    loadData()
  }

  function handleSelectionChange(selection: T[]) {
    return selection
  }

  if (immediate) {
    onMounted(() => {
      loadData()
    })
  }

  return {
    loading,
    tableData,
    total,
    queryParams,
    loadData,
    handleSearch,
    handleReset,
    handlePageChange,
    handleSizeChange,
    handleSelectionChange,
  }
}
