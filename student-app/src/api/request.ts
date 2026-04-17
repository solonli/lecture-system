import { getToken, clearAuth } from '@/utils/auth'
import type { ApiResponse } from '@/types'

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: Record<string, string>
  showLoading?: boolean
  showError?: boolean
}

/** 请求封装 */
export function request<T = any>(options: RequestOptions): Promise<ApiResponse<T>> {
  const {
    url,
    method = 'GET',
    data,
    header = {},
    showLoading = false,
    showError = true
  } = options

  if (showLoading) {
    uni.showLoading({ title: '加载中...', mask: true })
  }

  const token = getToken()
  if (token) {
    header['Authorization'] = `Bearer ${token}`
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: `${BASE_URL}${url}`,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        ...header
      },
      success: (res) => {
        if (showLoading) {
          uni.hideLoading()
        }

        const statusCode = res.statusCode
        const responseData = res.data as ApiResponse<T>

        if (statusCode === 200 || statusCode === 201) {
          if (responseData.code === 0 || responseData.code === 200) {
            resolve(responseData)
          } else {
            if (showError) {
              uni.showToast({
                title: responseData.message || '请求失败',
                icon: 'none'
              })
            }
            reject(responseData)
          }
        } else if (statusCode === 401) {
          // Token过期，跳转登录
          clearAuth()
          uni.showToast({ title: '请先登录', icon: 'none' })
          setTimeout(() => {
            uni.reLaunch({ url: '/pages/login/index' })
          }, 1500)
          reject(new Error('未授权'))
        } else {
          if (showError) {
            uni.showToast({
              title: responseData.message || '网络错误',
              icon: 'none'
            })
          }
          reject(responseData)
        }
      },
      fail: (err) => {
        if (showLoading) {
          uni.hideLoading()
        }
        if (showError) {
          uni.showToast({
            title: '网络连接失败',
            icon: 'none'
          })
        }
        reject(err)
      }
    })
  })
}

/** GET请求 */
export function get<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'GET', data, ...options })
}

/** POST请求 */
export function post<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'POST', data, ...options })
}

/** PUT请求 */
export function put<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'PUT', data, ...options })
}

/** DELETE请求 */
export function del<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'DELETE', data, ...options })
}
