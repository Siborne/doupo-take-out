<script setup lang="ts">
import DpIcon from './DpIcon.vue'
import { ICONS } from '@/utils/icons'

withDefaults(
  defineProps<{
    show: boolean
    title?: string
    closeable?: boolean
  }>(),
  {
    title: '',
    closeable: true
  }
)

const emit = defineEmits<{
  (e: 'close'): void
}>()
</script>

<template>
  <view v-if="show" class="dp-mask" @tap="emit('close')"></view>
  <view v-if="show" class="dp-sheet dp-sheet__container">
    <view class="dp-sheet__head">
      <text class="dp-sheet__title">{{ title }}</text>
      <view v-if="closeable" class="dp-sheet__close" @tap="emit('close')">
        <dp-icon :path="ICONS.close" :size="16" />
      </view>
    </view>
    <slot></slot>
  </view>
</template>

<style lang="scss" scoped>
.dp-sheet__container {
  right: 0;
  left: 0;
  width: 100%;
  max-width: 750px;
  margin: 0 auto;
  max-height: 85vh;
  overflow-y: auto;
}

.dp-sheet__head {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60rpx;
  margin-bottom: 20rpx;
}

.dp-sheet__title {
  font-size: 30rpx;
  font-weight: 600;
  color: $ink;
}

.dp-sheet__close {
  position: absolute;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56rpx;
  height: 56rpx;
  color: $muted;
  background: $surface-alt;
  border-radius: 50%;
}
</style>
