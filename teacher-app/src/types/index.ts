/** 讲座状态 */
export enum LectureStatus {
  /** 未开始 */
  NOT_STARTED = 'NOT_STARTED',
  /** 进行中 */
  ONGOING = 'ONGOING',
  /** 已结束 */
  FINISHED = 'FINISHED',
  /** 已取消 */
  CANCELLED = 'CANCELLED'
}

/** 报名状态 */
export enum EnrollmentStatus {
  /** 已报名 */
  ENROLLED = 'ENROLLED',
  /** 已取消 */
  CANCELLED = 'CANCELLED',
  /** 已签到 */
  CHECKED_IN = 'CHECKED_IN'
}

/** 签到方式 */
export enum SigninMethod {
  /** 扫码签到 */
  QR_CODE = 'QR_CODE',
  /** 手动签到 */
  MANUAL = 'MANUAL'
}

/** 通用分页请求参数 */
export interface PageParams {
  page: number
  pageSize: number
}

/** 通用分页响应 */
export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

/** 通用 API 响应 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/** 用户信息 */
export interface UserInfo {
  id: number
  username: string
  realName: string
  avatar: string
  title: string
  researchField: string
  phone?: string
  email?: string
}

/** 登录请求 */
export interface LoginParams {
  username: string
  password: string
}

/** 登录响应 */
export interface LoginResult {
  token: string
  userInfo: UserInfo
}

/** 讲座信息 */
export interface Lecture {
  id: number
  title: string
  description: string
  speakerId: number
  speakerName: string
  speakerTitle: string
  speakerAvatar: string
  startTime: string
  endTime: string
  location: string
  coverImage: string
  maxParticipants: number
  enrolledCount: number
  signinCount: number
  averageScore: number
  status: LectureStatus
  createdAt: string
  updatedAt: string
}

/** 讲座统计 */
export interface LectureStats {
  totalLectures: number
  totalEnrollments: number
  averageScore: number
}

/** 报名记录 */
export interface Enrollment {
  id: number
  lectureId: number
  lectureTitle: string
  userId: number
  userName: string
  userAvatar: string
  status: EnrollmentStatus
  enrolledAt: string
  cancelledAt?: string
}

/** 签到记录 */
export interface SigninRecord {
  id: number
  lectureId: number
  lectureTitle: string
  userId: number
  userName: string
  userAvatar: string
  signinTime: string
  method: SigninMethod
}

/** 签到统计 */
export interface SigninStats {
  totalEnrolled: number
  signedIn: number
  notSignedIn: number
  signinRate: number
}

/** 资料信息 */
export interface Material {
  id: number
  lectureId: number
  fileName: string
  fileType: string
  fileSize: number
  fileUrl: string
  uploadedAt: string
  uploadedBy: number
}

/** 评价信息 */
export interface Review {
  id: number
  lectureId: number
  lectureTitle: string
  userId: number
  userName: string
  userAvatar: string
  isAnonymous: boolean
  score: number
  content: string
  createdAt: string
}

/** 评价统计 */
export interface ReviewStats {
  averageScore: number
  totalCount: number
  scoreDistribution: {
    1: number
    2: number
    3: number
    4: number
    5: number
  }
}

/** 通知请求 */
export interface NotificationParams {
  lectureId: number
  title: string
  content: string
}

/** 讲座选项（用于下拉选择） */
export interface LectureOption {
  id: number
  title: string
}
