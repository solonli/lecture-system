/** 用户信息 */
export interface UserInfo {
  id: number
  username: string
  realName: string
  avatar: string
  email: string
  phone: string
  roles: string[]
  permissions: string[]
  status: number
  lastLoginTime: string
  lastLoginIp: string
}

/** 登录请求参数 */
export interface LoginParams {
  username: string
  password: string
  captcha?: string
}

/** 登录响应数据 */
export interface LoginResult {
  token: string
  refreshToken: string
  expiresIn: number
}

/** 用户列表查询参数 */
export interface UserQueryParams {
  keyword?: string
  role?: string
  status?: number
  page: number
  pageSize: number
}

/** 用户表单数据 */
export interface UserFormData {
  id?: number
  username: string
  realName: string
  password?: string
  email?: string
  phone?: string
  roles: string[]
  status: number
}

/** 角色信息 */
export interface Role {
  id: number
  name: string
  code: string
  description: string
  permissions: string[]
  status: number
  createTime: string
}

/** 操作日志 */
export interface OperationLog {
  id: number
  userId: number
  username: string
  operation: string
  method: string
  url: string
  ip: string
  params: string
  result: string
  duration: number
  createTime: string
}
