<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShow, onUnload } from '@dcloudio/uni-app'
import type { CartItem, Category, Dish, Setmeal } from '@/api'
import { cartApi, catalogApi, userApi } from '@/api'
import DpIcon from '@/components/DpIcon.vue'
import DpEmpty from '@/components/DpEmpty.vue'
import DpSheet from '@/components/DpSheet.vue'
import SpecSheet from '@/components/SpecSheet.vue'
import SetmealSheet from '@/components/SetmealSheet.vue'
import QuantityControl from '@/components/QuantityControl.vue'
import BottomNav from '@/components/BottomNav.vue'
import SafeImage from '@/components/SafeImage.vue'
import { ICONS } from '@/utils/icons'
import {
  amount,
  cartCount,
  cartKey,
  cartQuery,
  cartTotal,
  money,
  matchesCategory
} from '@/utils/format'
import { gotoWechatAuthorize, h5AutoLogin } from '@/utils/auth'
import { errorMessage } from '@/utils/request'
import { store as appStore } from '@/store'
import {
  DEFAULT_PHONE,
  DELIVERY_FEE,
  SHOP_DESCRIPTION,
  SHOP_NAME,
  SHOP_TAGLINE
} from '@/utils/config'

const loading = ref(true)
const refreshing = ref(false)
const dishCategories = ref<Category[]>([])
const setmealCategories = ref<Category[]>([])
const activeCategoryId = ref<number>(0)
const menuMode = ref<'dish' | 'setmeal'>('dish')
const dishes = ref<Dish[]>([])
const setmeals = ref<Setmeal[]>([])
const menuLoading = ref(false)
const cart = ref<CartItem[]>([])
const shopStatus = ref(0)
const keyword = ref('')
const showCart = ref(false)
const showSpec = ref(false)
const showSetmeal = ref(false)
const activeDish = ref<Dish | null>(null)
const activeSetmeal = ref<Setmeal | null>(null)
const adding = ref(false)
const loginModal = ref(false)
const loginLoading = ref(false)
const searchFocus = ref(false)
const menuOffset = ref(320)
const statusBarHeight = ref(20)
const listScrollTop = ref(0)

const heroStyle = computed(() => {
  // 品牌区在左侧，与右上角胶囊按钮处于同一行，只需避开状态栏
  const top = statusBarHeight.value + 6
  return { paddingTop: `${top}px` }
})

function initSafeArea() {
  try {
    const info: any = typeof uni.getWindowInfo === 'function' ? uni.getWindowInfo() : uni.getSystemInfoSync()
    statusBarHeight.value = Number(info.statusBarHeight) || 0
  } catch (e) {
    statusBarHeight.value = 20
  }
}

const filteredDishes = computed(() => {
  const q = keyword.value.trim()
  if (!q) return dishes.value
  return dishes.value.filter((d) => d.name.includes(q) || (d.description || '').includes(q))
})

const filteredSetmeals = computed(() => {
  const q = keyword.value.trim()
  if (!q) return setmeals.value
  return setmeals.value.filter((s) => s.name.includes(q) || (s.description || '').includes(q))
})

const dishQuantities = computed(() => {
  const map: Record<string, number> = {}
  for (const item of cart.value) {
    if (item.dishId) map[String(item.dishId)] = (map[String(item.dishId)] || 0) + item.number
  }
  return map
})

const setmealQuantities = computed(() => {
  const map: Record<string, number> = {}
  for (const item of cart.value) {
    if (item.setmealId) map[String(item.setmealId)] = (map[String(item.setmealId)] || 0) + item.number
  }
  return map
})

const totalCount = computed(() => cartCount(cart.value))
const totalPrice = computed(() => cartTotal(cart.value))
const visibleCategories = computed(() =>
  menuMode.value === 'dish' ? dishCategories.value : setmealCategories.value
)

const activeCategory = computed(() =>
  visibleCategories.value.find((c) => c.id === activeCategoryId.value)
)
const isOpen = computed(() => shopStatus.value === 1)
const loggedIn = computed(() => Boolean(appStore.state.token))

let menuObserver: any = null

function measureMenu() {
  // #ifdef MP-WEIXIN
  menuOffset.value = 0
  return
  // #endif
  setTimeout(() => {
    uni
      .createSelectorQuery()
      .select('#home-menu')
      .boundingClientRect((rect: any) => {
        if (rect?.top) {
          menuOffset.value = Number(rect.top)
        }
      })
      .exec()
  }, 60)
}

