<script setup lang="ts">
import { computed } from 'vue'
import DpIcon from './DpIcon.vue'
import { ICONS } from '@/utils/icons'
import { store } from '@/store'

const hasNativeTabBar = store.getters.useNativeTabBar

const props = withDefaults(
  defineProps<{
    active: 'home' | 'order' | 'profile'
  }>(),
  {}
)

const items = [
  { key: 'home', label: '点餐', icon: ICONS.home, path: '/pages/index/index' },
  { key: 'order', label: '订单', icon: ICONS.orders, path: '/pages/orderList/index' },
  { key: 'profile', label: '我的', icon: ICONS.profile, path: '/pages/profile/index' }
] as const

const current = computed(() => props.active)

function go(item: (typeof items)[number]) {
  if (item.key === current.value) return
  if (hasNativeTabBar) {
    globalThis.uni.switchTab({ url: item.path })
  } else {
    globalThis.uni.redirectTo({ url: item.path })
  }
}
</script>

<template>
  <view v-if="!hasNativeTabBar" class="tab-bar">
    <view
      v-for="item in items"
      :key="item.key"
      class="tab-bar__item"
      :class="{ 'is-active': item.key === current }"
      @tap="go(item)"
    >
      <dp-icon :path="item.icon" :size="24" />
      <text class="tab-bar__label">{{ item.label }}</text>
      <view v-if="item.key === current" class="tab-bar__dot"></view>
    </view>
  </view>
  <view class="tab-bar__placeholder"></view>
</template>

<style lang="scss" scoped>
.tab-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 50;
  display: flex;
  justify-content: space-around;
  padding: 12rpx 24rpx calc(12rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  border-top: 1rpx solid $line;
  backdrop-filter: blur(12px);

  &__item {
    position: relative;
    display: flex;
    flex: 1;
    flex-direction: column;
    align-items: center;
    gap: 4rpx;
    padding: 10rpx 0 4rpx;
    color: $placeholder;
    transition: color 0.15s ease;

    &.is-active {
      color: $brand;
    }
  }

  &__label {
    font-size: 21rpx;
    font-weight: 500;
  }

  &__dot {
    position: absolute;
    bottom: 0;
    width: 28rpx;
    height: 4rpx;
    background: $brand;
    border-radius: 999rpx;
  }

  &__placeholder {
    height: calc(110rpx + env(safe-area-inset-bottom));
  }
}

/* #ifdef MP-WEIXIN */
.tab-bar {
  padding-bottom: calc(12rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(12rpx + env(safe-area-inset-bottom));
}
/* #endif */
</style>
