/** 专家信息 */
export interface Expert {
  id: number
  name: string
  avatar: string
  title: string
  researchField: string
  organization: string
  department: string
  email: string
  phone: string
  bio: string
  achievements: string[]
  lectureCount: number
  status: ExpertStatus
  createTime: string
  updateTime: string
}

/** 专家状态 */
export enum ExpertStatus {
  ACTIVE = 1,     // 启用
  INACTIVE = 0,   // 停用
}

/** 专家查询参数 */
export interface ExpertQueryParams {
  keyword?: string
  researchField?: string
  status?: ExpertStatus
  page: number
  pageSize: number
}

/** 专家表单数据 */
export interface ExpertFormData {
  id?: number
  name: string
  avatar: string
  title: string
  researchField: string
  organization: string
  department: string
  email?: string
  phone?: string
  bio: string
  achievements: string[]
  status: ExpertStatus
}
