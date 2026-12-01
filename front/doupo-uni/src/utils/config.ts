const BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

export const API_BASE_URL = BASE_URL
const DEFAULT_BACKEND = 'http://localhost:8080'

export function apiUrl(path: string): string {
  return `${API_BASE_URL || DEFAULT_BACKEND}${path}`
}

export function imageUrl(value?: string | null): string {
  if (!value) return ''
  let path = value
  // 数据库沿用管理端的 /api/common/image/{id}，用户端统一走公开的 /user 图片接口，
  // 这样直连后端和经过 Nginx 的 /user/ 代理都能正常加载。
  if (path.startsWith('/api/common/image/')) {
    path = path.replace('/api/common/image/', '/user/common/image/')
  }
  if (/^(https?:|data:|blob:|\/\/)/i.test(path)) return path
  if (path.startsWith('/')) {
    return `${API_BASE_URL || DEFAULT_BACKEND}${path}`
  }
  return path
}
export const AUTH_TOKEN_KEY = 'doupo-token'
export const AUTH_USER_KEY = 'doupo-user'
export const WECHAT_APP_ID = 'wx5564711441fb1424'
export const SHOP_NAME = '斗破快送'
export const SHOP_TAGLINE = '热气腾腾，准时送达'
export const SHOP_DESCRIPTION = '专业餐饮外送，精选好食材，现做现打包，让每一餐都值得期待。'
export const DELIVERY_FEE = 0
export const PACK_AMOUNT = 0
export const DEFAULT_PHONE = '13812312312'
