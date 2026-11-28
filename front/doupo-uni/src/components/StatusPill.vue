<script setup lang="ts">
import { computed } from 'vue'
import { orderStatus } from '@/utils/format'

const props = withDefaults(
  defineProps<{
    status: number
    payStatus?: number
  }>(),
  { payStatus: undefined }
)

const current = computed(() => orderStatus(props.status, props.payStatus))
</script>

<template>
  <text class="status-pill" :class="`status-pill--${current.tone}`">{{ current.label }}</text>
</template>

<style lang="scss" scoped>
.status-pill {
  display: inline-flex;
  align-items: center;
  height: 44rpx;
  padding: 0 16rpx;
  font-size: 22rpx;
  font-weight: 500;
  border-radius: 999rpx;
}

.status-pill--brand {
  color: $brand;
  background: $brand-soft;
}

.status-pill--success {
  color: $success;
  background: $success-soft;
}

.status-pill--danger {
  color: $danger;
  background: $danger-soft;
}

.status-pill--muted {
  color: $muted;
  background: #f1f5f9;
}
</style>
