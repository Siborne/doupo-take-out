import { createStore } from 'vuex'
import { AUTH_TOKEN_KEY, AUTH_USER_KEY } from '@/utils/config'
import { storageGet, storageRemove, storageSet } from '@/utils/storage'

export interface AddressInfo {
  id?: number
  consignee?: string
  phone?: string
  provinceName?: string
  cityName?: string
  districtName?: string
  detail?: string
  label?: string
  sex?: string
  provinceCode?: string
  cityCode?: string
  districtCode?: string
  isDefault?: number
}

export interface UserInfo {
  id?: number
  openid?: string
  avatarUrl?: string
  nickName?: string
  phone?: string
  gender?: string | number
}

export interface OrderDraft {
  estimatedDeliveryTime?: string
  deliveryStatus?: number
  tablewareStatus?: number
  tablewareNumber?: number
  remark?: string
  amount?: number
  addressBookId?: number
  addressText?: string
}

export const store = createStore({
  state: {
    token: '' as string,
    user: {} as UserInfo,
    addressData: {} as AddressInfo,
    orderData: {} as OrderDraft,
    checkoutDraft: null as Record<string, any> | null,
    remarkData: '',
    shopStatus: 0,
    loginLoading: false
  },
  mutations: {
    SET_TOKEN(state, token: string) {
      state.token = token
      if (token) {
        storageSet(AUTH_TOKEN_KEY, token)
      } else {
        storageRemove(AUTH_TOKEN_KEY)
      }
    },
    SET_USER(state, user: UserInfo) {
      state.user = user || {}
      if (user) {
        storageSet(AUTH_USER_KEY, user)
      }
    },
    SET_ADDRESS(state, address: AddressInfo) {
      state.addressData = address || {}
    },
    SET_ORDER(state, order: OrderDraft) {
      state.orderData = { ...state.orderData, ...(order || {}) }
    },
    SET_CHECKOUT_DRAFT(state, draft: Record<string, any> | null) {
      state.checkoutDraft = draft
    },
    RESET_ORDER(state) {
      state.orderData = {}
    },
    SET_REMARK(state, remark: string) {
      state.remarkData = remark || ''
    },
    SET_SHOP_STATUS(state, status: number) {
      state.shopStatus = Number(status) || 0
    },
    SET_LOGIN_LOADING(state, loading: boolean) {
      state.loginLoading = loading
    }
  },
  actions: {
    setOrderDraft({ commit }, order: Record<string, any>) {
      commit('SET_CHECKOUT_DRAFT', { ...order })
    },
    clearOrderDraft({ commit }) {
      commit('SET_CHECKOUT_DRAFT', null)
    },
    loginSuccess({ commit }, payload: { token: string; user?: UserInfo }) {
      commit('SET_TOKEN', payload.token)
      commit('SET_USER', payload.user || {})
    },
    logout({ commit }) {
      commit('SET_TOKEN', '')
      commit('SET_USER', {})
      commit('SET_ADDRESS', {})
      commit('RESET_ORDER')
    }
  },
  getters: {
    isLogin: (state) => Boolean(state.token),
    displayName: (state) => state.user?.nickName || '微信用户',
    displayPhone: (state) => state.user?.phone || '未绑定手机号',
    // 微信小程序使用原生 tabBar，H5 使用组件内的自定义底栏
    useNativeTabBar: () => {
      // #ifdef MP-WEIXIN
      return true
      // #endif
      // #ifndef MP-WEIXIN
      return false
      // #endif
    }
  }
})

function restoreStore() {
  const token = storageGet<string>(AUTH_TOKEN_KEY)
  const user = storageGet(AUTH_USER_KEY)
  if (token) store.commit('SET_TOKEN', token)
  if (user) store.commit('SET_USER', user)
}

export function restore() {
  restoreStore()
}

export default store
