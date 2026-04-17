import dayjs from 'dayjs'

/** 格式化日期时间 */
export function formatDateTime(date: string | Date, format = 'YYYY-MM-DD HH:mm:ss'): string {
  if (!date) return '-'
  return dayjs(date).format(format)
}

/** 格式化日期 */
export function formatDate(date: string | Date): string {
  return formatDateTime(date, 'YYYY-MM-DD')
}

/** 格式化时间 */
export function formatTime(date: string | Date): string {
  return formatDateTime(date, 'HH:mm:ss')
}

/** 相对时间 */
export function formatRelativeTime(date: string | Date): string {
  const now = dayjs()
  const target = dayjs(date)
  const diffMinutes = now.diff(target, 'minute')

  if (diffMinutes < 1) return '刚刚'
  if (diffMinutes < 60) return `${diffMinutes}分钟前`
  const diffHours = now.diff(target, 'hour')
  if (diffHours < 24) return `${diffHours}小时前`
  const diffDays = now.diff(target, 'day')
  if (diffDays < 30) return `${diffDays}天前`
  return formatDate(date as string)
}

/** 格式化文件大小 */
export function formatFileSize(size: number): string {
  if (size === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const k = 1024
  const i = Math.floor(Math.log(size) / Math.log(k))
  return (size / Math.pow(k, i)).toFixed(2) + ' ' + units[i]
}

/** 格式化百分比 */
export function formatPercent(value: number, decimals = 1): string {
  return (value * 100).toFixed(decimals) + '%'
}

/** 格式化数字（千分位） */
export function formatNumber(num: number): string {
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

/** 讲座状态文本 */
export function formatLectureStatus(status: number): string {
  const map: Record<number, string> = {
    0: '草稿',
    1: '待审核',
    2: '已发布',
    3: '报名中',
    4: '进行中',
    5: '已结束',
    6: '已取消',
  }
  return map[status] || '未知'
}

/** 讲座状态颜色 */
export function getLectureStatusType(status: number): string {
  const map: Record<number, string> = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'primary',
    4: 'primary',
    5: 'info',
    6: 'danger',
  }
  return map[status] || 'info'
}

/** 报名状态文本 */
export function formatEnrollmentStatus(status: number): string {
  const map: Record<number, string> = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝',
    3: '已取消',
    4: '已签到',
  }
  return map[status] || '未知'
}

/** 报名状态颜色 */
export function getEnrollmentStatusType(status: number): string {
  const map: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info',
    4: 'success',
  }
  return map[status] || 'info'
}