function observeMenu() {
  try {
    menuObserver?.disconnect()
    menuObserver = uni.createIntersectionObserver(undefined as any)
    menuObserver.relativeToViewport().observe('#home-menu', (res: any) => {
      const top = res?.boundingClientRect?.top
      if (typeof top === 'number' && top > 40) {
        menuOffset.value = top
      }
    })
  } catch (e) {
    // fallback to the one-time measurement
  }
}

function chooseMode(mode: 'dish' | 'setmeal') {
  menuMode.value = mode
  const list = mode === 'dish' ? dishCategories.value : setmealCategories.value
  if (list.length && !list.some((c) => c.id === activeCategoryId.value)) {
    activeCategoryId.value = list[0].id
  }
  if (mode === 'dish') loadDishes()
  else loadSetmeals()
  setTimeout(measureMenu, 60)
}

async function loadCategories() {
  try {
    const dishList = (await catalogApi.categories(1)) || []
    const setmealList = (await catalogApi.categories(2)) || []
    dishCategories.value = dishList.filter((c) => matchesCategory(1, c.name))
    setmealCategories.value = setmealList.filter((c) => matchesCategory(2, c.name))
    if (!activeCategoryId.value) {
      const first = menuMode.value === 'dish' ? dishCategories.value[0] : setmealCategories.value[0]
      activeCategoryId.value = first?.id || 0
    }
  } catch (e) {
    uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

async function loadDishes() {
  if (!activeCategoryId.value) return
  menuLoading.value = true
  try {
    dishes.value = (await catalogApi.dishes(activeCategoryId.value)) || []
  } catch (e) {
    dishes.value = []
    uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    menuLoading.value = false
  }
}

async function loadSetmeals() {
  if (!activeCategoryId.value) return
  menuLoading.value = true
  try {
    setmeals.value = (await catalogApi.setmeals(activeCategoryId.value)) || []
  } catch (e) {
    setmeals.value = []
    uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    menuLoading.value = false
  }
}

async function loadCart() {
  if (!appStore.state.token) {
    cart.value = []
    return
  }
  try {
    cart.value = (await cartApi.list()) || []
  } catch (e) {
    cart.value = []
  }
}

async function loadShopStatus() {
  try {
    shopStatus.value = Number(await userApi.shopStatus()) || 0
    appStore.commit('SET_SHOP_STATUS', shopStatus.value)
  } catch (e) {
    shopStatus.value = 0
  }
}

async function bootstrap() {
  loading.value = true
  try {
    await loadShopStatus()
    await loadCategories()
    if (menuMode.value === 'dish') await loadDishes()
    else await loadSetmeals()
    await loadCart()
  } finally {
    loading.value = false
    refreshing.value = false
    uni.stopPullDownRefresh()
  }
}

function selectCategory(category: Category) {
  if (category.id === activeCategoryId.value) return
  activeCategoryId.value = category.id
  if (menuMode.value === 'dish') loadDishes()
  else loadSetmeals()
  scrollMenuToTop()
}

let switchingCategory = false

function scrollMenuToTop() {
  // #ifdef MP-WEIXIN
  uni
    .createSelectorQuery()
    .select('#home-menu')
    .boundingClientRect()
    .selectViewport()
    .scrollOffset()
    .exec((res: any[]) => {
      const rect = res?.[0]
      const offset = res?.[1]
      if (!rect || !offset) return
      const top = Math.max(Number(offset.scrollTop || 0) + Number(rect.top || 0) - 8, 0)
      uni.pageScrollTo({ scrollTop: top, duration: 200 })
    })
  // #endif

  // #ifndef MP-WEIXIN
  listScrollTop.value = Math.max(listScrollTop.value, 1)
  setTimeout(() => {
    listScrollTop.value = 0
  }, 20)
  // #endif
}

/**
 * 当前分类的菜品/套餐滑到底后，自动切到下一个分类。
 * 小程序是页面级原生滚动（onReachBottom），H5 是内部 scroll-view（scrolltolower）。
 */
function nextCategory() {
  if (switchingCategory || loading.value || menuLoading.value) return
  if (keyword.value.trim()) return
  const list = visibleCategories.value
  if (list.length < 2) return
  const index = list.findIndex((c) => c.id === activeCategoryId.value)
  if (index < 0 || index >= list.length - 1) return

  switchingCategory = true
  activeCategoryId.value = list[index + 1].id
  const task = menuMode.value === 'dish' ? loadDishes() : loadSetmeals()
  Promise.resolve(task)
    .then(() => {
      // 切换后滚回菜单顶部，避免停在上一分类的列表尾部
      scrollMenuToTop()
    })
    .finally(() => {
      setTimeout(() => {
        switchingCategory = false
      }, 260)
    })
}

function requireLogin(options: { auto?: boolean } = {}): boolean {
  if (loggedIn.value) return true
  if (options.auto) {
    uni.showToast({ title: '请先登录，体验完整点餐流程', icon: 'none' })
    void doLogin()
  } else {
    loginModal.value = true
  }
  return false
}

async function doLogin() {
  loginLoading.value = true
  try {
    await gotoWechatAuthorize()
    // MP-WEIXIN 分支会等待 loginWithCode 完成
    if (appStore.state.token) {
      loginModal.value = false
      await loadCart()
      uni.showToast({ title: '登录成功', icon: 'success' })
    }
  } catch (e) {
    uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    loginLoading.value = false
  }
}

async function addItem(query: { dishId?: number; setmealId?: number; dishFlavor?: string }) {
  if (!requireLogin({ auto: true })) return
  if (!isOpen.value) {
    uni.showToast({ title: '店铺已打烊，暂不接单', icon: 'none' })
    return
  }
  adding.value = true
  try {
    await cartApi.add(query)
    await loadCart()
  } catch (e) {
    uni.showToast({ title: errorMessage(e), icon: 'none' })
  } finally {
    adding.value = false
  }
}

async function removeItem(query: { dishId?: number; setmealId?: number; dishFlavor?: string }) {
  if (!requireLogin({ auto: true })) return
  try {
    await cartApi.sub(query)
    await loadCart()
  } catch (e) {
    uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

function onDishAdd(dish: Dish) {
  if (dish.flavors && dish.flavors.length) {
    activeDish.value = dish
    showSpec.value = true
    return
  }
  addItem({ dishId: dish.id })
}

function onDishRemove(dish: Dish) {
  const key = String(dish.id)
  const item = [...cart.value].reverse().find((c) => String(c.dishId) === key)
  if (item) removeItem(cartQuery(item))
}

function onSetmealAdd(setmeal: Setmeal) {
  activeSetmeal.value = setmeal
  showSetmeal.value = true
}

function onSetmealRemove(setmeal: Setmeal) {
  const item = [...cart.value].reverse().find((c) => String(c.setmealId) === String(setmeal.id))
  if (item) removeItem(cartQuery(item))
}

async function confirmSpec(flavor: string) {
  if (!activeDish.value) return
  const dish = activeDish.value
  showSpec.value = false
  await addItem({ dishId: dish.id, dishFlavor: flavor })
}

async function confirmSetmeal() {
  if (!activeSetmeal.value) return
  const setmeal = activeSetmeal.value
  showSetmeal.value = false
  await addItem({ setmealId: setmeal.id })
}

async function clearCart() {
  if (!cart.value.length) return
  const confirmed = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: '清空购物车',
      content: '确定要移除所有已选商品吗？',
      confirmColor: '#2563eb',
      success: (res) => resolve(Boolean(res.confirm)),
      fail: () => resolve(false)
    })
  })
  if (!confirmed) return
  try {
    await cartApi.clean()
    cart.value = []
    showCart.value = false
  } catch (e) {
    uni.showToast({ title: errorMessage(e), icon: 'none' })
  }
}

