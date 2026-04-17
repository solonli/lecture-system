/** 报名信息 */
export interface Enrollment {
  id: number
  lectureId: number
  lectureTitle: string
  userId: number
  studentName: string
  studentNo: string
  department: string
  phone: string
  email: string
  enrollTime: string
  status: EnrollmentStatus
  cancelReason?: string
  signTime?: string
  remark?: string
}

/** 报名状态 */
export enum EnrollmentStatus {
  PENDING = 0,     // 待审核
  APPROVED = 1,    // 已通过
  REJECTED = 2,    // 已拒绝
  CANCELLED = 3,   // 已取消
  SIGNED = 4,      // 已签到
}

/** 报名查询参数 */
export interface EnrollmentQueryParams {
  lectureId?: number
  keyword?: string
  status?: EnrollmentStatus
  page: number
  pageSize: number
}

/** 签到记录 */
export interface SignInRecord {
  id: number
  enrollmentId: number
  lectureId: number
  lectureTitle: string
  userId: number
  studentName: string
  studentNo: string
  signInTime: string
  signInType: SignInType
  location?: string
}

/** 签到方式 */
export enum SignInType {
  MANUAL = 0,      // 手动签到
  QR_CODE = 1,     // 扫码签到
  FACE = 2,        // 人脸签到
}

/** 评价信息 */
export interface Review {
  id: number
  lectureId: number
  lectureTitle: string
  userId: number
  userName: string
  rating: number
  content: string
  images: string[]
  reply?: string
  replyTime?: string
  status: ReviewStatus
  createTime: string
}

/** 评价状态 */
export enum ReviewStatus {
  PENDING = 0,     // 待审核
  PUBLISHED = 1,   // 已发布
  HIDDEN = 2,      // 已隐藏
}

/** 评价查询参数 */
export interface ReviewQueryParams {
  lectureId?: number
  keyword?: string
  rating?: number
  status?: ReviewStatus
  page: number
  pageSize: number
}

/** 通知信息 */
export interface Notification {
  id: number
  title: string
  content: string
  type: NotificationType
  target: string
  status: number
  sendTime: string
  createTime: string
}

/** 通知类型 */
export enum NotificationType {
  SYSTEM = 0,      // 系统通知
  LECTURE = 1,     // 讲座通知
  ENROLLMENT = 2,  // 报名通知
  REMINDER = 3,    // 提醒通知
}

/** 通知模板 */
export interface NotificationTemplate {
  id: number
  name: string
  code: string
  title: string
  content: string
  type: NotificationType
  variables: string[]
  status: number
  createTime: string
}

/** 统计数据 */
export interface StatisticsOverview {
  totalLectures: number
  totalEnrollments: number
  totalSignInRate: number
  averageRating: number
  lectureTrend: TrendData[]
  categoryDistribution: { name: string; value: number }[]
  hotLectures: { name: string; value: number }[]
  recentLectures: any[]
  pendingItems: PendingItem[]
}

/** 趋势数据 */
export interface TrendData {
  date: string
  count: number
}

/** 待办事项 */
export interface PendingItem {
  id: number
  type: string
  title: string
  description: string
  createTime: string
}

/** 系统设置 */
export interface SystemSettings {
  siteName: string
  logo: string
  defaultPageSize: number
  enableEnrollAudit: boolean
  enableSignIn: boolean
  signInMethods: string[]
  enableReplay: boolean
  enableReview: boolean
  enableNotification: boolean
  maxEnrollPerUser: number
}
