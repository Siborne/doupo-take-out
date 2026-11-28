import type { CartItem, OrderSummary, Setmeal } from '@/api'

export const ORDER_STATUS: Record<number, { label: string; tone: string }> = {
  1: { label: '待付款', tone: 'danger' },
  2: { label: '待接单', tone: 'brand' },
  3: { label: '已接单', tone: 'brand' },
  4: { label: '派送中', tone: 'brand' },
  5: { label: '已完成', tone: 'success' },
  6: { label: '已取消', tone: 'muted' },
  7: { label: '退款中', tone: 'danger' }
}

export function orderStatus(status: number, payStatus?: number) {
  if (status === 1 && payStatus === 2) return { label: '退款中', tone: 'danger' }
  return ORDER_STATUS[status] || { label: '处理中', tone: 'muted' }
}

export function money(value: number | string | undefined | null): string {
  const n = Number(value)
  return Number.isFinite(n) ? n.toFixed(2) : '0.00'
}

export function amount(value: number | string | undefined | null): number {
  const n = Number(value)
  return Number.isFinite(n) ? n : 0
}

export function cartCount(list: CartItem[]): number {
  return list.reduce((sum, item) => sum + Number(item.number || 0), 0)
}

export function cartTotal(list: CartItem[]): number {
  return list.reduce((sum, item) => sum + amount(item.amount) * Number(item.number || 0), 0)
}

export function cartKey(item: CartItem): string {
  return `${item.dishId || 's'}-${item.setmealId || 's'}-${item.dishFlavor || ''}`
}

export function cartQuery(item: CartItem) {
  return {
    dishId: item.dishId,
    setmealId: item.setmealId,
    dishFlavor: item.dishFlavor || undefined
  }
}

export function displayTime(value?: string): string {
  if (!value) return ''
  const text = String(value)
  if (text.includes('T')) {
    const [date, time] = text.split('T')
    return `${date.replace(/-/g, '.')} ${(time || '').slice(0, 5)}`
  }
  return text
}

export function pad(n: number): string {
  return n < 10 ? `0${n}` : `${n}`
}

export function nowPlus(minutes: number): Date {
  return new Date(Date.now() + minutes * 60 * 1000)
}

export function toDateTimeValue(date: Date): string {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:00`
}

export function formatClock(date: Date): string {
  return `${pad(date.getHours())}:${pad(date.getMinutes())}`
}

export function relativeDay(date: Date): string {
  const today = new Date()
  if (date.toDateString() === today.toDateString()) return '今天'
  const tomorrow = new Date(today.getTime() + 86400000)
  if (date.toDateString() === tomorrow.toDateString()) return '明天'
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

export function matchesCategory(type: number, name: string): boolean {
  if (type === 2) return name.includes('套餐') || name.includes('人气') || name.includes('商务')
  return !matchesCategory(2, name)
}

export function catalogType(category?: { type?: number; name?: string } | null): number {
  if (!category) return 1
  if (category.type === 2) return 2
  return matchesCategory(1, category.name || '') ? 1 : 2
}

export function productType(item: CartItem): '菜品' | '套餐' {
  return item.setmealId ? '套餐' : '菜品'
}

export function orderDishCount(order: OrderSummary): number {
  return (order.orderDetailList || []).reduce((sum, d) => sum + Number(d.number || 0), 0)
}

export function parseFlavors(value: string | undefined): string[] {
  if (!value) return []
  try {
    const parsed = JSON.parse(value)
    return Array.isArray(parsed) ? parsed.map(String) : []
  } catch (e) {
    return value.split(/[,，;；|]/).filter(Boolean)
  }
}

export function setmealToCartQuery(item: Setmeal) {
  return { setmealId: item.id }
}
