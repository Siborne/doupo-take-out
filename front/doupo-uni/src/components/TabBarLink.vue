<script setup lang="ts">
withDefaults(
  defineProps<{
    url: string
    openType?: 'navigateTo' | 'redirectTo' | 'switchTab' | 'reLaunch'
  }>(),
  { openType: 'switchTab' }
)
</script>

<template>
  <!-- #ifdef MP-WEIXIN -->
  <navigator :url="url" :open-type="openType" class="tab-link">
    <slot></slot>
  </navigator>
  <!-- #endif -->
  <!-- #ifndef MP-WEIXIN -->
  <view class="tab-link" @tap="globalThis.uni.redirectTo({ url })">
    <slot></slot>
  </view>
  <!-- #endif -->
</template>

<style scoped>
.tab-link {
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
