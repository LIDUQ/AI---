import http from '../http'
import { cachedRequest } from '../../utils/cache'

export interface FundSearchItem {
  fundCode: string
  fundName: string
  fundType: string
  estimatedGrowthRate?: string | null
}

export interface FundDetailTopHoldingItem {
  stockCode: string
  stockName: string
  percentage: string
}

export interface FundDetail {
  fundCode: string
  fundName: string
  fundType: string
  riskLevel?: string
  fundCompany?: string
  fundManager?: string
  establishmentDate?: string
  size?: string
  latestPrice?: number
  priceDate?: string
  estimatedPrice?: number
  estimatedGrowthRate?: string
  complianceNote?: string
  top10Holdings?: FundDetailTopHoldingItem[]
}

export interface HistoryPriceItem {
  date: string
  price: number
}

export interface RankingItem {
  fundCode: string
  fundName: string
  latestPrice: string
  growthRate: string
}

export interface PageResult<T> {
  total: number
  page: number
  size: number
  list: T[]
}

export interface WatchlistItem {
  id: number
  fundCode: string
  fundName: string
  addedAt: string
}

export function searchFunds(keyword: string, limit = 20) {
  const key = `fund_search:${keyword}:${limit}`
  return cachedRequest<FundSearchItem[]>(key, 30_000, () =>
    http.get<FundSearchItem[]>('/fund-data/funds/search', {
      params: { keyword, limit },
    }),
  )
}

export function fetchFundDetail(code: string) {
  const key = `fund_detail:${code}`
  return cachedRequest<FundDetail>(key, 60_000, () => http.get<FundDetail>(`/fund-data/funds/${code}`))
}

export function fetchHistoryPrices(code: string, period = '1y') {
  return http.get<HistoryPriceItem[]>(`/fund-data/funds/${code}/history-prices`, {
    params: { period },
  })
}

export function fetchRankings(type = 'all', sortBy = 'daily', page = 1, size = 20) {
  const key = `fund_rankings:${type}:${sortBy}:${page}:${size}`
  return cachedRequest<PageResult<RankingItem>>(key, 30 * 60_000, () =>
    http.get<PageResult<RankingItem>>('/fund-data/funds/rankings', {
      params: { type, sortBy, page, size },
    }),
  )
}

export function fetchWatchlist() {
  return http.get<WatchlistItem[]>('/fund-data/funds/watchlist')
}

export function addToWatchlist(code: string) {
  return http.post<WatchlistItem>(`/fund-data/funds/watchlist/${code}`)
}

export function removeFromWatchlist(code: string) {
  return http.del<void>(`/fund-data/funds/watchlist/${code}`)
}

export function fetchSearchHistory() {
  return http.get<string[]>('/fund-data/funds/search/history')
}

export function clearSearchHistory() {
  return http.del<void>('/fund-data/funds/search/history')
}

export function fetchHotSearch(limit = 10) {
  return http.get<string[]>('/fund-data/funds/search/hot', { params: { limit } })
}
