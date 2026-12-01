<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { imageUrl } from '@/utils/config'

const props = withDefaults(
  defineProps<{
    src?: string | null
    mode?: 'scaleToFill' | 'aspectFit' | 'aspectFill' | 'widthFix'
  }>(),
  { src: '', mode: 'aspectFill' }
)

const failed = ref(false)
const resolved = computed(() => imageUrl(props.src))

watch(
  () => props.src,
  () => {
    failed.value = false
  }
)
</script>

<template>
  <view class="safe-image" :class="{ 'is-placeholder': !resolved || failed }">
    <image
      v-if="resolved && !failed"
      class="safe-image__img"
      :src="resolved"
      :mode="mode"
      @error="failed = true"
    >
      <view class="safe-image__fallback">
        <view class="safe-image__logo">斗</view>
      </view>
    </image>
    <view v-else class="safe-image__placeholder">
      <view class="safe-image__logo">斗</view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.safe-image {
  position: relative;
  overflow: hidden;
  background: $surface-alt;
  border-radius: inherit;

  /* #ifdef MP-WEIXIN */
  width: 100%;
  height: 100%;
  /* #endif */

  &__img {
    width: 100%;
    height: 100%;
  }

  &__placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, $brand-soft, $brand-soft-2);
  }

  &__logo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 44%;
    height: 44%;
    font-size: 26rpx;
    font-weight: 700;
    color: $brand;
    background: rgba(255, 255, 255, 0.86);
    border-radius: 30%;
  }
}
</style>
