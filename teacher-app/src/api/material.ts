import { get, del } from './request'
import type { Material, PageParams, PageResult } from '@/types'

/** 获取讲座资料列表 */
export function getMaterialList(lectureId: number, params: PageParams) {
  return get<PageResult<Material>>('/teacher/materials', { lectureId, ...params })
}

/** 上传资料 */
export function uploadMaterial(lectureId: number, filePath: string, fileName: string) {
  return new Promise<Material>((resolve, reject) => {
    const token = uni.getStorageSync('teacher_token')
    uni.uploadFile({
      url: 'http://localhost:8080/api/teacher/materials/upload',
      filePath,
      name: 'file',
      formData: { lectureId, fileName },
      header: {
        'Authorization': `Bearer ${token}`
      },
      success: (res) => {
        if (res.statusCode === 200) {
          const data = JSON.parse(res.data)
          resolve(data.data)
        } else {
          reject(new Error('上传失败'))
        }
      },
      fail: (err) => {
        reject(new Error(err.errMsg || '上传失败'))
      }
    })
  })
}

/** 删除资料 */
export function deleteMaterial(id: number) {
  return del<void>(`/teacher/materials/${id}`, undefined, { showLoading: true })
}
