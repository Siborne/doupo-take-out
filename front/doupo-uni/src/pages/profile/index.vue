<script setup lang="ts">
import { computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { restore, store } from '@/store'
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import BottomNav from '@/components/BottomNav.vue'
import { ICONS } from '@/utils/icons'
import { gotoWechatAuthorize } from '@/utils/auth'
import { errorMessage } from '@/utils/request'
import { API_BASE_URL, DEFAULT_PHONE, SHOP_NAME } from '@/utils/config'

const user = computed(() => store.state.user || {})
const isLogin = computed(() => Boolean(store.state.token))
const displayName = computed(() => user.value.nickName || (isLogin.value ? '斗破食客' : '未登录'))
const subtitle = computed(() => (isLogin.value ? '欢迎回来，今天想吃点什么？' : '登录后同步订单与地址'))

const menus = [
  { label: '收货地址', icon: ICONS.pin, url: '/pages/address/index' },
  { label: '历史订单', icon: ICONS.receipt, url: '/pages/orderList/index' },
  { label: '联系商家', icon: ICONS.phone, action: 'phone' },
  { label: '服务说明', icon: ICONS.info, action: 'service' }
]

async function login() {
  if (isLogin.value) return
  store.commit('SET_LOGIN_LOADING', true)
  try {
    await gotoWechatAuthorize()
    if (store.state.token) globalThis.uni.showToast({ title: '登录成功', icon: 'success' })
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    store.commit('SET_LOGIN_LOADING', false)
  }
}

function openMenu(menu: (typeof menus)[number]) {
  if (menu.url) {
    if (!isLogin.value) {
      login()
      return
    }
    if (menu.url === '/pages/orderList/index') {
      globalThis.uni.switchTab({ url: menu.url })
    } else {
      globalThis.uni.navigateTo({ url: menu.url })
    }
    return
  }
  if (menu.action === 'phone') {
    globalThis.uni.makePhoneCall({ phoneNumber: DEFAULT_PHONE }).catch?.(() => {})
  } else {
    globalThis.uni.showModal({
      title: '服务说明',
      content: '斗破快送支持在线点餐、微信支付与订单催单。如有疑问，请联系商家服务电话。',
      showCancel: false,
      confirmColor: '#2563eb'
    })
  }
}

async function logout() {
  const ok = await new Promise<boolean>((resolve) => {
    globalThis.uni.showModal({
      title: '退出登录',
      content: '退出后需要重新授权登录，确定退出吗？',
      confirmColor: '#2563eb',
      success: (res) => resolve(Boolean(res.confirm)),
      fail: () => resolve(false)
    })
  })
  if (!ok) return
  store.dispatch('logout')
  store.commit('SET_TOKEN', '')
  store.commit('SET_USER', {})
  store.commit('SET_ADDRESS', {})
  store.dispatch('clearOrderDraft').catch?.(() => {})
  globalThis.uni.showToast({ title: '已退出登录', icon: 'success' })
}

onShow(() => {
  restore()
  globalThis.uni
    .request({
      url: `${API_BASE_URL || 'http://localhost:8080'}/user/shop/status`,
      success: (res: any) => {
        if (res.statusCode === 200 && res.data?.code === 1) {
          store.commit('SET_SHOP_STATUS', Number(res.data.data) || 0)
        }
      }
    })
    .catch?.(() => {})
})
</script>

<template>
  <view class="page profile">
    <app-header title="个人中心" />

    <view class="profile__hero">
      <view class="profile__avatar">
        <image v-if="user.avatarUrl" :src="user.avatarUrl" class="profile__avatar-img" mode="aspectFill" />
        <dp-icon v-else :path="ICONS.user" :size="34" />
      </view>
      <view class="profile__intro">
        <text class="profile__name">{{ displayName }}</text>
        <text class="profile__subtitle">{{ subtitle }}</text>
      </view>
      <view class="profile__login" :class="{ 'is-hidden': isLogin }" @tap="login">
        {{ store.state.loginLoading ? '登录中' : '登录' }}
      </view>
    </view>

    <view class="profile__body">
      <view class="profile__stats dp-card">
        <view class="profile__stat">
          <text class="profile__stat-value">{{ isLogin ? '可用' : '--' }}</text>
          <text class="profile__stat-label">账户状态</text>
        </view>
        <view class="profile__stat-divider"></view>
        <view class="profile__stat">
          <text class="profile__stat-value">{{ SHOP_NAME }}</text>
          <text class="profile__stat-label">当前门店</text>
        </view>
        <view class="profile__stat-divider"></view>
        <view class="profile__stat">
          <text class="profile__stat-value">{{ store.state.shopStatus === 1 ? '营业中' : '休息中' }}</text>
          <text class="profile__stat-label">门店状态</text>
        </view>
      </view>

      <view class="dp-section profile__menu">
        <view
          v-for="menu in menus"
          :key="menu.label"
          class="profile__menu-item"
          @tap="openMenu(menu)"
        >
          <view class="profile__menu-icon">
            <dp-icon :path="menu.icon" :size="18" />
          </view>
          <text class="profile__menu-label">{{ menu.label }}</text>
          <dp-icon :path="ICONS.chevronRight" :size="16" class="profile__menu-arrow" />
        </view>
      </view>

      <view class="profile__brand">
        <text class="profile__brand-name">{{ SHOP_NAME }}</text>
        <text class="profile__brand-desc">热气腾腾，准时送达</text>
      </view>

      <view v-if="isLogin" class="profile__logout" @tap="logout">退出登录</view>
    </view>

    <bottom-nav active="profile" />
  </view>
</template>

<style lang="scss" scoped>
.profile {
  min-height: 100vh;
  background: $canvas;

  &__hero {
    position: relative;
    display: flex;
    align-items: flex-start;
    gap: 22rpx;
    min-height: 500rpx;
    padding: 40rpx 36rpx 60rpx;
    overflow: hidden;
    color: #ffffff;
    background: linear-gradient(135deg, #1e40af, $brand 58%, #3b82f6);

    &::after {
      position: absolute;
      right: -60rpx;
      bottom: -180rpx;
      width: 340rpx;
      height: 340rpx;
      content: '';
      background: rgba(255, 255, 255, 0.12);
      border-radius: 50%;
    }
  }

  &__avatar {
    position: relative;
    z-index: 1;
    display: flex;
    flex-shrink: 0;
    align-items: center;
    justify-content: center;
    width: 120rpx;
    height: 120rpx;
    overflow: hidden;
    background: rgba(255, 255, 255, 0.2);
    border: 4rpx solid rgba(255, 255, 255, 0.42);
    border-radius: 50%;
  }

  &__avatar-img {
    width: 100%;
    height: 100%;
  }

  &__intro {
    position: relative;
    z-index: 1;
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 8rpx;
  }

  &__name {
    font-size: 36rpx;
    font-weight: 700;
  }

  &__subtitle {
    font-size: 23rpx;
    opacity: 0.82;
  }

  &__login {
    position: relative;
    z-index: 1;
    height: 60rpx;
    padding: 0 28rpx;
    font-size: 24rpx;
    font-weight: 600;
    line-height: 60rpx;
    color: $brand;
    background: #ffffff;
    border-radius: 999rpx;

    &.is-hidden {
      display: none;
    }
  }

  &__body {
    position: relative;
    z-index: 1;
    padding: 0 28rpx;
    margin-top: -90rpx;
  }

  &__stats {
    display: flex;
    align-items: center;
    padding: 46rpx 16rpx 30rpx;
    border: 0;
    box-shadow: 0 14px 30px rgba(15, 23, 42, 0.1);
  }

  &__stat {
    display: flex;
    flex: 1;
    flex-direction: column;
    align-items: center;
    gap: 6rpx;
  }

  &__stat-value {
    font-size: 27rpx;
    font-weight: 600;
    color: $ink;
  }

  &__stat-label {
    font-size: 21rpx;
    color: $muted;
  }

  &__stat-divider {
    width: 1rpx;
    height: 48rpx;
    background: $line;
  }

  &__menu {
    padding: 8rpx 28rpx;
    margin-top: 26rpx;
  }

  &__menu-item {
    display: flex;
    align-items: center;
    gap: 18rpx;
    min-height: 98rpx;
    border-bottom: 1rpx solid #f1f5f9;

    &:last-child {
      border-bottom: 0;
    }
  }

  &__menu-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 60rpx;
    height: 60rpx;
    color: $brand;
    background: $brand-soft;
    border-radius: 16rpx;
  }

  &__menu-label {
    flex: 1;
    font-size: 27rpx;
    color: $ink;
  }

  &__menu-arrow {
    color: $placeholder;
  }

  &__brand {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4rpx;
    padding: 36rpx 0 16rpx;
  }

  &__brand-name {
    font-size: 24rpx;
    font-weight: 600;
    color: $placeholder;
  }

  &__brand-desc {
    font-size: 20rpx;
    color: $placeholder;
  }

  &__logout {
    padding: 26rpx;
    margin: 20rpx 0 30rpx;
    font-size: 26rpx;
    color: $danger;
    text-align: center;
    background: #ffffff;
    border: 1rpx solid $line;
    border-radius: $radius-lg;
  }
}

/* #ifdef H5 */
.profile {
  max-width: 750px;
  margin: 0 auto;
}
/* #endif */
</style>
