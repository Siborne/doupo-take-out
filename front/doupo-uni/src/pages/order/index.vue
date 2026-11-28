<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { AddressBook, CartItem } from '@/api'
import { addressApi, cartApi, orderApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import DpSheet from '@/components/DpSheet.vue'
import DpEmpty from '@/components/DpEmpty.vue'
import SafeImage from '@/components/SafeImage.vue'
import QuantityControl from '@/components/QuantityControl.vue'
import { ICONS } from '@/utils/icons'
import {
  cartCount,
  cartKey,
  cartQuery,
  cartTotal,
  displayTime,
  formatClock,
  money,
  nowPlus,
  relativeDay,
  toDateTimeValue
} from '@/utils/format'
import { DELIVERY_FEE, PACK_AMOUNT } from '@/utils/config'
import { errorMessage } from '@/utils/request'
import { store } from '@/store'

const DELIVERY_MINUTES = 20
const TABLEWARE_OPTIONS = [1, 2, 3, 4, 5, 6, 8, 10]

const cart = ref<CartItem[]>([])
const loading = ref(true)
const address = ref<AddressBook | null>(null)
const submitting = ref(false)
const showAddressSheet = ref(false)
const addressList = ref<AddressBook[]>([])
const addressLoading = ref(false)
const showTimeSheet = ref(false)
const showTablewareSheet = ref(false)

const draft = reactive({
  deliveryStatus: 1,
  arrival: nowPlus(DELIVERY_MINUTES),
  tablewareStatus: 1,
  tablewareNumber: 0,
  remark: ''
})

interface CheckoutDraft {
  deliveryStatus?: number
  tablewareStatus?: number
  tablewareNumber?: number
  remark?: string
  address?: AddressBook
  addressList?: AddressBook[]
}

function currentDraft(): CheckoutDraft | null {
  return (store.state as any).checkoutDraft || null
}

function syncDraft() {
  store.dispatch('setOrderDraft', {
    deliveryStatus: draft.deliveryStatus,
    tablewareStatus: draft.tablewareStatus,
    tablewareNumber: draft.tablewareNumber,
    remark: draft.remark,
    address: address.value || {},
    addressList: addressList.value
  })
  if (address.value?.id) store.commit('SET_ADDRESS', address.value)
}

const selectedAddress = computed({
  get: () => address.value || ({} as AddressBook),
  set: (item: AddressBook) => {
    if (item?.id) {
      address.value = item
      syncDraft()
    }
  }
})

const totalCount = computed(() => cartCount(cart.value))
const goodsAmount = computed(() => cartTotal(cart.value))
const payable = computed(() => goodsAmount.value + DELIVERY_FEE + PACK_AMOUNT)
const addressText = computed(() => {
  if (!address.value) return '请选择收货地址'
  const a = address.value
  return [a.provinceName, a.cityName, a.districtName, a.detail].filter(Boolean).join('')
})
const arrivalText = computed(() =>
  draft.deliveryStatus === 1
    ? `立即送出 · 约 ${formatClock(nowPlus(DELIVERY_MINUTES))} 送达`
    : `${relativeDay(draft.arrival)} ${formatClock(draft.arrival)}`
)
const tablewareText = computed(() =>
  draft.tablewareStatus === 1 ? '按餐量提供' : `${draft.tablewareNumber} 份餐具`
)
const timeOptions = computed(() => {
  const base = nowPlus(DELIVERY_MINUTES)
  return Array.from({ length: 12 }, (_, index) => {
    const date = new Date(base.getTime() + index * 30 * 60 * 1000)
    return { date, label: `${relativeDay(date)} ${formatClock(date)}` }
  })
})

function requireAddress() {
  if (!address.value?.id) {
    showAddressSheet.value = true
    addressLoading.value = true
    loadAddresses()
    return false
  }
  return true
}

async function loadCart() {
  try {
    cart.value = (await cartApi.list()) || []
    if (!cart.value.length) {
      globalThis.uni.showToast({ title: '购物车为空', icon: 'none' })
      setTimeout(() => globalThis.uni.navigateBack(), 600)
    }
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function loadAddresses() {
  addressLoading.value = true
  try {
    addressList.value = (await addressApi.list()) || []
    if (!address.value) {
      address.value = addressList.value.find((a) => a.isDefault === 1) || addressList.value[0] || null
    }
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    addressLoading.value = false
  }
}

async function loadDefaultAddress() {
  const cached = currentDraft()
  if (cached?.address?.id) {
    address.value = cached.address
    addressList.value = cached.addressList || []
    return
  }
  if (store.state.addressData?.id) {
    address.value = store.state.addressData as AddressBook
    return
  }
  try {
    const data = await addressApi.default()
    if (data?.id) {
      address.value = data
    } else {
      await loadAddresses()
    }
  } catch (e) {
    await loadAddresses()
  }
}

function chooseAddress(item: AddressBook) {
  address.value = item
  showAddressSheet.value = false
  syncDraft()
}

function openAddressPicker() {
  showAddressSheet.value = true
  loadAddresses()
  syncDraft()
}

async function createAddress() {
  showAddressSheet.value = false
  syncDraft()
  globalThis.uni.navigateTo({ url: '/pages/addressEdit/index?from=order' })
}

function chooseTimeNow() {
  draft.deliveryStatus = 1
  draft.arrival = nowPlus(DELIVERY_MINUTES)
  showTimeSheet.value = false
  syncDraft()
}

function chooseTime(date: Date) {
  draft.deliveryStatus = 0
  draft.arrival = date
  showTimeSheet.value = false
  syncDraft()
}

function chooseTableware(value: number) {
  if (value === 1) {
    draft.tablewareStatus = 1
    draft.tablewareNumber = 0
  } else {
    draft.tablewareStatus = 0
    draft.tablewareNumber = value
  }
  showTablewareSheet.value = false
  syncDraft()
}

async function addItem(item: CartItem) {
  try {
    await cartApi.add(cartQuery(item))
    await loadCart()
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function removeItem(item: CartItem) {
  try {
    await cartApi.sub(cartQuery(item))
    await loadCart()
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function submitOrder() {
  if (!cart.value.length) {
    globalThis.uni.showToast({ title: '请先选择菜品', icon: 'none' })
    return
  }
  if (!requireAddress()) {
    globalThis.uni.showToast({ title: '请先选择收货地址', icon: 'none' })
    return
  }
  if (submitting.value) return

  submitting.value = true
  try {
    const result = await orderApi.submit({
      addressBookId: Number(address.value?.id),
      payMethod: 1,
      remark: draft.remark,
      estimatedDeliveryTime: toDateTimeValue(draft.arrival),
      deliveryStatus: draft.deliveryStatus,
      tablewareNumber: draft.tablewareStatus === 1 ? 1 : Number(draft.tablewareNumber || 1),
      tablewareStatus: draft.tablewareStatus,
      packAmount: PACK_AMOUNT,
      amount: Number(payable.value.toFixed(2))
    })
    store.dispatch('clearOrderDraft')
    globalThis.uni.redirectTo({ url: `/pages/pay/index?orderId=${result.id}&orderNumber=${result.orderNumber}` })
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    submitting.value = false
  }
}

function openRemark() {
  syncDraft()
  globalThis.uni.navigateTo({ url: `/pages/remark/index?remark=${encodeURIComponent(draft.remark)}` })
}

onLoad(async () => {
  loading.value = true
  await loadCart()
  await loadDefaultAddress()
  const cached = currentDraft()
  if (cached) {
    if (cached.remark !== undefined) draft.remark = cached.remark
    if (cached.deliveryStatus !== undefined) draft.deliveryStatus = cached.deliveryStatus
    if (cached.tablewareStatus !== undefined) draft.tablewareStatus = cached.tablewareStatus
    if (cached.tablewareNumber !== undefined) draft.tablewareNumber = cached.tablewareNumber
  } else if (store.state.remarkData) {
    draft.remark = store.state.remarkData
  }
  syncDraft()
  loading.value = false
  if (!cart.value.length) {
    setTimeout(() => {
      globalThis.uni.redirectTo({ url: '/pages/index/index' })
    }, 600)
  }
})

defineExpose({ draft, address, selectedAddress })
</script>

<template>
  <view class="page order-page">
    <app-header title="确认订单" back>
      <template #right>
        <text class="order-page__shop">斗破快送</text>
      </template>
    </app-header>

    <view class="order-page__body">
      <view class="address-card" @tap="openAddressPicker">
        <view class="address-card__icon">
          <dp-icon :path="ICONS.pin" :size="22" />
        </view>
        <view class="address-card__content">
          <template v-if="address">
            <view class="address-card__person">
              <text class="address-card__name">{{ address.consignee }}</text>
              <text class="address-card__phone">{{ address.phone }}</text>
              <text v-if="address.isDefault === 1" class="dp-tag">默认</text>
            </view>
            <text class="address-card__address">{{ addressText }}</text>
          </template>
          <template v-else>
            <text class="address-card__empty">请选择收货地址</text>
            <text class="address-card__hint">点击添加或选择常用地址</text>
          </template>
        </view>
        <dp-icon :path="ICONS.chevronRight" :size="18" class="address-card__arrow" />
      </view>

      <view class="dp-section order-card-list">
        <view class="dp-section-title">
          <view class="order-shop">
            <view class="order-shop__logo">斗</view>
            <text>斗破快送</text>
          </view>
          <text class="dp-section-title__hint">{{ totalCount }} 件商品</text>
        </view>
        <view v-if="loading" class="dp-loading"><view class="dp-spinner"></view>加载中</view>
        <view v-else class="order-item" v-for="item in cart" :key="cartKey(item)">
          <safe-image class="order-item__image" :src="item.image" mode="aspectFill" />
          <view class="order-item__info">
            <text class="order-item__name">{{ item.name }}</text>
            <text v-if="item.dishFlavor" class="order-item__flavor">{{ item.dishFlavor }}</text>
            <view class="order-item__bottom">
              <text class="dp-price"><text class="unit">￥</text>{{ money(item.amount) }}</text>
              <quantity-control
                :value="item.number"
                size="sm"
                @add="addItem(item)"
                @remove="removeItem(item)"
              />
            </view>
          </view>
        </view>
      </view>

      <view class="dp-section">
        <view class="dp-section-title">配送信息</view>
        <view class="setting-row" @tap="showTimeSheet = true">
          <view class="setting-row__label">
            <dp-icon :path="ICONS.clock" :size="17" />
            <text>送达时间</text>
          </view>
          <view class="setting-row__value">
            <text>{{ arrivalText }}</text>
            <dp-icon :path="ICONS.chevronRight" :size="16" class="setting-row__arrow" />
          </view>
        </view>
        <view class="setting-row" @tap="showTablewareSheet = true">
          <view class="setting-row__label">
            <dp-icon :path="ICONS.tableware" :size="17" />
            <text>餐具数量</text>
          </view>
          <view class="setting-row__value">
            <text>{{ tablewareText }}</text>
            <dp-icon :path="ICONS.chevronRight" :size="16" class="setting-row__arrow" />
          </view>
        </view>
        <view class="setting-row setting-row--remark" @tap="openRemark">
          <view class="setting-row__label">
            <dp-icon :path="ICONS.note" :size="17" />
            <text>订单备注</text>
          </view>
          <view class="setting-row__value">
            <text :class="{ 'is-placeholder': !draft.remark }">{{ draft.remark || '口味、偏好等要求' }}</text>
            <dp-icon :path="ICONS.chevronRight" :size="16" class="setting-row__arrow" />
          </view>
        </view>
      </view>

      <view class="dp-section">
        <view class="dp-section-title">费用明细</view>
        <view class="fee-row">
          <text>商品金额</text>
          <text class="fee-row__value">￥{{ money(goodsAmount) }}</text>
        </view>
        <view class="fee-row">
          <text>配送费</text>
          <text class="fee-row__value">{{ DELIVERY_FEE === 0 ? '免配送费' : `￥${money(DELIVERY_FEE)}` }}</text>
        </view>
        <view class="fee-row">
          <text>打包费</text>
          <text class="fee-row__value">{{ PACK_AMOUNT === 0 ? '不收取' : `￥${money(PACK_AMOUNT)}` }}</text>
        </view>
        <view class="dp-divider"></view>
        <view class="fee-row fee-row--total">
          <text>合计</text>
          <text class="dp-price"><text class="unit">￥</text>{{ money(payable) }}</text>
        </view>
      </view>

      <view class="dp-section order-policy">
        <dp-icon :path="ICONS.info" :size="16" />
        <text>下单后商家会尽快接单。支付成功后可在「订单」中查看配送进度。</text>
      </view>
    </view>

    <view class="checkout-bar safe-bottom">
      <view class="checkout-bar__left">
        <text class="checkout-bar__label">合计</text>
        <text class="checkout-bar__amount"><text class="unit">￥</text>{{ money(payable) }}</text>
        <text class="checkout-bar__hint">含配送费</text>
      </view>
      <view
        class="dp-btn checkout-bar__btn"
        :class="{ 'is-disabled': submitting || !cart.length }"
        @tap="!submitting && submitOrder()"
      >
        {{ submitting ? '提交中...' : '提交订单' }}
      </view>
    </view>

    <dp-sheet :show="showAddressSheet" title="选择收货地址" @close="showAddressSheet = false">
      <view v-if="addressLoading" class="dp-loading"><view class="dp-spinner"></view>正在加载</view>
      <view v-else-if="addressList.length" class="address-list">
        <view
          v-for="item in addressList"
          :key="item.id"
          class="address-list__item"
          @tap="chooseAddress(item)"
        >
          <view class="address-list__main">
            <view class="address-list__head">
              <text class="address-list__name">{{ item.consignee }}</text>
              <text class="address-list__phone">{{ item.phone }}</text>
              <text v-if="item.isDefault === 1" class="dp-tag">默认</text>
            </view>
            <text class="address-list__detail">
              {{ [item.provinceName, item.cityName, item.districtName, item.detail].filter(Boolean).join('') }}
            </text>
          </view>
          <dp-icon
            v-if="address?.id === item.id"
            :path="ICONS.check"
            :size="20"
            class="address-list__check"
          />
        </view>
      </view>
      <dp-empty v-else title="还没有收货地址" desc="添加地址后即可下单"></dp-empty>
      <view class="dp-btn address-list__add" @tap="createAddress">新增收货地址</view>
    </dp-sheet>

    <dp-sheet :show="showTimeSheet" title="选择送达时间" @close="showTimeSheet = false">
      <view class="time-last">
        <view
          class="time-option"
          :class="{ 'is-active': draft.deliveryStatus === 1 }"
          @tap="chooseTimeNow"
        >
          <view class="time-option__info">
            <text class="time-option__label">立即送出</text>
            <text class="time-option__hint">预计 {{ formatClock(nowPlus(DELIVERY_MINUTES)) }} 送达</text>
          </view>
          <text v-if="draft.deliveryStatus === 1" class="dp-tag">已选</text>
        </view>
        <view
          v-for="option in timeOptions"
          :key="option.label"
          class="time-option"
          @tap="chooseTime(option.date)"
        >
          <view class="time-option__info">
            <text class="time-option__label">{{ option.label }}</text>
            <text class="time-option__hint">准时送到，新鲜出炉</text>
          </view>
          <dp-icon
            v-if="draft.deliveryStatus === 0 && formatClock(draft.arrival) === formatClock(option.date)"
            :path="ICONS.check"
            :size="20"
            class="time-option__check"
          />
        </view>
      </view>
    </dp-sheet>

    <dp-sheet :show="showTablewareSheet" title="选择餐具数量" @close="showTablewareSheet = false">
      <view class="tableware">
        <text class="tableware__hint">为减少浪费，建议按需选择餐具数量</text>
        <view class="tableware__options">
          <view
            class="tableware__option"
            :class="{ 'is-active': draft.tablewareStatus === 1 }"
            @tap="chooseTableware(1)"
          >
            按餐量提供
          </view>
          <view
            v-for="value in TABLEWARE_OPTIONS"
            :key="value"
            class="tableware__option"
            :class="{
              'is-active': draft.tablewareStatus === 0 && draft.tablewareNumber === value
            }"
            @tap="chooseTableware(value)"
          >
            {{ value }} 份
          </view>
        </view>
      </view>
    </dp-sheet>
  </view>
</template>

<style lang="scss" scoped>
.order-page {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
  background: $canvas;

  &__shop {
    font-size: 23rpx;
    color: rgba(255, 255, 255, 0.88);
  }

  &__body {
    padding: 24rpx 28rpx;
  }
}

.address-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 28rpx 24rpx;
  margin-bottom: 24rpx;
  background: linear-gradient(135deg, #ffffff 0%, #f5f9ff 100%);
  border: 1rpx solid $line;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;

  &__icon {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    width: 72rpx;
    height: 72rpx;
    color: #ffffff;
    background: linear-gradient(135deg, $brand-light, $brand);
    border-radius: 20rpx;
  }

  &__content {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 8rpx;
    min-width: 0;
  }

  &__person {
    display: flex;
    align-items: center;
    gap: 12rpx;
  }

  &__name {
    font-size: 28rpx;
    font-weight: 600;
    color: $ink;
  }

  &__phone {
    font-size: 23rpx;
    color: $muted;
  }

  &__address {
    font-size: 24rpx;
    line-height: 1.5;
    color: $text;
  }

  &__empty {
    font-size: 28rpx;
    font-weight: 600;
    color: $ink;
  }

  &__hint {
    font-size: 22rpx;
    color: $muted;
  }

  &__arrow {
    flex-shrink: 0;
    color: $placeholder;
  }
}

.order-shop {
  display: flex;
  align-items: center;
  gap: 14rpx;

  &__logo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52rpx;
    height: 52rpx;
    font-size: 26rpx;
    font-weight: 700;
    color: #ffffff;
    background: linear-gradient(135deg, $brand-light, $brand);
    border-radius: 14rpx;
  }
}

.order-item {
  display: flex;
  gap: 18rpx;
  padding: 16rpx 0;
  border-top: 1rpx solid #f1f5f9;

  &__image {
    flex-shrink: 0;
    width: 120rpx;
    height: 120rpx;
    background: $surface-alt;
    border-radius: $radius-sm;
  }

  &__info {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 6rpx;
    min-width: 0;
  }

  &__name {
    overflow: hidden;
    font-size: 26rpx;
    font-weight: 500;
    color: $ink;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__flavor {
    font-size: 21rpx;
    color: $muted;
  }

  &__bottom {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: auto;
  }
}

.setting-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 84rpx;
  border-bottom: 1rpx solid #f1f5f9;

  &:last-child {
    border-bottom: 0;
  }

  &__label {
    display: flex;
    align-items: center;
    gap: 12rpx;
    font-size: 25rpx;
    color: $text;
  }

  &__value {
    display: flex;
    align-items: center;
    gap: 8rpx;
    max-width: 62%;
    overflow: hidden;
    font-size: 24rpx;
    color: $ink;
    text-overflow: ellipsis;
    white-space: nowrap;

    .is-placeholder {
      color: $placeholder;
    }
  }

  &__arrow {
    color: $placeholder;
  }
}

.fee-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12rpx 0;
  font-size: 24rpx;
  color: $muted;

  &__value {
    color: $ink;
  }

  &--total {
    font-size: 26rpx;
    color: $ink;
  }
}

.order-policy {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  padding: 22rpx;
  font-size: 22rpx;
  line-height: 1.6;
  color: $muted;
  background: $brand-soft;
  border: 0;
}

.checkout-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  margin: 0 auto;
  padding: 18rpx 28rpx calc(18rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  border-top: 1rpx solid $line;
  border-radius: 0;
  backdrop-filter: blur(12px);

  &__left {
    display: flex;
    align-items: baseline;
    gap: 10rpx;
  }

  &__label {
    font-size: 24rpx;
    color: $muted;
  }

  &__amount {
    font-size: 46rpx;
    font-weight: 700;
    color: $brand;

    .unit {
      font-size: 24rpx;
    }
  }

  &__hint {
    font-size: 21rpx;
    color: $placeholder;
  }

  &__btn {
    width: 300rpx;
    height: 88rpx;
    border-radius: 999rpx;
  }
}

.address-list {
  &__item {
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 22rpx 0;
    border-bottom: 1rpx solid #f1f5f9;
  }

  &__main {
    flex: 1;
    min-width: 0;
  }

  &__head {
    display: flex;
    align-items: center;
    gap: 12rpx;
    margin-bottom: 6rpx;
  }

  &__name {
    font-size: 27rpx;
    font-weight: 600;
    color: $ink;
  }

  &__phone {
    font-size: 23rpx;
    color: $muted;
  }

  &__detail {
    display: block;
    font-size: 23rpx;
    line-height: 1.5;
    color: $muted;
  }

  &__check {
    color: $brand;
  }

  &__add {
    margin-top: 24rpx;
  }
}

.time-last {
  max-height: 55vh;
  overflow-y: auto;
}

.time-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f1f5f9;

  &__info {
    display: flex;
    flex-direction: column;
    gap: 4rpx;
  }

  &__label {
    font-size: 26rpx;
    font-weight: 500;
    color: $ink;
  }

  &__hint {
    font-size: 21rpx;
    color: $muted;
  }

  &__check {
    color: $brand;
  }
}

.tableware {
  &__hint {
    display: block;
    margin-bottom: 22rpx;
    font-size: 23rpx;
    color: $muted;
  }

  &__options {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16rpx;
  }

  &__option {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 80rpx;
    font-size: 25rpx;
    color: $text;
    background: $surface-alt;
    border: 2rpx solid transparent;
    border-radius: $radius-sm;

    &.is-active {
      font-weight: 600;
      color: $brand;
      background: $brand-soft;
      border-color: $brand;
    }
  }
}

/* #ifdef H5 */
.order-page {
  max-width: 750px;
  margin: 0 auto;
}

.checkout-bar {
  right: 0;
  left: 50%;
  width: 100%;
  max-width: 750px;
  transform: translateX(-50%);
}

.checkout-bar__btn {
  width: 220rpx;
}
/* #endif */
</style>