function goCheckout() {
  if (!cart.value.length) return
  if (!requireLogin()) return
  showCart.value = false
  uni.navigateTo({ url: '/pages/order/index' })
}

function goProfile() {
  uni.redirectTo({ url: '/pages/profile/index' })
}

function callShop() {
  uni.makePhoneCall({ phoneNumber: DEFAULT_PHONE }).catch?.(() => {})
}

function searchSubmit() {
  if (keyword.value.trim()) {
    searchFocus.value = false
  }
}

async function ensureLogin() {
  if (appStore.state.token) return
  const ok = await h5AutoLogin()
  if (ok) await loadCart()
}

onLoad(async (options) => {
  initSafeArea()
  if (options?.login === '1') loginModal.value = true
  await ensureLogin()
  await bootstrap()
  measureMenu()
  observeMenu()
})

onShow(async () => {
  if (!appStore.state.token) return
  await loadCart()
  await loadShopStatus()
})

onPullDownRefresh(() => {
  refreshing.value = true
  bootstrap()
})

onReachBottom(() => {
  nextCategory()
})

onUnload(() => {
  menuObserver?.disconnect()
  menuObserver = null
})
</script>

<template>
  <view class="page home">
    <view class="home__hero" :style="heroStyle">
      <view class="home__blob home__blob--one"></view>
      <view class="home__blob home__blob--two"></view>
      <view class="home__topbar">
        <view class="home__brand">
          <view class="home__logo">
            <text>斗</text>
          </view>
          <view class="home__brand-text">
            <text class="home__name">{{ SHOP_NAME }}</text>
            <text class="home__tagline">{{ SHOP_TAGLINE }}</text>
          </view>
        </view>
      </view>

      <view class="home__store dp-card">
        <view class="home__store-head">
          <view class="home__store-title">
            <text class="home__store-name">{{ SHOP_NAME }}</text>
            <text
              class="home__store-status"
              :class="isOpen ? 'is-open' : 'is-closed'"
            >
              <text class="home__store-dot"></text>{{ isOpen ? '营业中' : '已打烊' }}
            </text>
          </view>
          <view class="home__call" @tap="callShop">
            <dp-icon :path="ICONS.phone" :size="17" />
            <text>联系商家</text>
          </view>
        </view>
        <text class="home__store-desc">{{ SHOP_DESCRIPTION }}</text>
        <view class="home__store-meta">
          <view class="home__meta-item">
            <dp-icon :path="ICONS.clock" :size="15" />
            <text>约 30 分钟送达</text>
          </view>
          <view class="home__meta-item">
            <dp-icon :path="ICONS.location" :size="15" />
            <text>配送费 {{ DELIVERY_FEE === 0 ? '免配送费' : `￥${money(DELIVERY_FEE)}` }}</text>
          </view>
        </view>
      </view>

      <view class="home__search">
        <dp-icon :path="ICONS.search" :size="18" class="home__search-icon" />
        <input
          v-model="keyword"
          class="home__search-input"
          placeholder="搜索菜品、套餐"
          placeholder-class="home__search-placeholder"
          confirm-type="search"
          @confirm="searchSubmit"
        />
        <view v-if="keyword" class="home__search-clear" @tap="keyword = ''">
          <dp-icon :path="ICONS.close" :size="13" />
        </view>
      </view>
    </view>

    <view class="home__mode">
      <view
        class="home__mode-item"
        :class="{ 'is-active': menuMode === 'dish' }"
        @tap="chooseMode('dish')"
      >
        <text>单点菜品</text>
      </view>
      <view
        class="home__mode-item"
        :class="{ 'is-active': menuMode === 'setmeal' }"
        @tap="chooseMode('setmeal')"
      >
        <text>超值套餐</text>
      </view>
      <view class="home__mode-total">
        <text class="home__mode-total-label">已选</text>
        <text class="home__mode-total-value">{{ totalCount }} 件</text>
      </view>
    </view>

    <view id="home-menu" class="home__menu" :style="menuOffset ? { maxHeight: `calc(100vh - ${menuOffset}px)` } : {}">
      <scroll-view class="home__cats" scroll-y :scroll-into-view="`cat-${activeCategoryId}`">
        <view
          v-for="category in visibleCategories"
          :id="`cat-${category.id}`"
          :key="category.id"
          class="home__cat"
          :class="{ 'is-active': activeCategoryId === category.id }"
          @tap="selectCategory(category)"
        >
          <text>{{ category.name }}</text>
        </view>
        <view class="home__cats-pad"></view>
      </scroll-view>

      <scroll-view
        class="home__list"
        scroll-y
        :scroll-top="listScrollTop"
        @scrolltolower="nextCategory"
      >
        <view v-if="loading || menuLoading" class="dp-loading">
          <view class="dp-spinner"></view>
          正在加载菜单
        </view>

        <template v-else>
          <view class="home__section">
            <text class="home__section-title">{{ activeCategory?.name || '菜单' }}</text>
            <text class="home__section-hint">{{ menuMode === 'dish' ? '单点菜品' : '超值套餐' }}</text>
          </view>

          <template v-if="menuMode === 'dish'">
            <view
              v-for="dish in filteredDishes"
              :key="dish.id"
              class="dish"
            >
              <safe-image class="dish__image" :src="dish.image" mode="aspectFill" />
              <view class="dish__info">
                <text class="dish__name">{{ dish.name }}</text>
                <text class="dish__desc dp-line-clamp-2">{{ dish.description || '食材新鲜，现做现送' }}</text>
                <view class="dish__bottom">
                  <text class="dp-price"><text class="unit">￥</text>{{ money(dish.price) }}</text>
                  <quantity-control
                    v-if="!dish.flavors || !dish.flavors.length"
                    :value="dishQuantities[String(dish.id)] || 0"
                    size="sm"
                    @add="onDishAdd(dish)"
                    @remove="onDishRemove(dish)"
                  />
                  <view v-else class="dish__spec-btn" @tap="onDishAdd(dish)">选规格</view>
                </view>
              </view>
            </view>
            <dp-empty
              v-if="!filteredDishes.length"
              title="该分类下暂无菜品"
              desc="换个分类看看，或清空搜索关键词"
            />
          </template>

          <template v-else>
            <view v-for="setmeal in filteredSetmeals" :key="setmeal.id" class="setmeal">
              <safe-image class="setmeal__image" :src="setmeal.image" mode="aspectFill" />
              <view class="setmeal__info">
                <view class="setmeal__title">
                  <text class="setmeal__name">{{ setmeal.name }}</text>
                  <text class="setmeal__badge">套餐</text>
                </view>
                <text class="setmeal__desc dp-line-clamp-2">{{ setmeal.description || '搭配均衡，一份满足' }}</text>
                <view class="setmeal__bottom">
                  <text class="dp-price"><text class="unit">￥</text>{{ money(setmeal.price) }}</text>
                  <view class="dish__spec-btn" @tap="onSetmealAdd(setmeal)">查看套餐</view>
                </view>
              </view>
              <quantity-control
                v-if="setmealQuantities[String(setmeal.id)]"
                :value="setmealQuantities[String(setmeal.id)]"
                size="sm"
                class="setmeal__qty"
                @add="onSetmealAdd(setmeal)"
                @remove="onSetmealRemove(setmeal)"
              />
            </view>
            <dp-empty
              v-if="!filteredSetmeals.length"
              title="该分类下暂无套餐"
              desc="换个分类看看，或清空搜索关键词"
            />
          </template>
          <view class="home__list-pad"></view>
        </template>
      </scroll-view>
    </view>

    <view class="home__cartbar">
      <view class="home__cartbar-left" @tap="cart.length && (showCart = true)">
        <view class="home__cart-icon" :class="{ 'has-items': totalCount }">
          <dp-icon :path="ICONS.cart" :size="23" />
          <text v-if="totalCount" class="home__cart-badge">{{ totalCount > 99 ? '99+' : totalCount }}</text>
        </view>
        <view class="home__cart-price">
          <text class="home__cart-label">{{ totalCount ? '已选商品' : '购物车是空的' }}</text>
          <text class="home__cart-amount" v-if="totalCount">
            <text class="unit">￥</text>{{ money(totalPrice) }}
          </text>
        </view>
      </view>
      <view
        class="home__checkout"
        :class="{ 'is-disabled': !totalCount || !isOpen }"
        @tap="goCheckout"
      >
        {{ isOpen ? (totalCount ? '去结算' : '未选购商品') : '店铺休息中' }}
      </view>
    </view>

    <dp-sheet :show="showCart" title="购物车" @close="showCart = false">
      <view v-if="cart.length" class="cart">
        <view class="cart__head">
          <text class="cart__head-title">已选 {{ totalCount }} 件</text>
          <view class="cart__clear" @tap="clearCart">
            <dp-icon :path="ICONS.trash" :size="15" />
            <text>清空</text>
          </view>
        </view>
        <scroll-view class="cart__list" scroll-y>
          <view
            v-for="item in cart"
            :key="cartKey(item)"
            class="cart__item"
          >
            <safe-image class="cart__image" :src="item.image" mode="aspectFill" />
            <view class="cart__info">
              <text class="cart__name">{{ item.name }}</text>
              <text v-if="item.dishFlavor" class="cart__flavor">{{ item.dishFlavor }}</text>
              <text class="dp-price"><text class="unit">￥</text>{{ money(item.amount) }}</text>
            </view>
            <quantity-control
              :value="item.number"
              size="sm"
              @add="addItem(cartQuery(item))"
              @remove="removeItem(cartQuery(item))"
            />
          </view>
        </scroll-view>
        <view class="cart__footer">
          <view class="cart__total">
            <text class="cart__total-label">合计</text>
            <text class="cart__total-value"><text class="unit">￥</text>{{ money(totalPrice) }}</text>
          </view>
          <view class="dp-btn cart__checkout" @tap="goCheckout">去结算</view>
        </view>
      </view>
      <dp-empty v-else title="购物车还是空的" desc="加点喜欢的菜品吧"></dp-empty>
    </dp-sheet>

    <spec-sheet
      :show="showSpec"
      :dish="activeDish"
      @close="showSpec = false"
      @confirm="confirmSpec"
    />
    <setmeal-sheet
      :show="showSetmeal"
      :setmeal="activeSetmeal"
      @close="showSetmeal = false"
      @confirm="confirmSetmeal"
    />

    <view v-if="loginModal" class="login">
      <view class="login__backdrop" @tap="loginModal = false"></view>
      <view class="login__card">
        <view class="login__logo">斗</view>
        <text class="login__title">登录{{ SHOP_NAME }}</text>
        <text class="login__desc">登录后可同步购物车、地址和历史订单</text>
        <view class="dp-btn login__btn" @tap="doLogin">
          <dp-icon :path="ICONS.wechat" :size="20" class="login__wechat" />
          {{ loginLoading ? '登录中...' : '微信一键登录' }}
        </view>
        <text class="login__cancel" @tap="loginModal = false">稍后再说</text>
      </view>
    </view>

    <bottom-nav active="home" />
  </view>
