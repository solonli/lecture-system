/** API 通用响应结构 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/** 分页请求参数 */
export interface PageParams {
  page: number
  pageSize: number
}

/** 分页响应数据 */
export interface PageResult<T = any> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

/** 通用查询参数 */
export interface QueryParams extends PageParams {
  keyword?: string
  status?: number | string
  startTime?: string
  endTime?: string
  [key: string]: any
}

/** 排序参数 */
export interface SortParams {
  orderBy?: string
  orderType?: 'asc' | 'desc'
}

/** 文件上传响应 */
export interface UploadResult {
  url: string
  filename: string
  size: number
  mimeType: string
}

/** 选项类型 */
export interface Option {
  label: string
  value: string | number
  children?: Option[]
}

/** 树形节点 */
export interface TreeNode {
  id: string | number
  label: string
  children?: TreeNode[]
  [key: string]: any
}
