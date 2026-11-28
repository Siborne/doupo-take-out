<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad, onUnload } from '@dcloudio/uni-app'
import type { OrderSummary } from '@/api'
import { orderApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import StatusPill from '@/components/StatusPill.vue'
import DpEmpty from '@/components/DpEmpty.vue'
import SafeImage from '@/components/SafeImage.vue'
import { ICONS } from '@/utils/icons'
import { displayTime, money, orderStatus } from '@/utils/format'
import { errorMessage } from '@/utils/request'
import { DEFAULT_PHONE } from '@/utils/config'

const order = ref<OrderSummary | null>(null)
const loading = ref(true)
const expand = ref(false)
const paySeconds = ref(15 * 60)
let timer: ReturnType<typeof setInterval> | null = null

const status = computed(() => orderStatus(order.value?.status || 0, order.value?.payStatus))
const dishes = computed(() => order.value?.orderDetailList || [])
const visibleDishes = computed(() => (expand.value ? dishes.value : dishes.value.slice(0, 2)))
const timeout = computed(() => paySeconds.value <= 0)
const payTimeText = computed(() => {
  const minutes = Math.floor(paySeconds.value / 60)
  const seconds = paySeconds.value % 60
  return `${minutes < 10 ? '0' : ''}${minutes}:${seconds < 10 ? '0' : ''}${seconds}`
})
const canCancel = computed(() => {
  const s = order.value?.status
  return s === 1 || s === 2 || s === 3 || s === 4
})
const isFinished = computed(() => order.value?.status === 5)
const isCancelled = computed(() => order.value?.status === 6)
const isRefunded = computed(() => order.value?.status === 6 && order.value?.payStatus === 2)
const addressLine = computed(() =>
  [order.value?.consignee, order.value?.phone].filter(Boolean).join(' ')
)
const expectedTime = computed(() =>
  order.value?.deliveryStatus === 1 ? '立即送出' : displayTime(order.value?.estimatedDeliveryTime)
)

async function load() {
  if (!order.value?.id) return
  loading.value = true
  try {
    order.value = await orderApi.detail(order.value.id)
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
    }
  }, 1000)
}

