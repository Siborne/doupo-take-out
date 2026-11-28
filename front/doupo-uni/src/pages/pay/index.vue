<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad, onUnload } from '@dcloudio/uni-app'
import type { OrderSummary } from '@/api'
import { orderApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import { ICONS } from '@/utils/icons'
import { displayTime, money } from '@/utils/format'
import { errorMessage } from '@/utils/request'

const orderId = ref(0)
const orderNumber = ref('')
const order = ref<OrderSummary | null>(null)
const loading = ref(true)
const paying = ref(false)
const paySeconds = ref(15 * 60)
let timer: ReturnType<typeof setInterval> | null = null

const timeout = computed(() => paySeconds.value <= 0)
const countdown = computed(() => {
  const minutes = Math.floor(paySeconds.value / 60)
  const seconds = paySeconds.value % 60
  return `${minutes < 10 ? '0' : ''}${minutes}:${seconds < 10 ? '0' : ''}${seconds}`
})
const amount = computed(() => money(order.value?.amount))

async function loadOrder() {
  loading.value = true
  try {
    order.value = await orderApi.detail(orderId.value)
    orderNumber.value = order.value?.number || orderNumber.value
    const placedAt = order.value?.orderTime ? new Date(String(order.value.orderTime).replace(/-/g, '/')).getTime() : Date.now()
    paySeconds.value = Math.max(0, Math.floor((placedAt + 15 * 60 * 1000 - Date.now()) / 1000))
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    loading.value = false
  }
}

function startTimer() {
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    if (paySeconds.value > 0) {
      paySeconds.value -= 1
    } else if (timer) {
      clearInterval(timer)
      timer = null
    }
  }, 1000)
}

async function confirmPay() {
  if (paying.value) return
  if (timeout.value) {
    globalThis.uni.showToast({ title: '订单已超时，请重新下单', icon: 'none' })
    return
  }
  if (!orderNumber.value) {
    globalThis.uni.showToast({ title: '订单信息缺失', icon: 'none' })
    return
  }
  paying.value = true
  try {
    await orderApi.payment({ orderNumber: orderNumber.value, payMethod: 1 })
    if (timer) clearInterval(timer)
    timer = null
    globalThis.uni.showToast({ title: '支付成功', icon: 'success' })
    setTimeout(() => {
      globalThis.uni.redirectTo({ url: `/pages/success/index?orderId=${orderId.value}` })
    }, 600)
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    paying.value = false
  }
}

function backToDetail() {
  globalThis.uni.redirectTo({ url: `/pages/orderDetails/index?orderId=${orderId.value}` })
}

onLoad(async (options) => {
  orderId.value = Number(options?.orderId)
  orderNumber.value = options?.orderNumber || ''
  if (!orderId.value) {
    globalThis.uni.showToast({ title: '缺少订单参数', icon: 'none' })
    return
  }
  await loadOrder()
  startTimer()
})

onUnload(() => {
  if (timer) clearInterval(timer)
  timer = null
})
</script>

<template>
  <view class="page pay-page">
    <app-header title="收银台" back @back="backToDetail" />

    <view class="pay-page__body">
      <view class="pay-hero">
        <view class="pay-hero__head">
          <text class="pay-hero__label">{{ timeout ? '订单已超时' : '支付剩余时间' }}</text>
          <text v-if="!timeout" class="pay-hero__timer">{{ countdown }}</text>
        </view>
        <text class="pay-hero__amount"><text class="unit">￥</text>{{ amount }}</text>
        <view class="pay-hero__order">
          <text>斗破快送 · 订单号</text>
          <text class="pay-hero__number">{{ orderNumber || order?.number }}</text>
        </view>
        <text v-if="order?.estimatedDeliveryTime" class="pay-hero__eta">
          预计 {{ displayTime(order?.estimatedDeliveryTime) }} 送达
        </text>
      </view>

      <view class="pay-method">
        <view class="dp-section-title">支付方式</view>
        <view class="pay-method__item">
          <view class="pay-method__icon">
            <dp-icon :path="ICONS.wechat" :size="22" />
          </view>
          <view class="pay-method__info">
            <text class="pay-method__name">微信支付</text>
            <text class="pay-method__desc">推荐使用，安全快捷</text>
          </view>
          <view class="pay-method__radio">
            <dp-icon :path="ICONS.check" :size="13" />
          </view>
        </view>
      </view>

      <view class="pay-tip">
        <dp-icon :path="ICONS.info" :size="16" />
        <text>请在 15 分钟内完成支付，超时订单将自动取消。</text>
      </view>
    </view>

    <view class="pay-footer">
      <view class="pay-footer__total">
        <text class="pay-footer__label">实付金额</text>
        <text class="pay-footer__amount"><text class="unit">￥</text>{{ amount }}</text>
      </view>
      <view
        class="dp-btn pay-footer__btn"
        :class="{ 'is-disabled': paying || timeout || loading }"
        @tap="confirmPay"
      >
        {{ loading ? '加载中...' : paying ? '支付中...' : '确认支付' }}
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.pay-page {
  min-height: 100vh;
  padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
  background: $canvas;

  &__body {
    padding: 28rpx;
  }
}

