<script setup lang="ts">
import DpIcon from './DpIcon.vue'
import { ICONS } from '@/utils/icons'

withDefaults(
  defineProps<{
    value: number
    disabled?: boolean
    size?: 'sm' | 'md'
  }>(),
  {
    disabled: false,
    size: 'md'
  }
)

const emit = defineEmits<{
  (e: 'add'): void
  (e: 'remove'): void
}>()
</script>

<template>
  <view class="quantity" :class="`quantity--${size}`">
    <view v-if="value > 0" class="quantity__btn quantity__btn--minus" @tap.stop="emit('remove')">
      <dp-icon :path="ICONS.minus" :size="size === 'sm' ? 13 : 15" />
    </view>
    <text v-if="value > 0" class="quantity__value">{{ value }}</text>
    <view
      class="quantity__btn quantity__btn--plus"
      :class="{ 'is-disabled': disabled }"
      @tap.stop="!disabled && emit('add')"
    >
      <dp-icon :path="ICONS.plus" :size="size === 'sm' ? 13 : 15" />
    </view>
  </view>
</template>

<style lang="scss" scoped>
.quantity {
  display: flex;
  align-items: center;
  gap: 10rpx;

  &__btn {
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    transition: transform 0.12s ease;

    &:active {
      transform: scale(0.9);
    }
  }

  &__btn--plus {
    width: 48rpx;
    height: 48rpx;
    color: #ffffff;
    background: $brand;
    box-shadow: 0 6px 14px rgba(37, 99, 235, 0.28);

    &.is-disabled {
      background: #cbd5e1;
      box-shadow: none;
    }
  }

  &__btn--minus {
    width: 48rpx;
    height: 48rpx;
    color: $brand;
    background: $brand-soft;
  }

  &__value {
    min-width: 30rpx;
    font-size: 26rpx;
    font-weight: 600;
    color: $ink;
    text-align: center;
  }

  &--sm {
    gap: 8rpx;

    .quantity__btn--plus,
    .quantity__btn--minus {
      width: 42rpx;
      height: 42rpx;
    }

    .quantity__value {
      min-width: 24rpx;
      font-size: 24rpx;
    }
  }
}
</style>
