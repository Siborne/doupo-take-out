const BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

export const API_BASE_URL = BASE_URL
const DEFAULT_BACKEND = 'http://localhost:8080'

export function apiUrl(path: string): string {
  return `${API_BASE_URL || DEFAULT_BACKEND}${path}`
}

export function imageUrl(value?: string | null): string {
  if (!value) return ''
  if (/^(https?:|data:|blob:|\/\/)/i.test(value)) return value
  if (value.startsWith('/')) {
    return `${API_BASE_URL || DEFAULT_BACKEND}${value}`
  }
  return value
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