async function cancelOrder() {
  if (!order.value) return
  const ok = await confirmModal('取消订单', '确定要取消这笔订单吗？')
  if (!ok) return
  try {
    await orderApi.cancel(order.value.id)
    globalThis.uni.showToast({ title: '订单已取消', icon: 'success' })
    await load()
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function reminder() {
  if (!order.value) return
  try {
    await orderApi.reminder(order.value.id)
    globalThis.uni.showToast({ title: '已提醒商家', icon: 'success' })
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function repeatOrder() {
  if (!order.value) return
  try {
    await orderApi.repeat(order.value.id)
    globalThis.uni.showToast({ title: '已加入购物车', icon: 'success' })
    globalThis.uni.switchTab({ url: '/pages/index/index' })
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

function payNow() {
  if (!order.value) return
  globalThis.uni.navigateTo({ url: `/pages/pay/index?orderId=${order.value.id}&orderNumber=${order.value.number}` })
}

function confirmModal(title: string, content: string): Promise<boolean> {
  return new Promise((resolve) => {
    globalThis.uni.showModal({
      title,
      content,
      confirmColor: '#2563eb',
      success: (res) => resolve(Boolean(res.confirm)),
      fail: () => resolve(false)
    })
  })
}

function callShop() {
  globalThis.uni.makePhoneCall({ phoneNumber: DEFAULT_PHONE }).catch?.(() => {})
}

function copyOrderNumber() {
  if (!order.value?.number) return
  globalThis.uni.setClipboardData({ data: order.value.number })
}

onLoad(async (options) => {
  const id = Number(options?.orderId)
  if (!id) {
    globalThis.uni.showToast({ title: '缺少订单参数', icon: 'none' })
    setTimeout(() => globalThis.uni.navigateBack(), 600)
    return
  }
  order.value = { id } as OrderSummary
  await load()
  if (order.value?.status === 1) startTimer()
})

onUnload(() => {
  if (timer) clearInterval(timer)
  timer = null
})
</script>

<template>
  <view class="page detail">
    <app-header title="订单详情" back />

    <view v-if="loading" class="dp-loading"><view class="dp-spinner"></view>正在加载订单</view>

    <template v-else-if="order">
      <view class="detail__status">
        <view class="detail__status-head">
          <view>
            <text class="detail__status-label">{{ status.label }}</text>
            <text v-if="order.status === 1" class="detail__status-hint">
              {{ timeout ? '支付已超时，订单即将取消' : `请在 ${payTimeText} 内完成支付` }}
            </text>
            <text v-else-if="order.status === 2" class="detail__status-hint">已通知商家，等待接单</text>
            <text v-else-if="order.status === 3" class="detail__status-hint">商家已接单，正在备餐</text>
            <text v-else-if="order.status === 4" class="detail__status-hint">骑手正在配送中，请保持电话畅通</text>
            <text v-else-if="isFinished" class="detail__status-hint">订单已完成，期待您的再次光临</text>
            <text v-else-if="isRefunded" class="detail__status-hint">退款已原路退回</text>
            <text v-else-if="isCancelled" class="detail__status-hint">订单已取消</text>
          </view>
          <view class="detail__status-icon">
            <dp-icon :path="ICONS.receipt" :size="30" />
          </view>
        </view>
        <view class="detail__progress">
          <view
            v-for="(step, index) in ['已下单', '商家接单', '配送中', '已完成']"
            :key="step"
            class="detail__step"
            :class="{
              'is-done': order.status === 5 || (order.status >= 3 && index <= 1) || (order.status === 4 && index <= 2),
              'is-active': (order.status === 1 || order.status === 2) && index === 0
            }"
          >
            <view class="detail__dot"></view>
            <text class="detail__step-label">{{ step }}</text>
          </view>
        </view>
      </view>

      <view class="dp-section">
        <view class="detail__store">
          <view class="detail__store-logo">斗</view>
          <text class="detail__store-name">斗破快送</text>
          <status-pill :status="order.status" :pay-status="order.payStatus" />
        </view>
        <view class="detail__dishes">
          <view v-for="dish in visibleDishes" :key="dish.id || dish.name" class="detail__dish">
            <safe-image class="detail__dish-image" :src="dish.image" mode="aspectFill" />
            <view class="detail__dish-info">
              <text class="detail__dish-name">{{ dish.name }}</text>
              <text v-if="dish.dishFlavor" class="detail__dish-flavor">{{ dish.dishFlavor }}</text>
              <text class="detail__dish-amount">×{{ dish.number }}</text>
            </view>
            <text class="dp-price"><text class="unit">￥</text>{{ money(dish.amount) }}</text>
          </view>
        </view>
        <view v-if="dishes.length > 2" class="detail__expand" @tap="expand = !expand">
          <text>{{ expand ? '收起明细' : `展开全部 ${dishes.length} 项` }}</text>
          <dp-icon :path="ICONS.chevronDown" :size="15" class="detail__expand-icon" :class="{ 'is-open': expand }" />
        </view>
        <view class="dp-divider"></view>
        <view class="detail__fee">打包费<span>￥{{ money(order.packAmount) }}</span></view>
        <view class="detail__fee">配送费<span>￥{{ money(0) }}</span></view>
        <view class="detail__total">
          <text>实付</text>
          <text class="dp-price"><text class="unit">￥</text>{{ money(order.amount) }}</text>
        </view>
      </view>

      <view class="dp-section">
        <view class="detail__info-row">
          <text class="detail__info-label">期望时间</text>
          <text class="detail__info-value">{{ expectedTime }}</text>
        </view>
        <view class="detail__info-row detail__info-row--top">
          <text class="detail__info-label">配送地址</text>
          <view class="detail__info-address">
            <text class="detail__info-strong">{{ addressLine }}</text>
            <text class="detail__info-text">{{ order.address }}</text>
          </view>
        </view>
        <view class="dp-divider"></view>
        <view class="detail__info-row">
          <text class="detail__info-label">订单号码</text>
          <view class="detail__copy" @tap="copyOrderNumber">
            <text class="detail__info-value">{{ order.number }}</text>
            <text class="detail__copy-text">复制</text>
          </view>
        </view>
        <view class="detail__info-row">
          <text class="detail__info-label">下单时间</text>
          <text class="detail__info-value">{{ displayTime(order.orderTime) }}</text>
        </view>
        <view class="detail__info-row">
          <text class="detail__info-label">支付方式</text>
          <text class="detail__info-value">{{ order.payMethod === 1 ? '微信支付' : '支付宝' }}</text>
        </view>
        <view class="detail__info-row">
          <text class="detail__info-label">餐具数量</text>
          <text class="detail__info-value">
            {{ order.tablewareStatus === 1 ? '按餐量提供' : `${order.tablewareNumber} 份` }}
          </text>
        </view>
        <view v-if="order.remark" class="detail__info-row">
          <text class="detail__info-label">订单备注</text>
          <text class="detail__info-value">{{ order.remark }}</text>
        </view>
      </view>

      <view class="dp-section detail__contact" @tap="callShop">
        <dp-icon :path="ICONS.phone" :size="18" />
        <text>联系商家</text>
        <dp-icon :path="ICONS.chevronRight" :size="16" class="detail__contact-arrow" />
      </view>
    </template>

    <dp-empty v-else title="未找到订单" desc="返回订单列表重新查看"></dp-empty>

    <view v-if="order && !loading" class="detail__actions">
      <view v-if="canCancel && !timeout" class="dp-btn dp-btn--ghost detail__action" @tap="cancelOrder">
        取消订单
      </view>
      <view v-if="order.status === 1" class="dp-btn detail__action" @tap="payNow">立即支付</view>
      <view v-else-if="order.status === 2" class="dp-btn detail__action" @tap="reminder">提醒商家</view>
      <view v-else-if="order.status !== 7" class="dp-btn detail__action" @tap="repeatOrder">
        再来一单
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.detail {
  min-height: 100vh;
  padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
  background: $canvas;
}

.detail__status {
  margin: 24rpx 28rpx;
  padding: 32rpx 28rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #1e40af, $brand 60%, #3b82f6);
  border-radius: $radius-lg;
  box-shadow: 0 16px 32px rgba(37, 99, 235, 0.22);
}

.detail__status-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.detail__status-label {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
}

.detail__status-hint {
  display: block;
  margin-top: 10rpx;
  font-size: 23rpx;
  opacity: 0.88;
}

.detail__status-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 88rpx;
  height: 88rpx;
  background: rgba(255, 255, 255, 0.16);
  border-radius: 50%;
}

.detail__progress {
  display: flex;
  justify-content: space-between;
  margin-top: 32rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.2);
}

.detail__step {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  font-size: 21rpx;
  opacity: 0.55;

  &.is-active,
  &.is-done {
    opacity: 1;
  }
}

.detail__dot {
  width: 14rpx;
  height: 14rpx;
  background: rgba(255, 255, 255, 0.45);
  border-radius: 50%;

  .is-active &,
  .is-done & {
    background: #ffffff;
    box-shadow: 0 0 0 6rpx rgba(255, 255, 255, 0.22);
  }
}

.detail__store {
  display: flex;
  align-items: center;
  gap: 14rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.detail__store-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52rpx;
  height: 52rpx;
  font-size: 25rpx;
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, $brand-light, $brand);
  border-radius: 14rpx;
}

.detail__store-name {
  flex: 1;
  font-size: 28rpx;
  font-weight: 600;
  color: $ink;
}

.detail__dish {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 18rpx 0;
  border-bottom: 1rpx solid #f8fafc;
}

.detail__dish-image {
  width: 108rpx;
  height: 108rpx;
  border-radius: $radius-sm;
}

.detail__dish-info {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 4rpx;
  min-width: 0;
}

.detail__dish-name {
  font-size: 26rpx;
  font-weight: 500;
  color: $ink;
}

.detail__dish-flavor,
.detail__dish-amount {
  font-size: 21rpx;
  color: $muted;
}

.detail__expand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 18rpx;
  font-size: 23rpx;
  color: $brand;
}

.detail__expand-icon {
  transition: transform 0.2s ease;

  &.is-open {
    transform: rotate(180deg);
  }
}

.detail__fee {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 0;
  font-size: 23rpx;
  color: $muted;

  span {
    color: $ink;
  }
}

.detail__total {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14rpx;
  font-size: 27rpx;
  font-weight: 600;
  color: $ink;
}

.detail__info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  padding: 12rpx 0;

  &--top {
    align-items: flex-start;
  }
}