.pay-hero {
  position: relative;
  padding: 36rpx 32rpx;
  overflow: hidden;
  color: #ffffff;
  background: linear-gradient(135deg, #1e40af, $brand 58%, #3b82f6);
  border-radius: $radius-lg;
  box-shadow: 0 18px 36px rgba(37, 99, 235, 0.24);

  &::after {
    position: absolute;
    top: -120rpx;
    right: -80rpx;
    width: 300rpx;
    height: 300rpx;
    content: '';
    background: rgba(255, 255, 255, 0.12);
    border-radius: 50%;
  }

  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__label {
    font-size: 23rpx;
    opacity: 0.85;
  }

  &__timer {
    padding: 4rpx 16rpx;
    font-size: 24rpx;
    font-weight: 600;
    background: rgba(255, 255, 255, 0.18);
    border-radius: 999rpx;
  }

  &__amount {
    display: block;
    margin: 22rpx 0 14rpx;
    font-size: 76rpx;
    font-weight: 700;
    letter-spacing: -1rpx;

    .unit {
      font-size: 32rpx;
      font-weight: 600;
    }
  }

  &__order {
    display: flex;
    flex-wrap: wrap;
    gap: 8rpx;
    font-size: 22rpx;
    opacity: 0.88;
  }

  &__number {
    font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  }

  &__eta {
    display: block;
    padding-top: 22rpx;
    margin-top: 22rpx;
    font-size: 22rpx;
    border-top: 1rpx solid rgba(255, 255, 255, 0.2);
    opacity: 0.85;
  }
}

.pay-method {
  padding: 28rpx;
  margin-top: 26rpx;
  background: $surface;
  border: 1rpx solid $line;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;

  &__item {
    display: flex;
    align-items: center;
    gap: 18rpx;
    padding: 22rpx;
    background: $surface-alt;
    border: 2rpx solid $brand;
    border-radius: $radius-md;
  }

  &__icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 68rpx;
    height: 68rpx;
    color: #22c55e;
    background: #f0fdf4;
    border-radius: 18rpx;
  }

  &__info {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 4rpx;
  }

  &__name {
    font-size: 27rpx;
    font-weight: 600;
    color: $ink;
  }

  &__desc {
    font-size: 21rpx;
    color: $muted;
  }

  &__radio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 38rpx;
    height: 38rpx;
    color: #ffffff;
    background: $brand;
    border-radius: 50%;
  }
}

.pay-tip {
  display: flex;
  align-items: flex-start;
  gap: 10rpx;
  padding: 22rpx;
  margin-top: 24rpx;
  font-size: 22rpx;
  line-height: 1.6;
  color: $muted;
  background: $brand-soft;
  border-radius: $radius-md;
}

.pay-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  margin: 0 auto;
  padding: 18rpx 28rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  border-top: 1rpx solid $line;

  &__total {
    display: flex;
    flex-direction: column;
    gap: 4rpx;
  }

  &__label {
    font-size: 21rpx;
    color: $muted;
  }

  &__amount {
    font-size: 40rpx;
    font-weight: 700;
    color: $ink;

    .unit {
      font-size: 22rpx;
    }
  }

  &__btn {
    width: 300rpx;
    height: 88rpx;
    border-radius: 999rpx;
  }
}

/* #ifdef H5 */
.pay-page {
  max-width: 750px;
  margin: 0 auto;
}

.pay-footer {
  right: 0;
  left: 50%;
  width: 100%;
  max-width: 750px;
  transform: translateX(-50%);
}
/* #endif */
</style>
