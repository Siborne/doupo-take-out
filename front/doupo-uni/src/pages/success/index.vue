<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { OrderSummary } from '@/api'
import { orderApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import TabBarLink from '@/components/TabBarLink.vue'
import { ICONS } from '@/utils/icons'
import { displayTime, money } from '@/utils/format'

const orderId = ref(0)
const order = ref<OrderSummary | null>(null)
const arrival = computed(() => (order.value?.estimatedDeliveryTime ? displayTime(order.value.estimatedDeliveryTime) : ''))

onLoad(async (options) => {
  orderId.value = Number(options?.orderId)
  if (!orderId.value) return
  try {
    order.value = await orderApi.detail(orderId.value)
  } catch (e) {
    order.value = null
  }
})

function goHome() {
  globalThis.uni.switchTab({ url: '/pages/index/index' })
}

function goOrder() {
  if (orderId.value) {
    globalThis.uni.redirectTo({ url: `/pages/orderDetails/index?orderId=${orderId.value}` })
  } else {
    globalThis.uni.switchTab({ url: '/pages/orderList/index' })
  }
}
</script>

<template>
  <view class="page success">
    <app-header title="支付成功" back />

    <view class="success__hero">
      <view class="success__badge">
        <dp-icon :path="ICONS.check" :size="42" />
      </view>
      <text class="success__title">支付成功</text>
      <text class="success__desc">商家已收到你的订单，正在备餐中</text>

      <view v-if="order" class="success__card">
        <view class="success__row">
          <text>订单金额</text>
          <text class="success__amount"><text class="unit">￥</text>{{ money(order.amount) }}</text>
        </view>
        <view class="success__row">
          <text>订单号</text>
          <text class="success__mono">{{ order.number }}</text>
        </view>
        <view class="success__row">
          <text>预计送达</text>
          <text>{{ arrival || '商家接单后更新' }}</text>
        </view>
        <view v-if="order.remark" class="success__row">
          <text>订单备注</text>
          <text class="success__remark">{{ order.remark }}</text>
        </view>
      </view>

      <view class="success__actions">
        <tab-bar-link class="dp-btn dp-btn--ghost success__btn" url="/pages/index/index">返回首页</tab-bar-link>
        <view class="dp-btn success__btn" @tap="goOrder">查看订单</view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.success {
  min-height: 100vh;
  background: $canvas;

  &__hero {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 60rpx 40rpx;
  }

  &__badge {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 156rpx;
    height: 156rpx;
    color: #ffffff;
    background: linear-gradient(135deg, #3b82f6, $brand);
    border-radius: 50%;
    box-shadow: 0 20px 40px rgba(37, 99, 235, 0.3);
  }

  &__title {
    margin-top: 30rpx;
    font-size: 42rpx;
    font-weight: 700;
    color: $ink;
  }

  &__desc {
    margin-top: 12rpx;
    font-size: 24rpx;
    color: $muted;
  }

  &__card {
    width: 100%;
    padding: 28rpx;
    margin-top: 50rpx;
    background: $surface;
    border: 1rpx solid $line;
    border-radius: $radius-lg;
    box-shadow: $shadow-sm;
  }

  &__row {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 30rpx;
    padding: 14rpx 0;
    font-size: 24rpx;
    color: $muted;

    > text:last-child {
      max-width: 62%;
      color: $ink;
      text-align: right;
    }
  }

  &__amount {
    font-size: 32rpx;
    font-weight: 700;
    color: $brand !important;

    .unit {
      font-size: 22rpx;
    }
  }

  &__mono {
    font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
    font-size: 22rpx;
  }

  &__remark {
    line-height: 1.5;
  }

  &__actions {
    display: flex;
    gap: 20rpx;
    width: 100%;
    margin-top: 50rpx;
  }

  &__btn {
    flex: 1;
    height: 88rpx;
    border-radius: 999rpx;
  }
}

/* #ifdef H5 */
.success {
  max-width: 750px;
  margin: 0 auto;
}
/* #endif */
</style>
