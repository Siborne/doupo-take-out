<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import AppHeader from '@/components/AppHeader.vue'
import { store } from '@/store'
import { errorMessage } from '@/utils/request'

const MAX = 50
const QUICK_TAGS = ['少放辣', '不要葱', '不要香菜', '放门口', '多放餐具', '尽快送达']

const remark = ref('')
const saving = ref(false)
const count = computed(() => remark.value.length)

function toggleTag(tag: string) {
  const next = remark.value.includes(tag)
    ? remark.value.split('，').filter((item) => item !== tag).join('，')
    : [...remark.value.split('，').filter(Boolean), tag].join('，')
  remark.value = next.slice(0, MAX)
}

async function save() {
  if (saving.value) return
  saving.value = true
  try {
    const draft = (store.state as any).checkoutDraft || {}
    await store.dispatch('setOrderDraft', { ...draft, remark: remark.value })
    store.commit('SET_REMARK', remark.value)
    globalThis.uni.showToast({ title: '备注已保存', icon: 'success' })
    setTimeout(() => globalThis.uni.navigateBack(), 400)
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    saving.value = false
  }
}

onLoad((options) => {
  const preset = options?.remark ? decodeURIComponent(options.remark) : ''
  remark.value = preset
})
</script>

<template>
  <view class="page remark">
    <app-header title="订单备注" back />

    <view class="remark__body">
      <view class="dp-section">
        <view class="dp-section-title">
          <text>口味与配送要求</text>
          <text class="dp-section-title__hint">{{ count }}/{{ MAX }}</text>
        </view>
        <textarea
          v-model="remark"
          class="remark__textarea"
          maxlength="50"
          placeholder="无接触配送可将商品放门口或前台，有其他要求也可以写在这里"
          placeholder-class="remark__placeholder"
        />
      </view>

      <view class="dp-section">
        <view class="dp-section-title">快捷备注</view>
        <view class="remark__tags">
          <view
            v-for="tag in QUICK_TAGS"
            :key="tag"
            class="remark__tag"
            :class="{ 'is-active': remark.includes(tag) }"
            @tap="toggleTag(tag)"
          >
            {{ tag }}
          </view>
        </view>
      </view>
    </view>

    <view class="remark__footer">
      <view class="dp-btn remark__save" :class="{ 'is-disabled': saving }" @tap="save">
        {{ saving ? '保存中...' : '完成' }}
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.remark {
  min-height: 100vh;
  padding-bottom: calc(150rpx + env(safe-area-inset-bottom));
  background: $canvas;

  &__body {
    padding: 24rpx 28rpx;
  }

  &__textarea {
    width: 100%;
    height: 240rpx;
    padding: 22rpx;
    font-size: 25rpx;
    line-height: 1.6;
    color: $ink;
    background: $surface-alt;
    border-radius: $radius-md;
  }

  &__placeholder {
    color: $placeholder;
    font-size: 24rpx;
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
  }

  &__tag {
    display: flex;
    align-items: center;
    height: 64rpx;
    padding: 0 24rpx;
    font-size: 23rpx;
    color: $text;
    background: $surface-alt;
    border: 2rpx solid transparent;
    border-radius: 999rpx;

    &.is-active {
      font-weight: 600;
      color: $brand;
      background: $brand-soft;
      border-color: $brand;
    }
  }

  &__footer {
    position: fixed;
    bottom: 0;
    left: 0;
    width: 100%;
    margin: 0 auto;
    padding: 18rpx 28rpx calc(18rpx + env(safe-area-inset-bottom));
    background: #ffffff;
    border-top: 1rpx solid $line;
  }

  &__save {
    width: 100%;
    height: 88rpx;
    border-radius: 999rpx;
  }
}

/* #ifdef H5 */
.remark {
  max-width: 750px;
  margin: 0 auto;
}

.remark__footer {
  right: 0;
  left: 50%;
  width: 100%;
  max-width: 750px;
  transform: translateX(-50%);
}
/* #endif */
</style>
