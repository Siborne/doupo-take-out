import { get, post, put, del } from '@/utils/request'

export interface DishFlavor {
  id: number
  dishId: number
  name: string
  value: string
}

export interface Dish {
  id: number
  name: string
  categoryId: number
  price: number | string
  image: string
  description: string
  status: number
  flavors?: DishFlavor[]
}

export interface Setmeal {
  id: number
  name: string
  categoryId: number
  price: number | string
  image: string
  description: string
  status: number
}

export interface Category {
  id: number
  type: number
  name: string
  sort: number
}

export interface CartItem {
  id: number
  name: string
  image: string
  userId: number
  dishId?: number
  setmealId?: number
  dishFlavor?: string
  number: number
  amount: number | string
  createTime?: string
}

export interface AddressBook {
  id?: number
  userId?: number
  consignee: string
  sex?: string
  phone: string
  provinceCode?: string
  provinceName?: string
  cityCode?: string
  cityName?: string
  districtCode?: string
  districtName?: string
  detail: string
  label?: string
  isDefault?: number
}

export interface OrderDetailItem {
  id?: number
  name: string
  image: string
  orderId?: number
  dishId?: number
  setmealId?: number
  dishFlavor?: string
  number: number
  amount: number | string
}

export interface OrderSummary {
  id: number
  number: string
  status: number
  userId?: number
  addressBookId?: number
  orderTime: string
  checkoutTime?: string
  payMethod?: number
  payStatus?: number
  amount: number | string
  remark?: string
  phone?: string
  address?: string
  userName?: string
  consignee?: string
  estimatedDeliveryTime?: string
  deliveryStatus?: number
  deliveryTime?: string
  packAmount?: number
  tablewareNumber?: number
  tablewareStatus?: number
  orderDishes?: string
  orderDetailList?: OrderDetailItem[]
}

export interface PageResult<T> {
  total: number
  records: T[]
}

export interface SubmitOrderPayload {
  addressBookId: number
  payMethod: number
  remark?: string
  estimatedDeliveryTime: string
  deliveryStatus: number
  tablewareNumber: number
  tablewareStatus: number
  packAmount: number
  amount: number
}

export interface SubmitOrderResult {
  id: number
  orderNumber: string
  orderAmount: number | string
  orderTime: string
}

export interface CartQuery {
  dishId?: number
  setmealId?: number
  dishFlavor?: string
}

export const userApi = {
  login: (code: string) => post<{ id: number; openid: string; token: string }>('/user/user/login', { code }),
  shopStatus: () => get<number>('/user/shop/status')
}

export const catalogApi = {
  categories: (type = 1) => get<Category[]>(`/user/category/list?type=${type}`),
  dishes: (categoryId: number) => get<Dish[]>(`/user/dish/list?categoryId=${categoryId}`),
  setmeals: (categoryId: number) => get<Setmeal[]>(`/user/setmeal/list?categoryId=${categoryId}`),
  setmealDishes: (id: number) => get<any[]>(`/user/setmeal/dish/${id}`)
}

export const cartApi = {
  list: () => get<CartItem[]>('/user/shoppingCart/list'),
  add: (data: CartQuery & { dishFlavor?: string }) => post('/user/shoppingCart/add', data),
  sub: (data: CartQuery) => post('/user/shoppingCart/sub', data),
  clean: () => del('/user/shoppingCart/clean')
}

export const addressApi = {
  list: () => get<AddressBook[]>('/user/addressBook/list'),
  detail: (id: number) => get<AddressBook>(`/user/addressBook/${id}`),
  create: (data: AddressBook) => post('/user/addressBook', data),
  update: (data: AddressBook) => put('/user/addressBook', data),
  remove: (id: number) => del(`/user/addressBook?id=${id}`),
  setDefault: (id: number) => put('/user/addressBook/default', { id }),
  default: () => get<AddressBook>('/user/addressBook/default')
}

export const orderApi = {
  submit: (data: SubmitOrderPayload) => post<SubmitOrderResult>('/user/order/submit', data),
  payment: (data: { orderNumber: string; payMethod: number }) => put('/user/order/payment', data),
  history: (page = 1, pageSize = 10, status?: number) => {
    let url = `/user/order/historyOrders?page=${page}&pageSize=${pageSize}`
    if (status !== undefined && status !== null && status !== 0) {
      url += `&status=${status}`
    }
    return get<PageResult<OrderSummary>>(url)
  },
  detail: (id: number) => get<OrderSummary>(`/user/order/orderDetail/${id}`),
  cancel: (id: number) => put(`/user/order/cancel/${id}`),
  repeat: (id: number) => post(`/user/order/repetition/${id}`),
  reminder: (id: number) => get(`/user/order/reminder/${id}`)
}
