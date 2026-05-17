import { defineStore } from 'pinia'
import { ref } from 'vue'

const STORAGE_KEY = 'fund_realtime_config_v1'

export interface FundGroup {
  id: string
  name: string
  fundCodes: string[]
}

export interface FundRealtimeConfig {
  version: string
  favorites: string[]
  groups: FundGroup[]
  order: string[]
  refreshRate: number
  autoRefresh: boolean
}

function loadInitialConfig(): FundRealtimeConfig {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) {
      return {
        version: '1.0',
        favorites: [],
        groups: [],
        order: [],
        refreshRate: 30,
        autoRefresh: true,
      }
    }
    const parsed = JSON.parse(raw) as Partial<FundRealtimeConfig>
    return {
      version: '1.0',
      favorites: Array.isArray(parsed.favorites) ? parsed.favorites : [],
      groups: Array.isArray(parsed.groups) ? parsed.groups : [],
      order: Array.isArray(parsed.order) ? parsed.order : [],
      refreshRate:
        typeof parsed.refreshRate === 'number' && parsed.refreshRate > 0
          ? parsed.refreshRate
          : 30,
      autoRefresh: typeof parsed.autoRefresh === 'boolean' ? parsed.autoRefresh : true,
    }
  } catch {
    return {
      version: '1.0',
      favorites: [],
      groups: [],
      order: [],
      refreshRate: 30,
      autoRefresh: true,
    }
  }
}

function persistConfig(config: FundRealtimeConfig) {
  const normalized: FundRealtimeConfig = {
    version: '1.0',
    favorites: Array.from(new Set(config.favorites)),
    groups: config.groups.map((g) => ({
      id: g.id,
      name: g.name,
      fundCodes: Array.from(new Set(g.fundCodes)),
    })),
    order: config.order,
    refreshRate: clampRefreshRate(config.refreshRate),
    autoRefresh: config.autoRefresh,
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(normalized))
}

function clampRefreshRate(v: number): number {
  if (!Number.isFinite(v)) return 30
  if (v < 5) return 5
  if (v > 300) return 300
  return Math.round(v)
}

export const useFundStore = defineStore('fund', () => {
  const initial = loadInitialConfig()

  const favorites = ref<string[]>(initial.favorites)
  const groups = ref<FundGroup[]>(initial.groups)
  const order = ref<string[]>(initial.order)
  const refreshRate = ref<number>(clampRefreshRate(initial.refreshRate))
  const autoRefresh = ref<boolean>(initial.autoRefresh)

  function save() {
    persistConfig({
      version: '1.0',
      favorites: favorites.value,
      groups: groups.value,
      order: order.value,
      refreshRate: refreshRate.value,
      autoRefresh: autoRefresh.value,
    })
  }

  function setFavorites(codes: string[]) {
    favorites.value = Array.from(new Set(codes))
    save()
  }

  function toggleFavorite(code: string) {
    const set = new Set(favorites.value)
    if (set.has(code)) {
      set.delete(code)
    } else {
      set.add(code)
    }
    favorites.value = Array.from(set)
    save()
  }

  function addGroup(name: string) {
    const id = `g_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 6)}`
    groups.value = [...groups.value, { id, name: name || '未命名分组', fundCodes: [] }]
    save()
    return id
  }

  function renameGroup(id: string, name: string) {
    groups.value = groups.value.map((g) => (g.id === id ? { ...g, name: name || g.name } : g))
    save()
  }

  function removeGroup(id: string) {
    groups.value = groups.value.filter((g) => g.id !== id)
    save()
  }

  function setGroupFunds(id: string, fundCodes: string[]) {
    groups.value = groups.value.map((g) =>
      g.id === id ? { ...g, fundCodes: Array.from(new Set(fundCodes)) } : g,
    )
    save()
  }

  function setOrder(codes: string[]) {
    order.value = [...codes]
    save()
  }

  function setRefreshRate(seconds: number) {
    refreshRate.value = clampRefreshRate(seconds)
    save()
  }

  function setAutoRefresh(enabled: boolean) {
    autoRefresh.value = enabled
    save()
  }

  function exportConfig(): string {
    const cfg: FundRealtimeConfig = {
      version: '1.0',
      favorites: favorites.value,
      groups: groups.value,
      order: order.value,
      refreshRate: refreshRate.value,
      autoRefresh: autoRefresh.value,
    }
    return JSON.stringify(cfg, null, 2)
  }

  function importConfig(raw: string) {
    const parsed = JSON.parse(raw) as Partial<FundRealtimeConfig>
    const merged: FundRealtimeConfig = {
      version: '1.0',
      favorites: Array.isArray(parsed.favorites) ? parsed.favorites : [],
      groups: Array.isArray(parsed.groups) ? parsed.groups : [],
      order: Array.isArray(parsed.order) ? parsed.order : [],
      refreshRate:
        typeof parsed.refreshRate === 'number' && parsed.refreshRate > 0
          ? parsed.refreshRate
          : refreshRate.value,
      autoRefresh:
        typeof parsed.autoRefresh === 'boolean' ? parsed.autoRefresh : autoRefresh.value,
    }
    favorites.value = merged.favorites
    groups.value = merged.groups
    order.value = merged.order
    refreshRate.value = clampRefreshRate(merged.refreshRate)
    autoRefresh.value = merged.autoRefresh
    save()
  }

  return {
    favorites,
    groups,
    order,
    refreshRate,
    autoRefresh,
    setFavorites,
    toggleFavorite,
    addGroup,
    renameGroup,
    removeGroup,
    setGroupFunds,
    setOrder,
    setRefreshRate,
    setAutoRefresh,
    exportConfig,
    importConfig,
  }
})
