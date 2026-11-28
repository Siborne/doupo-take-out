<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Setmeal } from '@/api'
import { catalogApi } from '@/api'
import { money } from '@/utils/format'
import { imageUrl } from '@/utils/config'
import DpSheet from './DpSheet.vue'

const props = defineProps<{
  show: boolean
  setmeal: Setmeal | null
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'confirm'): void
}>()

const dishes = ref<any[]>([])
const loading = ref(false)

watch(
  [() => props.show, () => props.setmeal],
  async ([show, setmeal]: [boolean, Setmeal | null]) => {
    dishes.value = []
    if (!setmeal || !show) return
    loading.value = true
    try {
      dishes.value = (await catalogApi.setmealDishes(setmeal.id)) || []
    } catch (e) {
      dishes.value = []
    } finally {
      loading.value = false
    }
  },
  { immediate: true }
)

const title = computed(() => props.setmeal?.name || '套餐详情')
</script>

<template>
  <dp-sheet :show="show" :title="title" @close="emit('close')">
    <view v-if="setmeal" class="setmeal">
      <view class="setmeal__hero">
        <image class="setmeal__image" :src="imageUrl(setmeal.image)" mode="aspectFill" />
        <view class="setmeal__meta">
          <text class="setmeal__name">{{ setmeal.name }}</text>
          <text class="setmeal__desc dp-line-clamp-2">{{ setmeal.description || '搭配均衡，一份满足' }}</text>
          <text class="dp-price"><text class="unit">￥</text>{{ money(setmeal.price) }}</text>
        </view>
      </view>
      <view class="setmeal__list">
        <view v-if="loading" class="dp-loading"><view class="dp-spinner"></view>加载套餐内容</view>
        <view v-for="(dish, index) in dishes" :key="index" class="setmeal__item">
          <image class="setmeal__thumb" :src="imageUrl(dish.image)" mode="aspectFill" />
          <view class="setmeal__item-info">
            <text class="setmeal__item-name">{{ dish.name }}</text>
            <text class="setmeal__item-desc dp-line-clamp-1">{{ dish.description || '精选食材' }}</text>
          </view>
          <text class="setmeal__copies">x{{ dish.copies }}</text>
        </view>
        <view v-if="!loading && dishes.length === 0" class="setmeal__empty">套餐内容暂未录入</view>
      </view>
      <view class="dp-btn setmeal__confirm" @tap="emit('confirm')">加入购物车</view>
    </view>
  </dp-sheet>
</template>

<style lang="scss" scoped>
.setmeal {
  &__hero {
    display: flex;
    gap: 22rpx;
    padding-bottom: 24rpx;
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

  &__list {
    max-height: 50vh;
    padding: 18rpx 0;
    overflow-y: auto;
  }

  &__item {
    display: flex;
    align-items: center;
    gap: 18rpx;
    padding: 16rpx 0;
  }

  &__thumb {
    width: 100rpx;
    height: 100rpx;
    background: $surface-alt;
    border-radius: $radius-sm;
  }

  &__item-info {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 8rpx;
    min-width: 0;
  }

  &__item-name {
    font-size: 27rpx;
    font-weight: 500;
    color: $ink;
  }

  &__item-desc {
    font-size: 22rpx;
    color: $muted;
  }

  &__copies {
    font-size: 24rpx;
    color: $muted;
  }

  &__empty {
    padding: 40rpx 0;
    font-size: 24rpx;
    color: $muted;
    text-align: center;
  }

  &__confirm {
    width: 100%;
    margin-top: 12rpx;
  }
}
</style>
