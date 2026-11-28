<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import type { AddressBook } from '@/api'
import { addressApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import DpIcon from '@/components/DpIcon.vue'
import RegionPicker from '@/components/RegionPicker.vue'
import { codeToText } from 'element-china-area-data'
import { ICONS } from '@/utils/icons'
import { errorMessage } from '@/utils/request'

const LABELS = [
  { name: '家', value: '家' },
  { name: '公司', value: '公司' },
  { name: '学校', value: '学校' },
  { name: '其他', value: '其他' }
]

const id = ref<number | null>(null)
const saving = ref(false)
const isDefault = ref(true)
const form = reactive({
  consignee: '',
  sex: '1',
  phone: '',
  provinceCode: '',
  provinceName: '',
  cityCode: '',
  cityName: '',
  districtCode: '',
  districtName: '',
  detail: '',
  label: '家'
})

const regionText = computed(() => {
  if (!region.value.length) return ''
  return region.value.map((item) => item.name).join(' / ')
})

const region = ref<Array<{ code: string; name: string }>>([])
const showRegion = ref(false)

function pickRegion() {
  showRegion.value = true
}

function onRegionConfirm(codes: string[]) {
  const text = codeToText as Record<string, string>
  region.value = codes.map((code) => ({ code, name: text[code] || '' }))
  showRegion.value = false
}

function chooseLabel(label: string) {
  form.label = label
}

async function load() {
  if (!id.value) return
  try {
    const data = await addressApi.detail(id.value)
    if (!data) return
    Object.assign(form, data, { label: data.label || '家' })
    isDefault.value = data.isDefault === 1
    region.value = [
      { code: data.provinceCode || '', name: data.provinceName || '' },
      { code: data.cityCode || '', name: data.cityName || '' },
      { code: data.districtCode || '', name: data.districtName || '' }
    ].filter((item) => item.name)
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

function validate() {
  if (!form.consignee.trim()) return '请填写联系人姓名'
  if (!/^1\d{10}$/.test(form.phone.trim())) return '请输入正确的手机号'
  if (!region.value.length) return '请选择省市区'
  if (!form.detail.trim()) return '请填写详细地址'
  return ''
}

async function save() {
  const error = validate()
  if (error) {
    globalThis.uni.showToast({ title: error, icon: 'none' })
    return
  }
  if (saving.value) return
  saving.value = true
  const payload: AddressBook = {
    consignee: form.consignee.trim(),
    sex: form.sex,
    phone: form.phone.trim(),
    provinceCode: region.value[0]?.code || '',
    provinceName: region.value[0]?.name || '',
    cityCode: region.value[1]?.code || '',
    cityName: region.value[1]?.name || '',
    districtCode: region.value[2]?.code || '',
    districtName: region.value[2]?.name || '',
    detail: form.detail.trim(),
    label: form.label
  }
  try {
    if (id.value) {
      await addressApi.update({ ...payload, id: id.value })
      if (isDefault.value) await addressApi.setDefault(id.value)
    } else {
      await addressApi.create(payload)
    }
    globalThis.uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => globalThis.uni.navigateBack(), 500)
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    saving.value = false
  }
}

async function remove() {
  if (!id.value) return
  const ok = await new Promise<boolean>((resolve) => {
    globalThis.uni.showModal({
      title: '删除地址',
      content: '确定要删除该地址吗？',
      confirmColor: '#2563eb',
      success: (res) => resolve(Boolean(res.confirm)),
      fail: () => resolve(false)
    })
  })
  if (!ok) return
  try {
    await addressApi.remove(id.value)
    globalThis.uni.showToast({ title: '已删除', icon: 'success' })
    setTimeout(() => globalThis.uni.navigateBack(), 400)
  } catch (e) {
    globalThis.uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

onLoad((options) => {
  if (options?.id) {
    id.value = Number(options.id)
    load()
  }
})
</script>

<template>
  <view class="page address-edit">
    <app-header :title="id ? '编辑收货地址' : '新增收货地址'" back />

    <view class="address-edit__body">
      <view class="dp-section">
        <view class="edit-row">
          <text class="edit-row__label">联系人</text>
          <input
            v-model="form.consignee"
            class="edit-row__input"
            maxlength="12"
            placeholder="请填写收货人姓名"
            placeholder-class="edit-placeholder"
          />
          <view class="edit-gender">
            <view
              class="edit-gender__item"
              :class="{ 'is-active': form.sex === '1' }"
              @tap="form.sex = '1'"
            >
              先生
            </view>
            <view
              class="edit-gender__item"
              :class="{ 'is-active': form.sex === '0' }"
              @tap="form.sex = '0'"
            >
              女士
            </view>
          </view>
        </view>
        <view class="edit-row">
          <text class="edit-row__label">手机号</text>
          <input
            v-model="form.phone"
            class="edit-row__input"
            type="number"
            maxlength="11"
            placeholder="请填写收货人手机号"
            placeholder-class="edit-placeholder"
          />
        </view>
        <view class="edit-row" @tap="pickRegion">
          <text class="edit-row__label">所在地区</text>
          <text class="edit-row__value" :class="{ 'is-placeholder': !regionText }">
            {{ regionText || '请选择省 / 市 / 区' }}
          </text>
          <dp-icon :path="ICONS.chevronRight" :size="16" class="edit-row__arrow" />
        </view>
        <view class="edit-row edit-row--textarea">
          <text class="edit-row__label">详细地址</text>
          <textarea
            v-model="form.detail"
            class="edit-row__textarea"
            maxlength="200"
            placeholder="街道、门牌号等，精确到门牌号"
            placeholder-class="edit-placeholder"
          />
        </view>
      </view>

      <view class="dp-section">
        <view class="dp-section-title">地址标签</view>
        <view class="edit-labels">
          <view
            v-for="label in LABELS"
            :key="label.value"
            class="edit-labels__item"
            :class="{ 'is-active': form.label === label.value }"
            @tap="chooseLabel(label.value)"
          >
            {{ label.name }}
          </view>
        </view>
      </view>

      <view class="dp-section edit-default" @tap="isDefault = !isDefault">
        <view class="edit-default__info">
          <text class="edit-default__title">设为默认地址</text>
          <text class="edit-default__desc">下单时优先使用该地址</text>
        </view>
        <view class="switch" :class="{ 'is-on': isDefault }">
          <view class="switch__dot"></view>
        </view>
      </view>

      <view v-if="id" class="edit-delete" @tap="remove">
        <dp-icon :path="ICONS.trash" :size="16" />
        <text>删除该地址</text>
      </view>
    </view>

    <view class="address-edit__footer">
      <view class="dp-btn address-edit__save" :class="{ 'is-disabled': saving }" @tap="save">
        {{ saving ? '保存中...' : '保存地址' }}
      </view>
    </view>

    <region-picker
      :show="showRegion"
      :codes="region.map((item) => item.code)"
      @close="showRegion = false"
      @confirm="onRegionConfirm"
    />
  </view>
</template>

<style lang="scss" scoped>
.address-edit {
  min-height: 100vh;
  padding-bottom: calc(150rpx + env(safe-area-inset-bottom));
  background: $canvas;

  &__body {
    padding: 24rpx 28rpx;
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

.edit-row {
  display: flex;
  align-items: center;
  gap: 18rpx;
  min-height: 92rpx;
  border-bottom: 1rpx solid #f1f5f9;

  &:last-child {
    border-bottom: 0;
  }

  &--textarea {
    align-items: flex-start;
    padding: 22rpx 0;
  }

  &__label {
    flex-shrink: 0;
    width: 130rpx;
    font-size: 25rpx;
    color: $text;
  }

  &__input {
    flex: 1;
    font-size: 25rpx;
    color: $ink;
  }

  &__value {
    flex: 1;
    font-size: 25rpx;
    color: $ink;

    &.is-placeholder {
      color: $placeholder;
    }
  }

  &__arrow {
    color: $placeholder;
  }

  &__textarea {
    flex: 1;
    height: 120rpx;
    font-size: 25rpx;
    line-height: 1.6;
    color: $ink;
  }
}

.edit-gender {
  display: flex;
  gap: 8rpx;

  &__item {
    height: 50rpx;
    padding: 0 18rpx;
    font-size: 21rpx;
    line-height: 50rpx;
    color: $muted;
    background: $surface-alt;
    border-radius: 999rpx;

    &.is-active {
      font-weight: 600;
      color: $brand;
      background: $brand-soft;
    }
  }
}

.edit-labels {
  display: flex;
  gap: 16rpx;

  &__item {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 104rpx;
    height: 68rpx;
    font-size: 24rpx;
    color: $text;
    background: $surface-alt;
    border: 2rpx solid transparent;
    border-radius: $radius-sm;

    &.is-active {
      font-weight: 600;
      color: $brand;
      background: $brand-soft;
      border-color: $brand;
    }
  }
}

.edit-default {
  display: flex;
  align-items: center;
  justify-content: space-between;

  &__info {
    display: flex;
    flex-direction: column;
    gap: 6rpx;
  }

  &__title {
    font-size: 26rpx;
    font-weight: 500;
    color: $ink;
  }

  &__desc {
    font-size: 21rpx;
    color: $muted;
  }
}

.switch {
  position: relative;
  width: 86rpx;
  height: 50rpx;
  background: #cbd5e1;
  border-radius: 999rpx;
  transition: background 0.2s ease;

  &.is-on {
    background: $brand;
  }

  &__dot {
    position: absolute;
    top: 5rpx;
    left: 5rpx;
    width: 40rpx;
    height: 40rpx;
    background: #ffffff;
    border-radius: 50%;
    box-shadow: 0 2px 6px rgba(15, 23, 42, 0.2);
    transition: transform 0.2s ease;

    .is-on & {
      transform: translateX(36rpx);
    }
  }
}

.edit-delete {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 22rpx;
  font-size: 24rpx;
  color: $danger;
}

/* #ifdef H5 */
.address-edit {
  max-width: 750px;
  margin: 0 auto;
}

.address-edit__footer {
  right: 0;
  left: 50%;
  width: 100%;
  max-width: 750px;
  transform: translateX(-50%);
}
/* #endif */
</style>
