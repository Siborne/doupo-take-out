<script setup lang="ts">
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import { ICONS } from '@/utils/icons'

function retry() {
  const pages = globalThis.getCurrentPages()
  if (pages.length > 1) {
    globalThis.uni.navigateBack()
  } else {
    globalThis.uni.switchTab({ url: '/pages/index/index' })
  }
}
</script>

<template>
  <view class="page offline">
    <app-header title="网络异常" back />
    <view class="offline__body">
      <view class="offline__icon">
        <dp-icon :path="ICONS.wifiOff" :size="56" />
      </view>
      <text class="offline__title">网络连接失败</text>
      <text class="offline__desc">请检查网络设置，或确认后端服务已启动</text>
      <view class="dp-btn offline__btn" @tap="retry">
        <dp-icon :path="ICONS.refresh" :size="18" />
        <text>重新加载</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.offline {
  min-height: 100vh;
  background: $canvas;

  &__body {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 120rpx 40rpx;
  }

  &__icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 180rpx;
    height: 180rpx;
    color: $brand;
    background: $brand-soft;
    border-radius: 50%;
  }

  &__title {
    margin-top: 30rpx;
    font-size: 36rpx;
    font-weight: 700;
    color: $ink;
  }

  &__desc {
    margin-top: 12rpx;
    font-size: 24rpx;
    line-height: 1.6;
    color: $muted;
    text-align: center;
  }

  &__btn {
    gap: 10rpx;
    width: 320rpx;
    height: 88rpx;
    margin-top: 50rpx;
    border-radius: 999rpx;
  }
}

/* #ifdef H5 */
.offline {
  max-width: 750px;
  margin: 0 auto;
}
/* #endif */
</style>
