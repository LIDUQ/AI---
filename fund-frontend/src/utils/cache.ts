interface CacheEntry<T> {
  timestamp: number
  ttl: number
  data: T
  pending?: Promise<T>
}

const cacheStore = new Map<string, CacheEntry<any>>()

export async function cachedRequest<T>(
  key: string,
  ttlMs: number,
  requestFn: () => Promise<T>,
): Promise<T> {
  const now = Date.now()
  const existing = cacheStore.get(key) as CacheEntry<T> | undefined

  if (existing) {
    if (existing.pending) {
      return existing.pending
    }
    if (now - existing.timestamp < existing.ttl) {
      return existing.data
    }
  }

  const pending = requestFn()
  const entry: CacheEntry<T> = {
    timestamp: now,
    ttl: ttlMs,
    data: existing?.data as T,
    pending,
  }
  cacheStore.set(key, entry)

  try {
    const data = await pending
    cacheStore.set(key, {
      timestamp: Date.now(),
      ttl: ttlMs,
      data,
    })
    return data
  } catch (e) {
    cacheStore.delete(key)
    throw e
  }
}

export function clearCacheByPrefix(prefix: string) {
  for (const key of cacheStore.keys()) {
    if (key.startsWith(prefix)) {
      cacheStore.delete(key)
    }
  }
}
