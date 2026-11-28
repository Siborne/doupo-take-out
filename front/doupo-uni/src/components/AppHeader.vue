<script setup lang="ts">
import { ref } from 'vue'
import { getCurrentInstance } from 'vue'
import DpIcon from './DpIcon.vue'
import { ICONS } from '@/utils/icons'

withDefaults(
  defineProps<{
    title?: string
    back?: boolean
    transparent?: boolean
    fixed?: boolean
  }>(),
  {
    title: '',
    back: false,
    transparent: false,
    fixed: true
  }
)

const emit = defineEmits<{
  (e: 'back'): void
}>()

const statusBarHeight = ref(20)
const navHeight = ref(44)

function initMetrics() {
  const system: any = globalThis.uni.getSystemInfoSync()
  statusBarHeight.value = system.statusBarHeight || 0
  // #ifdef MP-WEIXIN
  try {
    const menu = globalThis.uni.getMenuButtonBoundingClientRect()
    if (menu && menu.height) {
      navHeight.value = (menu.top - statusBarHeight.value) * 2 + menu.height
    }
  } catch (e) {
    // keep default height
  }
  // #endif
}

const instance = getCurrentInstance()
initMetrics()
instance?.proxy?.$nextTick(initMetrics)

function goBack() {
  emit('back')
  const pages = globalThis.getCurrentPages()
  if (pages.length > 1) {
    globalThis.uni.navigateBack()
  } else {
    globalThis.uni.reLaunch({ url: '/pages/index/index' })
  }
}

defineExpose({ statusBarHeight, navHeight })
</script>

<template>
  <view
    class="app-header"
    :class="{ 'is-fixed': fixed, 'is-transparent': transparent }"
    :style="{ paddingTop: `${statusBarHeight}px` }"
  >
    <view class="app-header__inner" :style="{ height: `${navHeight}px` }">
      <view class="app-header__side">
        <view v-if="back" class="app-header__back" @tap="goBack">
          <dp-icon :path="ICONS.chevronLeft" :size="20" />
        </view>
        <slot v-else name="left"></slot>
      </view>
      <view class="app-header__title">
        <slot>
          <text>{{ title }}</text>
        </slot>
      </view>
      <view class="app-header__side app-header__side--right">
        <slot name="right"></slot>
      </view>
    </view>
  </view>
  <view v-if="fixed" :style="{ height: `${statusBarHeight + navHeight}px` }"></view>
</template>

<style lang="scss" scoped>
.app-header {
  position: relative;
  z-index: 40;
  width: 100%;
  background: $brand;
  box-shadow: 0 4px 20px rgba(37, 99, 235, 0.16);

  &.is-fixed {
    position: fixed;
    top: 0;
    right: 0;
    left: 0;
  }

  &.is-transparent {
    background: transparent;
    box-shadow: none;
  }

  &__inner {
    position: relative;
    display: flex;
    align-items: center;
    padding: 0 24rpx;
  }

  &__side {
    display: flex;
    align-items: center;
    min-width: 88rpx;

    &--right {
      justify-content: flex-end;
    }
  }

  &__back {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 72rpx;
    height: 72rpx;
    color: #ffffff;
    background: rgba(255, 255, 255, 0.16);
    border-radius: 50%;
  }

  &__title {
    position: absolute;
    left: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    height: 100%;
    font-size: 32rpx;
    font-weight: 600;
    color: #ffffff;
    transform: translateX(-50%);
    white-space: nowrap;
  }

  .is-transparent &__back {
    background: rgba(255, 255, 255, 0.22);
  }
}
</style>