.detail__info-label {
  flex-shrink: 0;
  font-size: 23rpx;
  color: $muted;
}

.detail__info-value {
  font-size: 24rpx;
  color: $ink;
  text-align: right;
  word-break: break-all;
}

.detail__info-address {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 4rpx;
  text-align: right;
}

.detail__info-strong {
  font-size: 25rpx;
  font-weight: 500;
  color: $ink;
}

.detail__info-text {
  font-size: 23rpx;
  line-height: 1.5;
  color: $muted;
}

.detail__copy {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.detail__copy-text {
  padding: 2rpx 10rpx;
  font-size: 20rpx;
  color: $brand;
  background: $brand-soft;
  border-radius: 4rpx;
}

.detail__contact {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 25rpx;
  color: $brand;
}

.detail__contact-arrow {
  margin-left: auto;
  color: $placeholder;
}

.detail__actions {
  position: fixed;
  bottom: 0;
  left: 0;
  z-index: 40;
  display: flex;
  justify-content: flex-end;
  gap: 20rpx;
  width: 100%;
  margin: 0 auto;
  padding: 18rpx 28rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  border-top: 1rpx solid $line;
}

.detail__action {
  width: 280rpx;
  height: 84rpx;
  font-size: 26rpx;
  border-radius: 999rpx;
}

/* #ifdef H5 */
.detail {
  max-width: 750px;
  margin: 0 auto;
}

.detail__actions {
  right: 0;
  left: 50%;
  width: 100%;
  max-width: 750px;
  transform: translateX(-50%);
}
/* #endif */
</style>
