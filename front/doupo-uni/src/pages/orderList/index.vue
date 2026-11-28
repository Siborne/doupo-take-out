<script setup lang="ts">
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import type { OrderSummary } from '@/api'
import { orderApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import OrderCard from '@/components/OrderCard.vue'
import DpEmpty from '@/components/DpEmpty.vue'
import BottomNav from '@/components/BottomNav.vue'
import TabBarLink from '@/components/TabBarLink.vue'
import { ICONS } from '@/utils/icons'
import { errorMessage } from '@/utils/request'

const TABS = [
  { label: '全部', value: 0 },
  { label: '待付款', value: 1 },
  { label: '待接单', value: 2 },
  { label: '配送中', value: 4 },
  { label: '已完成', value: 5 }
]

const activeStatus = ref(0)
const orders = ref<OrderSummary[]>([])
const page = ref(1)
const pageSize = 10
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

async function load(reset = false) {
  if (loading.value) return
  if (reset) {
    page.value = 1
    finished.value = false
    orders.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const data = await orderApi.history(page.value, pageSize, activeStatus.value)
    const records = data?.records || []
    orders.value = page.value === 1 ? records : orders.value.concat(records)
    total.value = Number(data?.total || 0)
    finished.value = orders.value.length >= total.value || records.length < pageSize
    page.value += 1
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    loading.value = false
    globalThis.uni.stopPullDownRefresh()
  }
}

function switchTab(status: number) {
  if (activeStatus.value === status) return
  activeStatus.value = status
  load(true)
}

function openOrder(id: number) {
  globalThis.uni.navigateTo({ url: `/pages/orderDetails/index?orderId=${id}` })
}

async function repeat(id: number) {
  try {
    await orderApi.repeat(id)
    globalThis.uni.showToast({ title: '已加入购物车', icon: 'success' })
    setTimeout(() => globalThis.uni.switchTab({ url: '/pages/index/index' }), 500)
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function cancel(id: number) {
  const ok = await new Promise<boolean>((resolve) => {
    globalThis.uni.showModal({
      title: '取消订单',
      content: '确定要取消这笔订单吗？',
      confirmColor: '#2563eb',
      success: (res) => resolve(Boolean(res.confirm)),
      fail: () => resolve(false)
    })
  })
  if (!ok) return
  try {
    await orderApi.cancel(id)
    globalThis.uni.showToast({ title: '订单已取消', icon: 'success' })
    load(true)
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function reminder(id: number) {
  try {
    await orderApi.reminder(id)
    globalThis.uni.showToast({ title: '已提醒商家', icon: 'success' })
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

function pay(id: number) {
  globalThis.uni.navigateTo({ url: `/pages/pay/index?orderId=${id}` })
}

function goIndex() {
  globalThis.uni.switchTab({ url: '/pages/index/index' })
}

onLoad(() => load(true))
onShow(() => {
  if (orders.value.length) load(true)
})
onPullDownRefresh(() => load(true))
onReachBottom(() => load(false))
</script>

<template>
  <view class="page order-list">
    <app-header title="我的订单" />

    <scroll-view class="order-list__tabs" scroll-x :show-scrollbar="false">
      <view class="order-list__tab-row">
        <view
          v-for="tab in TABS"
          :key="tab.value"
          class="order-list__tab"
          :class="{ 'is-active': activeStatus === tab.value }"
          @tap="switchTab(tab.value)"
        >
          {{ tab.label }}
        </view>
      </view>
    </scroll-view>

    <view class="order-list__body">
      <order-card
        v-for="item in orders"
        :key="item.id"
        :order="item"
        actions
        @open="openOrder"
        @repeat="repeat"
        @cancel="cancel"
        @reminder="reminder"
        @pay="pay"
      />

      <view v-if="loading" class="dp-loading"><view class="dp-spinner"></view>加载中</view>

      <dp-empty
        v-if="!loading && !orders.length"
        :icon="ICONS.receipt"
        :title="activeStatus ? '该状态下暂无订单' : '还没有订单'"
        desc="去点一份热乎的招牌菜吧"
      >
        <tab-bar-link class="dp-btn order-list__empty-btn" url="/pages/index/index">去点餐</tab-bar-link>
      </dp-empty>

      <view v-if="!loading && finished && orders.length" class="order-list__end">已经到底啦</view>
    </view>

    <bottom-nav active="order" />
  </view>
</template>

<style lang="scss" scoped>
.order-list {
  min-height: 100vh;
  background: $canvas;

  &__tabs {
    width: 100%;
    white-space: nowrap;
    background: $surface;
    border-bottom: 1rpx solid $line;
  }

  &__tab-row {
    display: flex;
    padding: 0 18rpx;
  }

  &__tab {
    position: relative;
    flex-shrink: 0;
    padding: 24rpx 26rpx;
    font-size: 26rpx;
    color: $muted;

    &.is-active {
      font-weight: 600;
      color: $brand;

      &::after {
        position: absolute;
        bottom: 8rpx;
        left: 50%;
        width: 36rpx;
        height: 6rpx;
        content: '';
        background: $brand;
        border-radius: 999rpx;
        transform: translateX(-50%);
      }
    }
  }

  &__body {
    padding: 24rpx 28rpx 40rpx;
  }

  &__empty-btn {
    width: 280rpx;
    height: 76rpx;
    margin-top: 28rpx;
    border-radius: 999rpx;
  }

  &__end {
    padding: 30rpx 0;
    font-size: 22rpx;
    color: $placeholder;
    text-align: center;
  }
}

/* #ifdef H5 */
.order-list {
  max-width: 750px;
  margin: 0 auto;
}

.order-list__tabs {
  display: flex;
  justify-content: center;
}
/* #endif */
</style>
