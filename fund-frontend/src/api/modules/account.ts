import http from '../http'

export interface AuthResponse {
  userId: number
  username: string
  displayName: string
  token: string
}

export interface LoginPayload {
  username: string
  password: string
}

export interface HomeHotFundItem {
  fundCode: string
  fundName: string
  growthRate: string
}

export interface HomeOverview {
  totalAssets: number
  dailyProfit: number
  cumulativeProfit: number
  holdingsCount: number
  unreadNotificationCount: number
  riskNotice: string
  hotFunds: HomeHotFundItem[]
}

export function login(payload: LoginPayload): Promise<AuthResponse> {
  return http.post<AuthResponse>('/account/auth/login', payload)
}

export function fetchHomeOverview(): Promise<HomeOverview> {
  return http.get<HomeOverview>('/account/home')
}

export interface UserPreferences {
  refreshRate: number
  autoRefresh: boolean
  theme: 'light' | 'dark'
}

const PREF_KEY = 'FUND_USER_PREFERENCES'

export function loadLocalPreferences(): UserPreferences {
  try {
    const raw = localStorage.getItem(PREF_KEY)
    if (!raw) {
      return {
        refreshRate: 30,
        autoRefresh: true,
        theme: 'light',
      }
    }
    const parsed = JSON.parse(raw) as Partial<UserPreferences>
    return {
      refreshRate:
        typeof parsed.refreshRate === 'number' && parsed.refreshRate > 0 ? parsed.refreshRate : 30,
      autoRefresh: typeof parsed.autoRefresh === 'boolean' ? parsed.autoRefresh : true,
      theme: parsed.theme === 'dark' ? 'dark' : 'light',
    }
  } catch {
    return {
      refreshRate: 30,
      autoRefresh: true,
      theme: 'light',
    }
  }
}

export function saveLocalPreferences(prefs: UserPreferences) {
  const normalized: UserPreferences = {
    refreshRate: prefs.refreshRate,
    autoRefresh: prefs.autoRefresh,
    theme: prefs.theme === 'dark' ? 'dark' : 'light',
  }
  localStorage.setItem(PREF_KEY, JSON.stringify(normalized))
}
