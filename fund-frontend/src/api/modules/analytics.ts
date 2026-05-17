import http from '../http'

export interface ProfitTrendPoint {
  date: string
  value: number
}

export interface ProfitOverview {
  totalAssets: number
  dailyProfit: number
  dailyReturnRate: string
  cumulativeProfit: number
  cumulativeReturnRate: string
  profitTrend: ProfitTrendPoint[]
}

export interface StructureItem {
  key: string
  name: string
  ratio: number
}

export interface ReportItem {
  id: number
  type: string
  generatedAt: string
  summary: string
  fileUrl: string
}

export interface ReportPageResult {
  total: number
  page: number
  size: number
  list: ReportItem[]
}

export function fetchProfitOverview(accountBookId: number) {
  return http.get<ProfitOverview>('/analytics/overview', {
    params: { accountBookId },
  })
}

export function fetchStructure(accountBookId: number, dimension: string) {
  return http.get<StructureItem[]>('/analytics/structure-analysis', {
    params: { accountBookId, dimension },
  })
}

export function fetchReports(accountBookId: number, type?: string, page = 1, size = 20) {
  return http.get<ReportPageResult>('/analytics/reports', {
    params: { accountBookId, type, page, size },
  })
}

export function generateReport(accountBookId: number, type: string) {
  return http.post<ReportItem>('/analytics/reports/generate', undefined, {
    params: { accountBookId, type },
  })
}
