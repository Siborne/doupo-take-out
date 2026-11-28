import { AUTH_TOKEN_KEY, apiUrl } from './config'
import { store } from '@/store'

export interface ApiError {
  code?: number | string
  msg?: string
  message?: string
}

export interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: Record<string, any> | any
  auth?: boolean
  silent?: boolean
}

let redirecting = false

function redirectToLogin() {
  if (redirecting) return
  redirecting = true
  store.commit('SET_TOKEN', '')
  setTimeout(() => {
    redirecting = false
  }, 1000)
}

export function request<T = any>(options: RequestOptions): Promise<T> {
  const method = options.method || 'GET'
  const token = store.state.token
  const fullUrl = apiUrl(options.url)

  // #ifdef H5
  return new Promise<T>((resolve, reject) => {
    const xhr = new XMLHttpRequest()
    xhr.open(method, fullUrl, true)
    xhr.setRequestHeader('Accept', 'application/json')
    if (token) xhr.setRequestHeader('authentication', token)
    if (method !== 'GET' && method !== 'DELETE') {
      xhr.setRequestHeader('Content-Type', 'application/json')
    }
    xhr.timeout = 20000
    xhr.onload = () => {
      let body: any = null
      try {
        body = JSON.parse(xhr.responseText)
      } catch (e) {
        body = null
      }
      if (xhr.status === 401) {
        store.dispatch('logout')
        redirectToLogin()
        reject(body || { msg: '登录已过期，请重新登录' })
        return
      }
      if (xhr.status >= 200 && xhr.status < 300 && body && (body.code === 1 || body.code === 200)) {
        resolve(body.data as T)
        return
      }
      if (body && /未登录|登录|token|jwt/i.test(String(body.msg || body.message || ''))) {
        store.dispatch('logout')
        redirectToLogin()
      }
      reject(body || { msg: '服务异常，请稍后重试' })
    }
    xhr.onerror = () => reject({ msg: '网络请求失败，请检查后端服务是否已启动', isNetworkError: true })
    xhr.ontimeout = () => reject({ msg: '请求超时，请稍后重试', isNetworkError: true })
    xhr.send(method === 'GET' || method === 'DELETE' ? null : JSON.stringify(options.data || {}))
  })
  // #endif

  // #ifndef H5
  return new Promise<T>((resolve, reject) => {
    globalThis.uni.request({
      url: fullUrl,
      method,
      data: options.data,
      header: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
        ...(token ? { authentication: token } : {})
      },
      timeout: 20000,
      success: (response) => {
        const body = response.data as any
        if (response.statusCode === 401) {
          store.dispatch('logout')
          redirectToLogin()
          reject(body)
          return
        }
        if (response.statusCode >= 200 && response.statusCode < 300 && body && (body.code === 1 || body.code === 200)) {
          resolve(body.data as T)
          return
        }
        if (body && /未登录|登录|token|jwt/i.test(String(body.msg || body.message || ''))) {
          store.dispatch('logout')
          redirectToLogin()
        }
        reject(body)
      },
      fail: (error) => {
        reject({ msg: error.errMsg || '网络请求失败，请检查后端服务是否已启动', isNetworkError: true })
      }
    })
  })
  // #endif
}

export function get<T = any>(url: string, data?: any) {
  return request<T>({ url, method: 'GET', data })
}

export function post<T = any>(url: string, data?: any) {
  return request<T>({ url, method: 'POST', data })
}

export function put<T = any>(url: string, data?: any) {
  return request<T>({ url, method: 'PUT', data })
}

export function del<T = any>(url: string, data?: any) {
  return request<T>({ url, method: 'DELETE', data })
}

export function errorMessage(error: any): string {
  if (!error) return '操作失败，请稍后重试'
  return error.msg || error.message || error.errMsg || '操作失败，请稍后重试'
}

export function hasToken(): boolean {
  return Boolean(globalThis.uni.getStorageSync(AUTH_TOKEN_KEY) || store.state.token)
}
