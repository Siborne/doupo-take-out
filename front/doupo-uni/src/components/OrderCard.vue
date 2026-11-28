<script setup lang="ts">
import { computed } from 'vue'
import type { OrderSummary } from '@/api'
import { displayTime, money, orderDishCount } from '@/utils/format'
import { imageUrl } from '@/utils/config'
import StatusPill from './StatusPill.vue'

const props = defineProps<{
  order: OrderSummary
  actions?: boolean
}>()

const emit = defineEmits<{
  (e: 'open', id: number): void
  (e: 'repeat', id: number): void
  (e: 'cancel', id: number): void
  (e: 'reminder', id: number): void
  (e: 'pay', id: number): void
}>()

const dishes = computed(() => props.order.orderDetailList || [])
const count = computed(() => orderDishCount(props.order))
const address = computed(() => props.order.address || '')
const canCancel = computed(() => props.order.status === 1 || props.order.status === 2)
const canPay = computed(() => props.order.status === 1)
</script>

<template>
  <view class="order-card" @tap="emit('open', order.id)">
    <view class="order-card__head">
      <view class="order-card__shop">
        <view class="order-card__logo">斗</view>
        <view class="order-card__info">
          <text class="order-card__name">斗破快送</text>
          <text class="order-card__time">{{ displayTime(order.orderTime) }}</text>
        </view>
      </view>
      <status-pill :status="order.status" :pay-status="order.payStatus" />
    </view>

    <view class="order-card__dishes">
      <image
        v-for="dish in dishes.slice(0, 3)"
        :key="dish.id || dish.name"
        class="order-card__thumb"
        :src="imageUrl(dish.image)"
        mode="aspectFill"
      />
      <view v-if="dishes.length > 3" class="order-card__more">+{{ dishes.length - 3 }}</view>
      <view class="order-card__summary">
        <text class="order-card__count">共 {{ count }} 件</text>
        <text class="order-card__amount"><text class="unit">￥</text>{{ money(order.amount) }}</text>
      </view>
    </view>

    <text v-if="address" class="order-card__address">{{ address }}</text>

    <view v-if="actions" class="order-card__actions">
      <view
        v-if="order.status === 2"
        class="order-card__btn order-card__btn--ghost"
        @tap.stop="emit('reminder', order.id)"
      >
        催单
      </view>
      <view
        v-if="canCancel"
        class="order-card__btn order-card__btn--ghost"
        @tap.stop="emit('cancel', order.id)"
      >
        取消订单
      </view>
      <view v-if="canPay" class="order-card__btn" @tap.stop="emit('pay', order.id)">去支付</view>
      <view
        v-else-if="order.status === 5 || order.status === 6"
        class="order-card__btn"
        @tap.stop="emit('repeat', order.id)"
      >
        再来一单
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.order-card {
  padding: 28rpx;
  margin-bottom: 24rpx;
  background: $surface;
  border: 1rpx solid $line;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;
  transition: transform 0.15s ease;

  &:active {
    transform: scale(0.995);
  }

  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__shop {
    display: flex;
    align-items: center;
    gap: 18rpx;
  }

  &__logo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64rpx;
    height: 64rpx;
    font-size: 30rpx;
    font-weight: 700;
    color: #ffffff;
    background: linear-gradient(135deg, $brand-light, $brand);
    border-radius: 18rpx;
  }

  &__info {
    display: flex;
    flex-direction: column;
    gap: 6rpx;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 600;
    color: $ink;
  }

  &__time {
    font-size: 22rpx;
    color: $muted;
  }

  &__dishes {
    display: flex;
    align-items: center;
    gap: 14rpx;
    padding: 24rpx 0;
    margin-top: 16rpx;
    border-top: 1rpx solid #f1f5f9;
  }

  &__thumb {
    width: 104rpx;
    height: 104rpx;
    background: $surface-alt;
    border-radius: $radius-md;
  }

  &__more {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 56rpx;
    height: 104rpx;
    font-size: 24rpx;
    color: $muted;
  }

  &__summary {
    display: flex;
    flex: 1;
    flex-direction: column;
    align-items: flex-end;
    gap: 8rpx;
    margin-left: auto;
  }

  &__count {
    font-size: 23rpx;
    color: $muted;
  }

  &__amount {
    font-size: 32rpx;
    font-weight: 700;
    color: $ink;

    .unit {
      font-size: 22rpx;
    }
  }

  &__address {
    display: block;
    padding: 14rpx 18rpx;
    overflow: hidden;
    font-size: 23rpx;
    color: $muted;
    text-overflow: ellipsis;
    white-space: nowrap;
    background: $surface-alt;
    border-radius: $radius-sm;
  }

  &__actions {
    display: flex;
    justify-content: flex-end;
    gap: 16rpx;
    margin-top: 22rpx;
  }

  &__btn {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 64rpx;
    padding: 0 28rpx;
    font-size: 24rpx;
    font-weight: 600;
    color: #ffffff;
    background: $brand;
    border-radius: 999rpx;
  }

  &__btn--ghost {
    color: $text;
    background: $surface;
    border: 1rpx solid $line;
  }
}
</style>
