<script setup lang="ts">
defineProps<{
  path: string
  size?: number | string
}>()
</script>

<template>
  <svg
    class="dp-icon"
    viewBox="0 0 24 24"
    fill="none"
    xmlns="http://www.w3.org/2000/svg"
    :style="{ width: typeof size === 'number' ? `${size}px` : size || '24px' }"
    aria-hidden="true"
  >
    <path
      :d="path"
      fill="none"
      stroke="currentColor"
      stroke-width="1.8"
      stroke-linecap="round"
      stroke-linejoin="round"
    />
  </svg>
</template>

<style scoped>
.dp-icon {
  display: block;
  width: 24px;
  height: auto;
  color: currentColor;
}
</style>
