<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    url: string
    openType?: 'navigateTo' | 'redirectTo' | 'reLaunch'
  }>(),
  { openType: 'redirectTo' }
)

const href = computed(() => props.url)

function go() {
  if (props.openType === 'navigateTo') {
    uni.navigateTo({ url: href.value })
  } else if (props.openType === 'reLaunch') {
    uni.reLaunch({ url: href.value })
  } else {
    uni.redirectTo({ url: href.value })
  }
}
</script>

<template>
  <view class="tab-link" @tap="go">
    <slot></slot>
  </view>
</template>

<style scoped>
.tab-link {
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
