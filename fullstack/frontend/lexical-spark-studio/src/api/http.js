import axios from 'axios'
import { resolveUserLoginUrl } from '@/lib/adminNavigation'

const http = axios.create({
  baseURL: '/api/v1',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  const requestId = globalThis.crypto?.randomUUID
    ? globalThis.crypto.randomUUID()
    : 'studio-' + Date.now() + '-' + Math.random().toString(16).slice(2)
  config.headers['X-Request-Id'] = requestId
  // FormData 必须由浏览器自动写入 multipart boundary。
  if (config.data instanceof FormData) {
    delete config.headers['Content-Type']
  } else if (!config.headers['Content-Type']) {
    config.headers['Content-Type'] = 'application/json;charset=utf-8'
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code !== 0) {
        return Promise.reject(new Error(body.message || '请求失败'))
      }
      return body.data
    }
    return body
  },
  (error) => {
    const msg = error.response?.data?.message || error.message || '网络错误'
    if (error.response?.status === 401) {
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
      if (!window.location.pathname.includes('/login')) {
        window.location.replace(resolveUserLoginUrl({
          isDevelopment: import.meta.env.DEV,
          currentOrigin: window.location.origin,
          userAppUrl: import.meta.env.VITE_USER_APP_URL || '',
        }))
      }
    }
    return Promise.reject(new Error(msg))
  }
)

export default http
export const setAuthToken = (token) => {
  if (token) localStorage.setItem('admin_token', token)
  else localStorage.removeItem('admin_token')
}
export const clearAuth = () => {
  localStorage.removeItem('admin_token')
  localStorage.removeItem('admin_user')
}
