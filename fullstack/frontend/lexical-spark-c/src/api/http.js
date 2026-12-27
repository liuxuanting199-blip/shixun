import axios from 'axios'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('lexical_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  const requestId = globalThis.crypto?.randomUUID
    ? globalThis.crypto.randomUUID()
    : 'web-' + Date.now() + '-' + Math.random().toString(16).slice(2)
  config.headers['X-Request-Id'] = requestId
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
    // Preserve the HTTP classification for feature-specific UI (quota,
    // authentication, upstream AI outage) instead of reducing all failures to
    // a generic string.
    const normalized = new Error(msg)
    normalized.status = error.response?.status
    normalized.requestId = error.response?.headers?.['x-request-id']
    normalized.code = error.code
    if (error.response?.status === 401) {
      localStorage.removeItem('lexical_token')
      localStorage.removeItem('lexical_user')
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login'
      }
    }
    return Promise.reject(normalized)
  }
)

export default http
export const setAuthToken = (token) => {
  if (token) localStorage.setItem('lexical_token', token)
  else localStorage.removeItem('lexical_token')
}
export const clearAuth = () => {
  localStorage.removeItem('lexical_token')
  localStorage.removeItem('lexical_user')
}
