interface StorageValue<T> {
  type: string
  data: T
}

export function storageGet<T = any>(key: string): T | null {
  // #ifdef H5
  try {
    const raw = window.localStorage.getItem(key)
    if (raw === null) return null
    const parsed = JSON.parse(raw) as StorageValue<T>
    return (parsed && typeof parsed === 'object' && 'data' in parsed ? parsed.data : parsed) as T
  } catch (e) {
    return null
  }
  // #endif

  // #ifndef H5
  try {
    const value = globalThis.uni.getStorageSync(key)
    return value === '' || value === undefined ? null : (value as T)
  } catch (e) {
    return null
  }
  // #endif
}

export function storageSet<T>(key: string, value: T) {
  // #ifdef H5
  try {
    window.localStorage.setItem(
      key,
      JSON.stringify({ type: typeof value, data: value })
    )
  } catch (e) {
    // ignore quota errors
  }
  // #endif

  // #ifndef H5
  try {
    globalThis.uni.setStorageSync(key, value)
  } catch (e) {
    // ignore
  }
  // #endif
}

export function storageRemove(key: string) {
  // #ifdef H5
  try {
    window.localStorage.removeItem(key)
  } catch (e) {
    // ignore
  }
  // #endif

  // #ifndef H5
  try {
    globalThis.uni.removeStorageSync(key)
  } catch (e) {
    // ignore
  }
  // #endif
}
