<script setup lang="ts">
import DpIcon from './DpIcon.vue'
import { ICONS } from '@/utils/icons'

withDefaults(
  defineProps<{
    title?: string
    desc?: string
    icon?: string
  }>(),
  {
    title: '暂无数据',
    desc: '',
    icon: ICONS.orders
  }
)
</script>

<template>
  <view class="dp-empty">
    <view class="dp-empty__icon">
      <dp-icon :path="icon" :size="48" />
    </view>
    <text class="dp-empty__title">{{ title }}</text>
    <text v-if="desc" class="dp-empty__desc">{{ desc }}</text>
    <slot></slot>
  </view>
</template>
