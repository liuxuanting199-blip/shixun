import http, { setAuthToken, clearAuth } from './http'

export const auth = {
  async login(username, password) {
    const data = await http.post('/admin/auth/login', { username, password })
    if (data?.token) setAuthToken(data.token)
    if (data?.admin) localStorage.setItem('admin_user', JSON.stringify(data.admin))
    return data
  },
  logout: clearAuth,
}

export const stories = {
  list: (params) => http.get('/admin/stories', { params }),
  detail: (id) => http.get(`/admin/stories/${id}`),
  create: (body) => http.post('/admin/stories', body),
  update: (id, body) => http.put(`/admin/stories/${id}`, body),
  remove: (id) => http.delete(`/admin/stories/${id}`),
  readiness: (id) => http.get(`/admin/stories/${id}/readiness`),
}

export const chapters = {
  list: (storyId) => http.get(`/admin/stories/${storyId}/chapters`),
  create: (storyId, body) => http.post(`/admin/stories/${storyId}/chapters`, body),
  upsert: (storyId, chapterId, body) => http.put(`/admin/stories/${storyId}/chapters/${chapterId}`, body),
  remove: (storyId, chapterId) => http.delete(`/admin/stories/${storyId}/chapters/${chapterId}`),
  reorder: (storyId, chapterIds) => http.put(`/admin/stories/${storyId}/chapters/order`, { chapterIds }),
}

export const chapterVocabulary = {
  list: (chapterId) => http.get(`/admin/chapters/${chapterId}/vocabulary`),
  replace: (chapterId, items) => http.put(`/admin/chapters/${chapterId}/vocabulary`, items),
}

export const users = {
  list: (params) => http.get('/admin/users', { params }),
  detail: (id) => http.get(`/admin/users/${id}`),
}

export const stats = {
  overview: () => http.get('/admin/stats/overview'),
}

export const memberships = {
  overview: () => http.get('/admin/memberships/overview'),
  users: (params) => http.get('/admin/memberships/users', { params }),
  orders: (params) => http.get('/admin/memberships/orders', { params }),
  update: (userId, body) => http.patch(`/admin/memberships/users/${userId}`, body),
}

export const rag = {
  reindexPublished: () => http.post('/admin/rag/reindex/published'),
  reindexChapter: (chapterId) => http.post(`/admin/rag/reindex/chapters/${chapterId}`),
}

export const contentImport = {
  txt: (formData) => http.post('/admin/content/import-txt', formData, {
    transformRequest: (data) => data,
  }),
}

export const userStorySubmissions = {
  list: (status = 'pending_review') => http.get('/admin/user-story-submissions', { params: { status } }),
  detail: (id) => http.get(`/admin/user-story-submissions/${id}`),
  approve: (id) => http.post(`/admin/user-story-submissions/${id}/approve`),
  reject: (id, feedback) => http.post(`/admin/user-story-submissions/${id}/reject`, { feedback }),
}

export const dictionary = {
  lookup: (word) => http.get(`/dictionary/${encodeURIComponent(word)}`),
}

export const ai = {
  status: () => http.get('/admin/ai/status'),
  probe: () => http.post('/admin/ai/probe', {}, { timeout: 60000 }),
  tts: (text, voice = 'longanyang', speed = 1.0) =>
    http.post('/admin/ai/tts', { text, voice, speed }, { responseType: 'blob', timeout: 60000 }),
}

export const operations = {
  metrics: (params) => http.get('/admin/operations/metrics', { params }),
  auditLogs: (params) => http.get('/admin/operations/audit-logs', { params }),
}

// 文件上传 (按资源类型)
export const upload = {
  // 故事封面图
  storyCover: (file) => uploadFile('/admin/upload/story', file),
  // 听力音频 MP3
  listening: (file, onProgress) => uploadFile('/admin/upload/listening', file, {}, onProgress),
}

async function uploadFile(url, file, extraBody = {}, onProgress) {
  const form = new FormData()
  form.append('file', file)
  Object.entries(extraBody).forEach(([k, v]) => form.append(k, v))
  return http.post(url, form, {
    onUploadProgress: onProgress,
    transformRequest: (data) => data,
  })
}

