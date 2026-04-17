/**
 * 格式化日期时间
 * @param dateStr 日期字符串
 * @param format 格式类型
 * @returns 格式化后的字符串
 */
export function formatDateTime(dateStr: string, format: 'full' | 'date' | 'time' | 'short' = 'full'): string {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return ''

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')

  switch (format) {
    case 'full':
      return `${year}-${month}-${day} ${hours}:${minutes}`
    case 'date':
      return `${year}-${month}-${day}`
    case 'time':
      return `${hours}:${minutes}`
    case 'short':
      return `${month}-${day} ${hours}:${minutes}`
    default:
      return dateStr
  }
}

/**
 * 格式化文件大小
 * @param bytes 字节数
 * @returns 格式化后的文件大小字符串
 */
export function formatFileSize(bytes: number): string {
  if (bytes === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  const k = 1024
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  const size = (bytes / Math.pow(k, i)).toFixed(1)
  return `${size} ${units[i]}`
}

/**
 * 获取讲座状态文本
 * @param status 讲座状态
 * @returns 状态文本
 */
export function getLectureStatusText(status: string): string {
  const map: Record<string, string> = {
    NOT_STARTED: '未开始',
    ONGOING: '进行中',
    FINISHED: '已结束',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

/**
 * 获取讲座状态标签类型
 * @param status 讲座状态
 * @returns 标签类型
 */
export function getLectureStatusTag(status: string): string {
  const map: Record<string, string> = {
    NOT_STARTED: 'tag-primary',
    ONGOING: 'tag-success',
    FINISHED: 'tag-warning',
    CANCELLED: 'tag-danger'
  }
  return map[status] || 'tag-primary'
}

/**
 * 获取签到方式文本
 * @param method 签到方式
 * @returns 签到方式文本
 */
export function getSigninMethodText(method: string): string {
  const map: Record<string, string> = {
    QR_CODE: '扫码签到',
    MANUAL: '手动签到'
  }
  return map[method] || method
}

/**
 * 获取报名状态文本
 * @param status 报名状态
 * @returns 报名状态文本
 */
export function getEnrollmentStatusText(status: string): string {
  const map: Record<string, string> = {
    ENROLLED: '已报名',
    CANCELLED: '已取消',
    CHECKED_IN: '已签到'
  }
  return map[status] || status
}

/**
 * 生成星级评分显示
 * @param score 评分 (1-5)
 * @returns 星级数组
 */
export function getStarArray(score: number): boolean[] {
  return Array.from({ length: 5 }, (_, i) => i < Math.round(score))
}

/**
 * 计算百分比
 * @param value 值
 * @param total 总数
 * @returns 百分比字符串
 */
export function getPercentage(value: number, total: number): string {
  if (total === 0) return '0'
  return ((value / total) * 100).toFixed(1)
}
