/** 验证手机号 */
export function isValidPhone(phone: string): boolean {
  return /^1[3-9]\d{9}$/.test(phone)
}

/** 验证邮箱 */
export function isValidEmail(email: string): boolean {
  return /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email)
}

/** 验证密码（至少8位，包含字母和数字） */
export function isValidPassword(password: string): boolean {
  return /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]{8,}$/.test(password)
}

/** 验证URL */
export function isValidUrl(url: string): boolean {
  try {
    new URL(url)
    return true
  } catch {
    return false
  }
}

/** 验证非空 */
export function isRequired(value: any): boolean {
  if (value === null || value === undefined) return false
  if (typeof value === 'string') return value.trim().length > 0
  if (Array.isArray(value)) return value.length > 0
  return true
}

/** 验证文件大小（MB） */
export function isValidFileSize(file: File, maxSizeMB: number): boolean {
  return file.size / 1024 / 1024 <= maxSizeMB
}

/** 验证文件类型 */
export function isValidFileType(file: File, allowedTypes: string[]): boolean {
  const ext = file.name.split('.').pop()?.toLowerCase() || ''
  return allowedTypes.includes(ext)
}

/** 表单验证规则 - 手机号 */
export const phoneRule = {
  validator: (_rule: any, value: string, callback: Function) => {
    if (!value) {
      callback()
    } else if (!isValidPhone(value)) {
      callback(new Error('请输入正确的手机号'))
    } else {
      callback()
    }
  },
  trigger: 'blur',
}

/** 表单验证规则 - 邮箱 */
export const emailRule = {
  validator: (_rule: any, value: string, callback: Function) => {
    if (!value) {
      callback()
    } else if (!isValidEmail(value)) {
      callback(new Error('请输入正确的邮箱地址'))
    } else {
      callback()
    }
  },
  trigger: 'blur',
}
