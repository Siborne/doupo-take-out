<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Dish } from '@/api'
import { money, parseFlavors } from '@/utils/format'
import { imageUrl } from '@/utils/config'
import DpSheet from './DpSheet.vue'

const props = defineProps<{
  show: boolean
  dish: Dish | null
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'confirm', flavor: string): void
}>()

const selected = ref<Record<string, string>>({})

const groups = computed(() => {
  if (!props.dish) return []
  return (props.dish.flavors || []).map((f) => ({
    name: f.name,
    options: parseFlavors(f.value)
  }))
})

watch(
  () => props.dish,
  (dish) => {
    const next: Record<string, string> = {}
    if (dish) {
      for (const group of dish.flavors || []) {
        const options = parseFlavors(group.value)
        if (options.length) next[group.name] = options[0]
      }
    }
    selected.value = next
  },
  { immediate: true }
)

const flavorText = computed(() =>
  groups.value
    .filter((g) => selected.value[g.name])
    .map((g) => `${g.name}:${selected.value[g.name]}`)
    .join(',')
)

function choose(name: string, value: string) {
  selected.value = { ...selected.value, [name]: value }
}
</script>

<template>
  <dp-sheet :show="show" :title="dish?.name || '选择规格'" @close="emit('close')">
    <view v-if="dish" class="spec">
      <view class="spec__hero">
        <image class="spec__image" :src="imageUrl(dish.image)" mode="aspectFill" />
        <view class="spec__meta">
          <text class="spec__name">{{ dish.name }}</text>
          <text class="spec__desc dp-line-clamp-2">{{ dish.description || '现做现送，口感更佳' }}</text>
          <text class="dp-price"><text class="unit">￥</text>{{ money(dish.price) }}</text>
        </view>
      </view>
      <view v-for="group in groups" :key="group.name" class="spec__group">
        <text class="spec__label">{{ group.name }}</text>
        <view class="spec__options">
          <view
            v-for="option in group.options"
            :key="option"
            class="spec__option"
            :class="{ 'is-active': selected[group.name] === option }"
            @tap="choose(group.name, option)"
          >
            {{ option }}
          </view>
        </view>
      </view>
      <view class="spec__footer">
        <view class="spec__summary">
          <text class="spec__summary-label">已选</text>
          <text class="spec__summary-value">{{ flavorText || '默认口味' }}</text>
        </view>
        <view class="dp-btn spec__confirm" @tap="emit('confirm', flavorText || '默认')">加入购物车</view>
      </view>
    </view>
  </dp-sheet>
</template>

<style lang="scss" scoped>
.spec {
  &__hero {
    display: flex;
    gap: 22rpx;
    padding-bottom: 26rpx;
    border-bottom: 1rpx solid $line;
  }

  &__image {
    flex-shrink: 0;
    width: 168rpx;
    height: 168rpx;
    background: $surface-alt;
    border-radius: $radius-md;
  }

  &__meta {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 10rpx;
    justify-content: center;
    min-width: 0;
  }

  &__name {
    font-size: 32rpx;
    font-weight: 600;
    color: $ink;
  }

  &__desc {
    font-size: 23rpx;
    line-height: 1.5;
    color: $muted;
  }

  &__group {
    padding: 26rpx 0;
    border-bottom: 1rpx solid #f1f5f9;
  }

  &__label {
    display: block;
    margin-bottom: 16rpx;
    font-size: 27rpx;
    font-weight: 600;
    color: $ink;
  }

  &__options {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
  }

  &__option {
    height: 68rpx;
    padding: 0 26rpx;
    font-size: 26rpx;
    line-height: 68rpx;
    color: $text;
    background: $surface-alt;
    border: 2rpx solid transparent;
    border-radius: $radius-sm;
    transition: all 0.15s ease;

    &.is-active {
      font-weight: 600;
      color: $brand;
      background: $brand-soft;
      border-color: $brand;
    }
  }

  &__footer {
    display: flex;
    align-items: center;
    gap: 24rpx;
    padding-top: 28rpx;
  }

  &__summary {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 6rpx;
    min-width: 0;
  }

  &__summary-label {
    font-size: 22rpx;
    color: $muted;
  }

  &__summary-value {
    overflow: hidden;
    font-size: 24rpx;
    color: $ink;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__confirm {
    width: 320rpx;
  }
}
</style>
