import http from '../http'

export interface NotificationSetting {
  netValueEnabled: boolean
  thresholdEnabled: boolean
  reportEnabled: boolean
}

export interface NotificationRecord {
  id: number
  type: string
  title: string
  content: string
  createdAt: string
}

export function fetchNotificationSetting() {
  return http.get<NotificationSetting>('/notification/settings')
}

export function updateNotificationSetting(payload: NotificationSetting) {
  return http.put<NotificationSetting>('/notification/settings', payload)
}

export function fetchNotificationRecords() {
  return http.get<NotificationRecord[]>('/notification/records')
}
