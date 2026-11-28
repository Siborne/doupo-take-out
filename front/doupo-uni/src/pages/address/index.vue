<script setup lang="ts">
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import type { AddressBook } from '@/api'
import { addressApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import DpEmpty from '@/components/DpEmpty.vue'
import { ICONS } from '@/utils/icons'
import { errorMessage } from '@/utils/request'

const list = ref<AddressBook[]>([])
const loading = ref(true)
const picking = ref(false)

function fullAddress(item: AddressBook) {
  return [item.provinceName, item.cityName, item.districtName, item.detail].filter(Boolean).join('')
}

async function load() {
  loading.value = true
  try {
    list.value = (await addressApi.list()) || []
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    loading.value = false
  }
}

async function setDefault(item: AddressBook) {
  if (!item.id || item.isDefault === 1) return
  try {
    await addressApi.setDefault(item.id)
    globalThis.uni.showToast({ title: '已设为默认地址', icon: 'success' })
    await load()
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

function choose(item: AddressBook) {
  if (!picking.value || !item.id) return
  const pages = globalThis.getCurrentPages()
  const prev = pages[pages.length - 2] as any
  if (prev?.$vm) prev.$vm.selectedAddress = item
  globalThis.uni.navigateBack()
}

function edit(item: AddressBook) {
  globalThis.uni.navigateTo({ url: `/pages/addressEdit/index?id=${item.id}` })
}

function create() {
  globalThis.uni.navigateTo({ url: '/pages/addressEdit/index' })
}

async function remove(item: AddressBook) {
  const ok = await new Promise<boolean>((resolve) => {
    globalThis.uni.showModal({
      title: '删除地址',
      content: '确定要删除这个收货地址吗？',
      confirmColor: '#2563eb',
      success: (res) => resolve(Boolean(res.confirm)),
      fail: () => resolve(false)
    })
  })
  if (!ok || !item.id) return
  try {
    await addressApi.remove(item.id)
    await load()
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

onLoad((options) => {
  picking.value = options?.pick === '1'
})

onShow(() => load())
</script>

<template>
  <view class="page address">
    <app-header :title="picking ? '选择收货地址' : '地址管理'" back />

    <view class="address__body">
      <view v-if="loading" class="dp-loading"><view class="dp-spinner"></view>正在加载</view>
      <view
        v-for="item in list"
        :key="item.id"
        class="address-item"
        @tap="choose(item)"
      >
        <view class="address-item__head">
          <view class="address-item__person">
            <text class="address-item__name">{{ item.consignee }}</text>
            <text class="address-item__phone">{{ item.phone }}</text>
            <text v-if="item.label" class="dp-tag">{{ item.label }}</text>
          </view>
          <view class="address-item__edit" @tap.stop="edit(item)">
            <dp-icon :path="ICONS.edit" :size="16" />
          </view>
        </view>
        <text class="address-item__text">{{ fullAddress(item) }}</text>
        <view class="address-item__foot">
          <view
            class="address-item__default"
            :class="{ 'is-active': item.isDefault === 1 }"
            @tap.stop="setDefault(item)"
          >
            <view class="address-item__radio">
              <dp-icon v-if="item.isDefault === 1" :path="ICONS.check" :size="11" />
            </view>
            <text>设为默认地址</text>
          </view>
          <view class="address-item__delete" @tap.stop="remove(item)">
            <dp-icon :path="ICONS.trash" :size="15" />
            <text>删除</text>
          </view>
        </view>
      </view>
      <dp-empty
        v-if="!loading && !list.length"
        :icon="ICONS.pin"
        title="还没有收货地址"
        desc="添加一个常用地址，下单更快捷"
      />
    </view>

    <view class="address__footer">
      <view class="dp-btn address__add" @tap="create">
        <dp-icon :path="ICONS.plus" :size="18" />
        <text>新增收货地址</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.address {
  min-height: 100vh;
  padding-bottom: calc(150rpx + env(safe-area-inset-bottom));
  background: $canvas;

  &__body {
    padding: 24rpx 28rpx;
  }

  &__footer {
    position: fixed;
    bottom: 0;
    left: 0;
    width: 100%;
    margin: 0 auto;
    padding: 18rpx 28rpx calc(18rpx + env(safe-area-inset-bottom));
    background: #ffffff;
    border-top: 1rpx solid $line;
  }

  &__add {
    gap: 10rpx;
    width: 100%;
    height: 88rpx;
    border-radius: 999rpx;
  }
}

.address-item {
  padding: 26rpx;
  margin-bottom: 22rpx;
  background: $surface;
  border: 1rpx solid $line;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;

  &__head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    margin-bottom: 12rpx;
  }

  &__person {
    display: flex;
    flex-wrap: wrap;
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

  &__edit {
    padding: 6rpx;
    color: $placeholder;
  }

  &__text {
    display: block;
    font-size: 25rpx;
    line-height: 1.6;
    color: $text;
    word-break: break-all;
  }

  &__foot {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 20rpx;
    margin-top: 20rpx;
    border-top: 1rpx solid #f1f5f9;
  }

  &__default {
    display: flex;
    align-items: center;
    gap: 8rpx;
    font-size: 22rpx;
    color: $muted;

    &.is-active {
      color: $brand;
    }
  }

  &__radio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 32rpx;
    height: 32rpx;
    border: 2rpx solid $line;
    border-radius: 50%;

    .is-active & {
      color: #ffffff;
      background: $brand;
      border-color: $brand;
    }
  }

  &__delete {
    display: flex;
    align-items: center;
    gap: 4rpx;
    font-size: 22rpx;
    color: $placeholder;
  }
}

/* #ifdef H5 */
.address {
  max-width: 750px;
  margin: 0 auto;
}

.address__footer {
  right: 0;
  left: 50%;
  width: 100%;
  max-width: 750px;
  transform: translateX(-50%);
}
/* #endif */
</style>
