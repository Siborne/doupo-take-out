import { store } from '@/store'
import { userApi } from '@/api'
import { WECHAT_APP_ID } from './config'
import { errorMessage } from './request'

export interface WechatLoginResult {
  code: string
}

function realWxLogin(): Promise<WechatLoginResult> {
  // #ifdef MP-WEIXIN
  return new Promise((resolve, reject) => {
    globalThis.uni.login({
      provider: 'weixin',
      success: (res: any) => resolve({ code: res.code }),
      fail: reject
    })
  })
  // #endif
  // #ifndef MP-WEIXIN
  return Promise.reject(new Error('当前平台不支持微信授权登录'))
  // #endif
}

export function parseWechatLogin(): string | null {
  // #ifdef H5
  const hash = window.location.hash || ''
  const search = window.location.search || ''
  const codeMatch = `${hash}&${search}`.match(/[?&]code=([^&]+)/)
  if (codeMatch) {
    return decodeURIComponent(codeMatch[1])
  }
  // #endif
  return null
}

export function gotoWechatAuthorize() {
  // #ifdef MP-WEIXIN
  return loginWithCode()
  // #endif

  // #ifdef H5
  if (window.location.search.includes('demo=1')) {
    return loginWithCode('demo:h5')
  }
  const redirect = encodeURIComponent('https://' + window.location.host + window.location.pathname + '#/pages/index/index')
  const url = `https://open.weixin.qq.com/connect/oauth2/authorize?appid=${WECHAT_APP_ID}&redirect_uri=${redirect}&response_type=code&scope=snsapi_userinfo&state=login#wechat_redirect`
  window.location.href = url
  // #endif
}

export async function loginWithCode(code?: string) {
  const finalCode = code || (await realWxLogin()).code
  let responseCode = finalCode
  // #ifdef H5
  if (window.location.search.includes('demo=1')) responseCode = 'demo:h5'
  // #endif
  store.commit('SET_LOGIN_LOADING', true)
  try {
    const data = await userApi.login(responseCode)
    store.commit('SET_TOKEN', data.token)
    store.commit('SET_USER', {
      id: data.id,
      openid: data.openid,
      nickName: store.state.user?.nickName || '斗破食客',
      avatarUrl: store.state.user?.avatarUrl || ''
    })
    return data
  } finally {
    store.commit('SET_LOGIN_LOADING', false)
  }
}

export async function h5AutoLogin(): Promise<boolean> {
  // #ifdef H5
  try {
    const code = await parseWechatLogin()
    if (code) {
      await loginWithCode(code)
      return true
    }
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
    return false
  }
  // #endif
  return false
}
