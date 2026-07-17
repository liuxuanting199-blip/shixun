/**
 * Axios instance — pre-configured with mock mode + interceptor placeholders.
 * Mock mode: short-circuit network; will be replaced when Spring Boot is ready.
 */

import axios, { type AxiosInstance, type AxiosRequestConfig } from 'axios'
import { mockRouter } from './mock'

const ENABLE_MOCK = true                       // Flip to false when real API is ready

export const http: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// ===== Request: attach auth token if any =====
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('ls_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// ===== Response: handle 401 / 5xx uniformly =====
http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // TODO: redirect to login when auth is ready
      console.warn('[http] 401 unauthorized')
    }
    return Promise.reject(error)
  }
)

// ===== Public helper with mock short-circuit =====
export async function api<T = unknown>(
  config: AxiosRequestConfig & { mock?: string; mockDelay?: number }
): Promise<T> {
  if (ENABLE_MOCK && config.mock) {
    return mockRouter(config.mock, config.data, config.params) as Promise<T>
  }
  const { data } = await http.request<T>(config)
  return data
}