</template>

<style lang="scss" scoped>
.home {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  background: $canvas;

  &__hero {
    position: relative;
    padding: 0 28rpx 22rpx;
    overflow: hidden;
    color: #ffffff;
    background: linear-gradient(135deg, #1e40af 0%, $brand 55%, #3b82f6 100%);
  }

  &__blob {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.12);
    filter: blur(2px);
  }

  &__blob--one {
    top: -140rpx;
    right: -100rpx;
    width: 420rpx;
    height: 420rpx;
  }

  &__blob--two {
    bottom: -160rpx;
    left: -60rpx;
    width: 300rpx;
    height: 300rpx;
    background: rgba(96, 165, 250, 0.22);
  }

  &__topbar {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 22rpx;
  }

  &__brand {
    display: flex;
    align-items: center;
    gap: 16rpx;
  }

  &__logo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 68rpx;
    height: 68rpx;
    font-size: 34rpx;
    font-weight: 700;
    color: $brand;
    background: #ffffff;
    border-radius: 20rpx;
    box-shadow: 0 6px 16px rgba(15, 23, 42, 0.12);
  }

  &__brand-text {
    display: flex;
    flex-direction: column;
    gap: 2rpx;
  }

  &__name {
    font-size: 32rpx;
    font-weight: 700;
    letter-spacing: 1rpx;
  }

  &__tagline {
    font-size: 21rpx;
    opacity: 0.82;
  }

  &__store {
    position: relative;
    padding: 24rpx;
    color: $text;
    border: 0;
    box-shadow: 0 14px 30px rgba(15, 23, 42, 0.12);
  }

  &__store-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__store-title {
    display: flex;
    align-items: center;
    gap: 12rpx;
  }

  &__store-name {
    font-size: 30rpx;
    font-weight: 700;
    color: $ink;
  }

  &__store-status {
    display: inline-flex;
    align-items: center;
    gap: 6rpx;
    height: 38rpx;
    padding: 0 14rpx;
    font-size: 21rpx;
    font-weight: 500;
    color: $success;
    background: $success-soft;
    border-radius: 999rpx;

    &.is-closed {
      color: $muted;
      background: #f1f5f9;
    }
  }

  &__store-dot {
    width: 10rpx;
    height: 10rpx;
    background: $success;
    border-radius: 50%;

    .is-closed & {
      background: $muted;
    }
  }

  &__call {
    display: flex;
    align-items: center;
    gap: 6rpx;
    height: 52rpx;
    padding: 0 18rpx;
    font-size: 22rpx;
    color: $brand;
    background: $brand-soft;
    border-radius: 999rpx;
  }

  &__store-desc {
    display: block;
    margin: 14rpx 0 18rpx;
    font-size: 23rpx;
    line-height: 1.6;
    color: $muted;
  }

  &__store-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
  }

  &__meta-item {
    display: flex;
    align-items: center;
    gap: 6rpx;
    height: 44rpx;
    padding: 0 14rpx;
    font-size: 21rpx;
    color: $text;
    background: $surface-alt;
    border-radius: $radius-sm;
  }

  &__search {
    position: relative;
    display: flex;
    align-items: center;
    gap: 10rpx;
    height: 76rpx;
    padding: 0 22rpx;
    margin-top: 22rpx;
    color: $muted;
    background: #ffffff;
    border-radius: 999rpx;
    box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
  }

  &__search-input {
    flex: 1;
    font-size: 25rpx;
    color: $ink;
  }

  &__search-clear {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 39rpx;
    height: 39rpx;
    color: $muted;
    background: #f1f5f9;
    border-radius: 50%;
  }

  &__mode {
    display: flex;
    align-items: center;
    padding: 16rpx 28rpx;
    background: $surface;
    border-bottom: 1rpx solid $line;
  }

  &__mode-item {
    position: relative;
    padding: 10rpx 0;
    margin-right: 36rpx;
    font-size: 27rpx;
    color: $muted;

    &.is-active {
      font-weight: 600;
      color: $ink;

      &::after {
        position: absolute;
        right: 0;
        bottom: 0;
        left: 0;
        height: 6rpx;
        content: '';
        background: $brand;
        border-radius: 999rpx;
      }
    }
  }

  &__mode-total {
    display: flex;
    align-items: center;
    gap: 6rpx;
    margin-left: auto;
    font-size: 22rpx;
    color: $muted;
  }

  &__mode-total-value {
    font-weight: 600;
    color: $brand;
  }

  &__menu {
    display: flex;
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }

  &__cats {
    flex-shrink: 0;
    width: 186rpx;
    height: 100%;
    background: #f8fafc;
    border-right: 1rpx solid $line;
  }

  &__cat {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 96rpx;
    padding: 16rpx 18rpx;
    font-size: 24rpx;
    line-height: 1.4;
    color: $muted;
    text-align: center;

    &.is-active {
      font-weight: 600;
      color: $brand;
      background: $surface;

      &::before {
        position: absolute;
        top: 50%;
        left: 0;
        width: 6rpx;
        height: 36rpx;
        content: '';
        background: $brand;
        border-radius: 0 999rpx 999rpx 0;
        transform: translateY(-50%);
      }
    }
  }

  &__cats-pad {
    height: 200rpx;
  }

  &__list {
    flex: 1;
    height: 100%;
    min-width: 0;
    background: $surface;
  }

  &__section {
    position: sticky;
    top: 0;
    z-index: 2;
    display: flex;
    align-items: baseline;
    gap: 12rpx;
    padding: 22rpx 24rpx 12rpx;
    background: $surface;
  }

  &__section-title {
    font-size: 27rpx;
    font-weight: 700;
    color: $ink;
  }

  &__section-hint {
    font-size: 21rpx;
    color: $muted;
  }

  &__list-pad {
    height: 260rpx;
  }

  &__cartbar {
    position: fixed;
    right: 24rpx;
    bottom: calc(96rpx + env(safe-area-inset-bottom));
    left: 24rpx;
    z-index: 60;
    display: flex;
    align-items: center;
    height: 104rpx;
    padding-left: 20rpx;
    overflow: hidden;
    background: $ink;
    border-radius: 999rpx;
    box-shadow: 0 16px 40px rgba(15, 23, 42, 0.28);
  }

  &__cartbar-left {
    display: flex;
    flex: 1;
    align-items: center;
    min-width: 0;
    height: 100%;
  }

  &__cart-icon {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 78rpx;
    height: 78rpx;
    color: $muted;
    background: #1e293b;
    border-radius: 50%;

    &.has-items {
      color: #ffffff;
      background: $brand;
      box-shadow: 0 0 0 8rpx rgba(37, 99, 235, 0.2);
    }
  }

  &__cart-badge {
    position: absolute;
    top: -6rpx;
    right: -8rpx;
    min-width: 36rpx;
    height: 36rpx;
    padding: 0 8rpx;
    font-size: 20rpx;
    line-height: 36rpx;
    color: #ffffff;
    text-align: center;
    background: $danger;
    border: 3rpx solid $ink;
    border-radius: 999rpx;
  }

  &__cart-price {
    display: flex;
    flex-direction: column;
    gap: 2rpx;
    padding-left: 18rpx;
    min-width: 0;
  }

  &__cart-label {
    font-size: 21rpx;
    color: #94a3b8;
  }

  &__cart-amount {
    font-size: 36rpx;
    font-weight: 700;
    color: #ffffff;

    .unit {
      font-size: 22rpx;
    }
  }

  &__checkout {
    display: flex;
    flex-shrink: 0;
    align-items: center;
    justify-content: center;
    width: 206rpx;
    height: 104rpx;
    font-size: 28rpx;
    font-weight: 600;
    color: #ffffff;
    background: $brand;
    border-radius: 0 999rpx 999rpx 0;

    &.is-disabled {
      color: #94a3b8;
      background: #1e293b;
    }
  }
}

