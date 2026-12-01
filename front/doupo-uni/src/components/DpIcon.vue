<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  path: string
  size?: number | string
}>()

function toMaskUrl(path: string) {
  const svg =
    `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" ` +
    `stroke="black" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">` +
    `<path d="${path}"/></svg>`
  return `url("data:image/svg+xml,${encodeURIComponent(svg)}")`
}

const iconStyle = computed(() => {
  const dimension = typeof props.size === 'number' ? `${props.size}px` : props.size || '24px'
  return {
    width: dimension,
    height: dimension,
    '-webkit-mask-image': toMaskUrl(props.path),
    'mask-image': toMaskUrl(props.path)
  }
})
</script>

<template>
  <view class="dp-icon" :style="iconStyle" aria-hidden="true"></view>
</template>

<style scoped>
.dp-icon {
  display: inline-block;
  flex-shrink: 0;
  vertical-align: middle;
  background-color: currentColor;
  -webkit-mask-repeat: no-repeat;
  mask-repeat: no-repeat;
  -webkit-mask-position: center;
  mask-position: center;
  -webkit-mask-size: contain;
  mask-size: contain;
}
</style>
