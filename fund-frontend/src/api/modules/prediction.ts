import http from '../http'

export interface PredictionRequest {
  fundCode: string
  method: string
  horizonDays: number
}

export interface PredictionTask {
  id: number
  fundCode: string
  method: string
  horizonDays: number
  status: string
  resultSummary?: string
  riskWarning: string
  createdAt: string
}

export function submitPrediction(payload: PredictionRequest) {
  return http.post<PredictionTask>('/predictions/tasks', payload)
}

export function fetchPredictionTask(id: number) {
  return http.get<PredictionTask>(`/predictions/tasks/${id}`)
}
