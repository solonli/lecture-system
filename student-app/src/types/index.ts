/** 讲座状态 */
export enum LectureStatus {
  /** 报名中 */
  ENROLLING = 'enrolling',
  /** 已满 */
  FULL = 'full',
  /** 即将开始 */
  UPCOMING = 'upcoming',
  /** 进行中 */
  ONGOING = 'ongoing',
  /** 已结束 */
  ENDED = 'ended'
}

/** 讲座分类 */
export enum LectureCategory {
  ALL = 'all',
  ACADEMIC = 'academic',
  CAREER = 'career',
  MENTAL_HEALTH = 'mental_health',
  SKILL_TRAINING = 'skill_training'
}

/** 讲座信息 */
export interface Lecture {
  id: number
  title: string
  cover: string
  description: string
  categoryId: string
  categoryName: string
  startTime: string
  endTime: string
  location: string
  capacity: number
  enrolledCount: number
  status: LectureStatus
  enrollmentDeadline: string
  isLive: boolean
  hasReplay: boolean
  replayUrl?: string
  expertId: number
  expertName: string
  expertAvatar: string
  expertTitle: string
  isEnrolled: boolean
  isCollected: boolean
  isReviewed: boolean
  checkinStatus: 'none' | 'checked' | 'absent'
  rating?: number
}

/** 专家信息 */
export interface Expert {
  id: number
  name: string
  avatar: string
  title: string
  organization: string
  bio: string
  lectureCount: number
  rating: number
}

/** 用户信息 */
export interface UserInfo {
  id: number
  username: string
  name: string
  studentNo: string
  avatar: string
  phone: string
  email: string
}

/** 登录参数 */
export interface LoginParams {
  username: string
  password: string
}

/** 登录响应 */
export interface LoginResult {
  token: string
  userInfo: UserInfo
}

/** 评价信息 */
export interface Review {
  id: number
  lectureId: number
  userId: number
  userName: string
  userAvatar: string
  rating: number
  content: string
  isAnonymous: boolean
  createTime: string
}

/** 评论信息 */
export interface Comment {
  id: number
  lectureId: number
  userId: number
  userName: string
  userAvatar: string
  content: string
  parentId?: number
  replyToName?: string
  likeCount: number
  isLiked: boolean
  createTime: string
  replies?: Comment[]
}

/** 通知信息 */
export interface Notification {
  id: number
  type: 'system' | 'lecture' | 'enrollment'
  title: string
  content: string
  isRead: boolean
  createTime: string
}

/** 收藏信息 */
export interface Collection {
  id: number
  lectureId: number
  lecture: Lecture
  createTime: string
}

/** 证书信息 */
export interface Certificate {
  id: number
  lectureId: number
  lectureTitle: string
  lectureTime: string
  certificateNo: string
  downloadUrl: string
  createTime: string
}

/** 分页参数 */
export interface PageParams {
  page: number
  pageSize: number
}

/** 分页响应 */
export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

/** API响应 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/** 用户统计 */
export interface UserStatistics {
  enrolledCount: number
  checkedCount: number
  reviewedCount: number
  collectedCount: number
}

/** 搜索参数 */
export interface SearchParams {
  keyword?: string
  categoryId?: string
  status?: string
  page: number
  pageSize: number
}
