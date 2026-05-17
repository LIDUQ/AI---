import http from '../http'

export interface Holding {
  id: number
  fundCode: string
  fundName: string
  shares: number
  currentPrice: number
  holdingValue: number
  dailyProfit: number
  cumulativeProfit: number
  cumulativeReturnRate: string
}

export interface HoldingPageResult {
  total: number
  page: number
  size: number
  list: Holding[]
}

export interface HoldingCreateRequest {
  accountBookId: number
  fundCode: string
  fundName?: string
  purchaseAmount: number
  purchasePrice: number
  shares: number
  purchaseDate: string
  platform?: string
  category?: string
}

export interface HoldingUpdateRequest {
  purchaseAmount: number
  purchasePrice: number
  shares: number
  purchaseDate: string
  platform?: string
  category?: string
}

export interface HoldingBatchImportRequest {
  accountBookId: number
  items: HoldingCreateRequest[]
}

export interface HoldingBatchImportResult {
  total: number
  success: number
  failed: number
}

export interface HoldingAggregationItem {
  key: string
  name: string
  totalHoldingValue: number
  cumulativeProfit: number
  ratio: number
}

export function fetchHoldings(accountBookId: number, page = 1, size = 20) {
  return http.get<HoldingPageResult>('/portfolio/holdings', {
    params: { accountBookId, page, size },
  })
}

export function fetchHistoryHoldings(accountBookId: number) {
  return http.get<Holding[]>('/portfolio/holdings/history', {
    params: { accountBookId },
  })
}

export function createHolding(payload: HoldingCreateRequest) {
  return http.post<number>('/portfolio/holdings', payload)
}

export function updateHolding(id: number, payload: HoldingUpdateRequest) {
  return http.put<boolean>(`/portfolio/holdings/${id}`, payload)
}

export function deleteHolding(id: number) {
  return http.del<boolean>(`/portfolio/holdings/${id}`)
}

export function restoreHolding(id: number) {
  return http.post<boolean>(`/portfolio/holdings/${id}/restore`)
}

export function batchImportHoldings(payload: HoldingBatchImportRequest) {
  return http.post<HoldingBatchImportResult>('/portfolio/holdings/batch-import', payload)
}

export function refreshHoldings(accountBookId: number) {
  return http.post<number>('/portfolio/holdings/refresh', undefined, {
    params: { accountBookId },
  })
}

export function fetchHoldingsByCategory(accountBookId: number) {
  return http.get<HoldingAggregationItem[]>('/portfolio/holdings/by-category', {
    params: { accountBookId },
  })
}

export function fetchHoldingsByPlatform(accountBookId: number) {
  return http.get<HoldingAggregationItem[]>('/portfolio/holdings/by-platform', {
    params: { accountBookId },
  })
}