.dish,
.setmeal {
  display: flex;
  gap: 20rpx;
  padding: 18rpx 22rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.dish__image,
.setmeal__image {
  flex-shrink: 0;
  width: 168rpx;
  height: 168rpx;
  background: $surface-alt;
  border-radius: 18rpx;
}

.dish__info,
.setmeal__info {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 8rpx;
  min-width: 0;
}

.dish__name,
.setmeal__name {
  overflow: hidden;
  font-size: 28rpx;
  font-weight: 600;
  color: $ink;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish__desc,
.setmeal__desc {
  font-size: 22rpx;
  line-height: 1.5;
  color: $muted;
}

.dish__bottom,
.setmeal__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
}

.dish__spec-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 50rpx;
  padding: 0 20rpx;
  font-size: 22rpx;
  font-weight: 600;
  color: #ffffff;
  background: $brand;
  border-radius: 999rpx;
}

.setmeal {
  position: relative;
  align-items: center;
  padding-right: 22rpx;
}

.setmeal__image {
  width: 200rpx;
  height: 156rpx;
}

.setmeal__title {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.setmeal__badge {
  height: 34rpx;
  padding: 0 10rpx;
  font-size: 19rpx;
  line-height: 34rpx;
  color: #ffffff;
  background: linear-gradient(135deg, $brand-light, $brand);
  border-radius: 6rpx;
}

.setmeal__info {
  justify-content: center;
}

.setmeal__qty {
  position: absolute;
  right: 22rpx;
  bottom: 18rpx;
}

.cart {
  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-bottom: 16rpx;
    border-bottom: 1rpx solid $line;
  }

  &__head-title {
    font-size: 24rpx;
    color: $muted;
  }

  &__clear {
    display: flex;
    align-items: center;
    gap: 6rpx;
    font-size: 23rpx;
    color: $muted;
  }

  &__list {
    max-height: 48vh;
    overflow-y: auto;
  }

  &__item {
    display: flex;
    align-items: center;
    gap: 18rpx;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f1f5f9;
  }

  &__image {
    width: 104rpx;
    height: 104rpx;
    background: $surface-alt;
    border-radius: $radius-sm;
  }

  &__info {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 4rpx;
    min-width: 0;
  }

  &__name {
    font-size: 26rpx;
    font-weight: 500;
    color: $ink;
  }

  &__flavor {
    font-size: 21rpx;
    color: $muted;
  }

  &__footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 22rpx;
  }

  &__total {
    display: flex;
    align-items: baseline;
    gap: 10rpx;
  }

  &__total-label {
    font-size: 23rpx;
    color: $muted;
  }

  &__total-value {
    font-size: 38rpx;
    font-weight: 700;
    color: $brand;

    .unit {
      font-size: 22rpx;
    }
  }

  &__checkout {
    width: 300rpx;
    height: 84rpx;
    border-radius: 999rpx;
  }
}

