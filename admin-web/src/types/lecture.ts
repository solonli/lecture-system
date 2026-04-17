/** 讲座信息 */
export interface Lecture {
  id: number
  title: string
  category: string
  type: string
  description: string
  coverImage: string
  speaker: string
  speakerId: number
  speakerTitle: string
  speakerOrg: string
  startTime: string
  endTime: string
  location: string
  capacity: number
  enrolledCount: number
  signCount: number
  status: LectureStatus
  tags: string[]
  enrollRule: string
  enrollStartTime: string
  enrollEndTime: string
  replayUrl: string
  materials: LectureMaterial[]
  createTime: string
  updateTime: string
}

/** 讲座状态枚举 */
export enum LectureStatus {
  DRAFT = 0,       // 草稿
  PENDING = 1,     // 待审核
  PUBLISHED = 2,   // 已发布
  ENROLLING = 3,   // 报名中
  ONGOING = 4,     // 进行中
  FINISHED = 5,    // 已结束
  CANCELLED = 6,   // 已取消
}

/** 讲座附件 */
export interface LectureMaterial {
  id: number
  name: string
  url: string
  type: string
  size: number
}

/** 讲座查询参数 */
export interface LectureQueryParams {
  keyword?: string
  category?: string
  status?: LectureStatus
  startTime?: string
  endTime?: string
  page: number
  pageSize: number
}

/** 讲座表单数据 */
export interface LectureFormData {
  id?: number
  title: string
  category: string
  type: string
  description: string
  coverImage: string
  speakerId?: number
  startTime: string
  endTime: string
  location: string
  capacity: number
  enrollRule: string
  enrollStartTime: string
  enrollEndTime: string
  tags: string[]
  materials: LectureMaterial[]
  replayUrl?: string
}

/** 讲座分类 */
export interface LectureCategory {
  id: number
  name: string
  icon: string
  sort: number
  status: number
}
