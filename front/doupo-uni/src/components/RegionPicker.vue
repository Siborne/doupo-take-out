<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { codeToText, regionData } from 'element-china-area-data'
import DpSheet from './DpSheet.vue'

export interface RegionOption {
  value: string
  label: string
  children?: RegionOption[]
}

const props = defineProps<{
  show: boolean
  codes?: string[] | null
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'confirm', codes: string[]): void
}>()

const provinces = regionData as RegionOption[]
const provinceIndex = ref(0)
const cityIndex = ref(0)
const districtIndex = ref(0)

const cities = computed<RegionOption[]>(() => provinces[provinceIndex.value]?.children || [])
const districts = computed<RegionOption[]>(() => cities.value[cityIndex.value]?.children || [])

watch(
  () => props.show,
  (show) => {
    if (!show) return
    const codes = props.codes || []
    if (codes.length === 3) {
      const p = provinces.findIndex((item) => item.value === codes[0])
      provinceIndex.value = p >= 0 ? p : 0
      const c = cities.value.findIndex((item) => item.value === codes[1])
      cityIndex.value = c >= 0 ? c : 0
      const d = districts.value.findIndex((item) => item.value === codes[2])
      districtIndex.value = d >= 0 ? d : 0
    }
  }
)

function chooseProvince(index: number) {
  provinceIndex.value = index
  cityIndex.value = 0
  districtIndex.value = 0
}

function chooseCity(index: number) {
  cityIndex.value = index
  districtIndex.value = 0
}

function confirm() {
  const p = provinces[provinceIndex.value]
  const c = cities.value[cityIndex.value]
  const d = districts.value[districtIndex.value]
  emit('confirm', [p?.value || '', c?.value || '', d?.value || ''].filter(Boolean))
}

function textOf(code: string) {
  return (codeToText as Record<string, string>)[code] || ''
}

function provinceName(code: string) {
  return provinces.find((item) => item.value === code)?.label || textOf(code)
}
</script>

<template>
  <dp-sheet :show="show" title="选择所在地区" @close="emit('close')">
    <view class="region">
      <view class="region__crumbs">
        <text>{{ provinceName(provinces[provinceIndex]?.value) || '省份' }}</text>
        <text class="region__divider">/</text>
        <text>{{ cities[cityIndex]?.label || '城市' }}</text>
        <text class="region__divider">/</text>
        <text>{{ districts[districtIndex]?.label || '区县' }}</text>
      </view>
      <view class="region__cols">
        <scroll-view class="region__col" scroll-y>
          <view
            v-for="(item, index) in provinces"
            :key="item.value"
            class="region__item"
            :class="{ 'is-active': index === provinceIndex }"
            @tap="chooseProvince(index)"
          >
            {{ item.label }}
          </view>
        </scroll-view>
        <scroll-view class="region__col" scroll-y>
          <view
            v-for="(item, index) in cities"
            :key="item.value"
            class="region__item"
            :class="{ 'is-active': index === cityIndex }"
            @tap="chooseCity(index)"
          >
            {{ item.label }}
          </view>
        </scroll-view>
        <scroll-view class="region__col" scroll-y>
          <view
            v-for="(item, index) in districts"
            :key="item.value"
            class="region__item"
            :class="{ 'is-active': index === districtIndex }"
            @tap="districtIndex = index"
          >
            {{ item.label }}
          </view>
        </scroll-view>
      </view>
      <view class="dp-btn region__confirm" @tap="confirm">确认选择</view>
    </view>
  </dp-sheet>
</template>

<style lang="scss" scoped>
.region {
  &__crumbs {
    display: flex;
    flex-wrap: wrap;
    gap: 6rpx;
    padding: 0 0 18rpx;
    font-size: 23rpx;
    color: $brand;
  }

  &__divider {
    color: $placeholder;
  }

  &__cols {
    display: flex;
    height: 50vh;
    border: 1rpx solid $line;
    border-radius: $radius-md;
    overflow: hidden;
  }

  &__col {
    flex: 1;
    height: 100%;
    background: $surface;

    & + & {
      border-left: 1rpx solid $line;
    }
  }

  &__item {
    padding: 20rpx 12rpx;
    font-size: 23rpx;
    line-height: 1.4;
    color: $muted;
    text-align: center;

    &.is-active {
      font-weight: 600;
      color: $brand;
      background: $brand-soft;
    }
  }

  &__confirm {
    width: 100%;
    margin-top: 22rpx;
    border-radius: 999rpx;
  }
}
</style>
