import { getToken, clearAuth } from '@/utils/auth'
import type { ApiResponse } from '@/types'

const BASE_URL = 'http://localhost:8080/api'

interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: Record<string, string>
  showLoading?: boolean
  showError?: boolean
}

/**
 * 通用请求封装
 */
function request<T = any>(options: RequestOptions): Promise<T> {
  const {
    url,
    method = 'GET',
    data,
    header = {},
    showLoading = false,
    showError = true
  } = options

  if (showLoading) {
    uni.showLoading({ title: '加载中...' })
  }

  const token = getToken()
  if (token) {
    header['Authorization'] = `Bearer ${token}`
  }

  header['Content-Type'] = header['Content-Type'] || 'application/json'

  return new Promise<T>((resolve, reject) => {
    uni.request({
      url: `${BASE_URL}${url}`,
      method,
      data,
      header,
      success: (res) => {
        const response = res.data as ApiResponse<T>

        if (res.statusCode === 200) {
          if (response.code === 200 || response.code === 0) {
            resolve(response.data)
          } else if (response.code === 401) {
            // Token 过期，清除登录信息并跳转登录页
            clearAuth()
            uni.reLaunch({ url: '/pages/login/index' })
            if (showError) {
              uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
            }
            reject(new Error(response.message || '未授权'))
          } else {
            if (showError) {
              uni.showToast({ title: response.message || '请求失败', icon: 'none' })
            }
            reject(new Error(response.message || '请求失败'))
          }
        } else if (res.statusCode === 401) {
          clearAuth()
          uni.reLaunch({ url: '/pages/login/index' })
          if (showError) {
            uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          }
          reject(new Error('未授权'))
        } else {
          if (showError) {
            uni.showToast({ title: `请求失败 (${res.statusCode})`, icon: 'none' })
          }
          reject(new Error(`请求失败: ${res.statusCode}`))
        }
      },
      fail: (err) => {
        if (showError) {
          uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
        }
        reject(new Error(err.errMsg || '网络异常'))
      },
      complete: () => {
        if (showLoading) {
          uni.hideLoading()
        }
      }
    })
  })
}

/** GET 请求 */
export function get<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<T> {
  return request<T>({ url, method: 'GET', data, ...options })
}

/** POST 请求 */
export function post<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<T> {
  return request<T>({ url, method: 'POST', data, ...options })
}

/** PUT 请求 */
export function put<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<T> {
  return request<T>({ url, method: 'PUT', data, ...options })
}

/** DELETE 请求 */
export function del<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<T> {
  return request<T>({ url, method: 'DELETE', data, ...options })
}

export default request
