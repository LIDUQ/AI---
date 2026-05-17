import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

const apiBase = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api/v1'

const instance: AxiosInstance = axios.create({
  baseURL: apiBase,
  timeout: 3000,
})

instance.interceptors.request.use((config) => {
  const token = localStorage.getItem('FUND_AUTH_TOKEN')
  if (token) {
    config.headers = config.headers || {}
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})

instance.interceptors.response.use(
  (response: AxiosResponse) => response,
  (error) => {
    const msg = error?.response?.data?.message || error.message || '网络异常，请稍后重试'
    ElMessage.error(msg)
    return Promise.reject(error)
  },
)

async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const resp = await instance.request<ApiResponse<T>>(config)
  const body = resp.data
  if (body.code !== 0) {
    ElMessage.error(body.message || '请求失败')
    throw new Error(body.message || '请求失败')
  }
  return body.data
}

export function get<T>(url: string, config?: AxiosRequestConfig) {
  return request<T>({ ...config, url, method: 'GET' })
}

export function post<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
  return request<T>({ ...config, url, data, method: 'POST' })
}

export function put<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
  return request<T>({ ...config, url, data, method: 'PUT' })
}

export function del<T>(url: string, config?: AxiosRequestConfig) {
  return request<T>({ ...config, url, method: 'DELETE' })
}

export default {
  get,
  post,
  put,
  del,
}