.login {
  position: fixed;
  inset: 0;
  z-index: 120;

  &__backdrop {
    position: absolute;
    inset: 0;
    background: rgba(15, 23, 42, 0.56);
    animation: dp-fade-in 0.2s ease;
  }

  &__card {
    position: absolute;
    bottom: 0;
    right: 50%;
    left: auto;
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 750rpx;
    max-width: 750px;
    padding: 50rpx 52rpx calc(40rpx + env(safe-area-inset-bottom));
    background: #ffffff;
    border-radius: 28rpx 28rpx 0 0;
    transform: translateX(50%);
    animation: dp-slide-up 0.24s ease-out;
  }

  &__logo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 120rpx;
    height: 120rpx;
    margin-bottom: 22rpx;
    font-size: 56rpx;
    font-weight: 700;
    color: #ffffff;
    background: linear-gradient(135deg, $brand-light, $brand);
    border-radius: 32rpx;
    box-shadow: 0 14px 28px rgba(37, 99, 235, 0.26);
  }

  &__title {
    margin-bottom: 12rpx;
    font-size: 36rpx;
    font-weight: 700;
    color: $ink;
  }

  &__desc {
    margin-bottom: 36rpx;
    font-size: 24rpx;
    color: $muted;
  }

  &__btn {
    width: 100%;
    gap: 10rpx;
  }

  &__wechat {
    color: #ffffff;
  }

  &__cancel {
    margin-top: 24rpx;
    font-size: 24rpx;
    color: $muted;
  }
}

@keyframes dp-fade-in {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

/* #ifdef H5 */
.home {
  max-width: 750px;
  margin: 0 auto;
}

.home__cartbar {
  right: auto;
  left: 50%;
  width: 100%;
  max-width: 750px;
  padding: 0 24rpx 0 20rpx;
  transform: translateX(-50%);
}

.home__checkout {
  width: 220rpx;
}
/* #endif */

/* #ifdef MP-WEIXIN */
/* 小程序采用原生页面滚动，菜单区域由内容撑开高度 */
.home {
  height: auto;
  min-height: 100vh;
  overflow: visible;
}

.home__menu {
  flex: none;
  height: auto;
  overflow: visible;
}

.home__cats,
.home__list {
  height: auto;
  overflow: visible;
}

.home__cats {
  /* 让左侧最后一个分类能滚出购物车悬浮条与底部导航的遮挡区 */
  padding-bottom: 320rpx;
}

.home__cats-pad {
  display: none;
}

.home__list-pad {
  height: 340rpx;
}

.home__cartbar {
  bottom: calc(122rpx + env(safe-area-inset-bottom));
}
/* #endif */

</style>
