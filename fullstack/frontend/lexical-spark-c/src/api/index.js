import http, { setAuthToken, clearAuth } from './http'

const newRequestId = (prefix = 'web') => globalThis.crypto?.randomUUID
  ? globalThis.crypto.randomUUID()
  : prefix + '-' + Date.now() + '-' + Math.random().toString(16).slice(2)

// 同一登录页自动识别管理员：用户登录失败后再试一次管理员登录。
// 成功后把 admin_token / admin_user 写入本地，由管理端自己读取。
export const adminAuth = {
  async login(username, password) {
    const data = await http.post('/admin/auth/login', { username, password })
    if (data?.token) localStorage.setItem('admin_token', data.token)
    if (data?.admin) localStorage.setItem('admin_user', JSON.stringify(data.admin))
    return data
  },
}

export const auth = {
  async login(identifier, password) {
    const data = await http.post('/auth/login', { identifier, password })
    if (data?.token) setAuthToken(data.token)
    if (data?.user) localStorage.setItem('lexical_user', JSON.stringify(data.user))
    return data
  },
  async register(username, password) {
    // 简化注册: 只传 username + password, 邮箱由后端自动生成
    const data = await http.post('/auth/register', { username, password })
    if (data?.token) setAuthToken(data.token)
    if (data?.user) localStorage.setItem('lexical_user', JSON.stringify(data.user))
    return data
  },
  async me() {
    return http.get('/auth/me')
  },
  logout: clearAuth,
}

export const stories = {
  list: (params) => http.get('/stories', { params }),
  detail: (id) => http.get(`/stories/${id}`),
  reviews: (id) => http.get(`/stories/${id}/reviews`),
  favoriteState: (id) => http.get(`/stories/${id}/favorite`),
  favorite: (id) => http.put(`/stories/${id}/favorite`),
  unfavorite: (id) => http.delete(`/stories/${id}/favorite`),
}

export const userStories = {
  list: () => http.get('/user-stories'),
  create: (theme, cefrLevel, option) => http.post('/user-stories', { theme, cefrLevel, option }),
  detail: (id) => http.get(`/user-stories/${id}`),
  remove: (id) => http.delete(`/user-stories/${id}`),
  submit: (id, consent) => http.post(`/user-stories/${id}/submit`, { consent }),
  complete: (id) => http.post(`/user-stories/${id}/complete`),
  continue: (id, reply, clientRequestId) =>
    http.post(`/user-stories/${id}/turns`, { reply, clientRequestId }, { timeout: 120000 }),
}

export const chapters = {
  // 兼容两种调用: detail(chapterId) 或 detail(storyId, chapterId)
  detail: (idOrStoryId, chapterId) => {
    if (chapterId !== undefined) {
      return http.get(`/stories/${idOrStoryId}/chapters/${chapterId}`)
    }
    return http.get(`/chapters/${idOrStoryId}`)
  },
  byStory: (storyId) => http.get(`/stories/${storyId}/chapters`),
}

export const vocabulary = {
  list: (params) => http.get('/vocabulary', { params }),
  detail: (id) => http.get(`/vocabulary/${id}`),
}

export const dictionary = {
  lookup: (word) => http.get(`/dictionary/${encodeURIComponent(word)}`),
}

export const search = {
  content: (query) => http.get('/search', { params: { q: query } }),
}

export const achievements = {
  list: () => http.get('/achievements'),
  unlock: (id) => http.post(`/achievements/${id}/unlock`),
}

export const diagnostic = {
  questions: () => http.get('/diagnostic/questions'),
  answer: (questionId, answerIndex) => http.post('/diagnostic/answer', { questionId, answerIndex }),
  conversationAnswer: (payload) => http.post('/diagnostic/conversation-answer', payload, { timeout: 120000 }),
  conversationTurn: (payload) => http.post('/diagnostic/conversation/turn', payload, { timeout: 120000 }),
  submit: (payload) => http.post('/diagnostic/submit', payload),
  result: (sessionId) => http.get(`/diagnostic/result/${sessionId}`),
}

export const user = {
  profile: () => http.get('/user/profile'),
  overview: () => http.get('/user/overview'),
  updateProfile: (body, params = {}) => http.put('/user/profile', body, { params }),
  uploadAvatar: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/user/avatar', formData)
  },
}

export const speech = {
  tts: (text, voice = 'longanyang', speed = 1.0) =>
    http.post('/speech/tts', { text, voice, speed, stream: true }, { timeout: 60000 }),
  ttsBlob: (text, voice = 'longanyang', speed = 1.0) =>
    http.post('/speech/tts', { text, voice, speed, stream: false }, { responseType: 'blob', timeout: 60000 }),
  sttRecognize: (audioBlob, reference, lang = 'en-US') => {
    const formData = new FormData()
    formData.append('audio', audioBlob, 'recording.webm')
    formData.append('reference', reference || '')
    formData.append('lang', lang)
    return http.post('/speech/stt/recognize', formData, { timeout: 120000 })
  },
  conversationEvaluate: (payload) =>
    http.post('/speech/conversation/evaluate', payload, { timeout: 120000 }),
  async feedbackStream(payload, onDelta = () => {}) {
    const baseUrl = (import.meta.env.VITE_API_BASE_URL || '/api/v1').replace(/\/$/, '')
    const requestId = newRequestId('speaking')
    const response = await fetch(`${baseUrl}/speech/stt/feedback/stream`, {
      method: 'POST', headers: { 'Content-Type': 'application/json', 'X-Request-Id': requestId, Authorization: `Bearer ${localStorage.getItem('lexical_token') || ''}` },
      body: JSON.stringify(payload),
    })
    if (!response.ok || !response.body) {
      let message = `AI 口语建议请求失败 (${response.status})`
      try {
        const body = await response.json()
        message = body?.message || body?.detail || message
      } catch (_) { /* response body was not JSON */ }
      const error = new Error(message)
      error.status = response.status
      error.requestId = response.headers.get('X-Request-Id') || requestId
      throw error
    }
    const reader = response.body.getReader(); const decoder = new TextDecoder('utf-8'); let buffer = ''; let result = null
    const consume = (block) => {
      const event = block.match(/^event:\s*(.+)$/m)?.[1]?.trim() || 'message'
      const raw = block.split(/\r?\n/).filter(line => line.startsWith('data:')).map(line => line.slice(5).trimStart()).join('\n')
      if (!raw) return
      const data = JSON.parse(raw)
      if (event === 'delta' && data.delta) onDelta(data.delta)
      if (event === 'result') result = data.result
      if (event === 'error') throw new Error(data.message || 'AI 口语建议失败')
    }
    while (true) { const { value, done } = await reader.read(); buffer += decoder.decode(value || new Uint8Array(), { stream: !done }); const blocks = buffer.split(/\r?\n\r?\n/); buffer = blocks.pop() || ''; blocks.forEach(consume); if (done) break }
    if (buffer.trim()) consume(buffer)
    return result
  },
}

export const writing = {
  basicEvaluate: (text, prompt = '', cefrLevel = 'B1') =>
    http.post('/writing/evaluate/basic', { text, prompt, cefrLevel }),
  evaluate: (text, prompt = '', cefrLevel = 'B1') =>
    http.post('/writing/evaluate', { text, prompt, cefrLevel }),
  async evaluateStream(text, prompt = '', cefrLevel = 'B1', onDelta = () => {}) {
    const baseUrl = (import.meta.env.VITE_API_BASE_URL || '/api/v1').replace(/\/$/, '')
    const requestId = newRequestId('writing')
    const response = await fetch(`${baseUrl}/writing/evaluate/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Request-Id': requestId,
        Authorization: `Bearer ${localStorage.getItem('lexical_token') || ''}`,
      },
      body: JSON.stringify({ text, prompt, cefrLevel }),
    })
    if (!response.ok) {
      let message = `请求失败 (${response.status})`
      try {
        const body = await response.json()
        message = body.message || body.detail || message
      } catch (_) { /* response was not JSON */ }
      const error = new Error(message)
      error.status = response.status
      error.requestId = response.headers.get('X-Request-Id') || requestId
      throw error
    }
    if (!response.body) throw new Error('浏览器不支持流式响应')

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''
    let finalResult = null

    const consumeEvent = (block) => {
      const lines = block.split(/\r?\n/)
      const event = lines.find(line => line.startsWith('event:'))?.slice(6).trim() || 'message'
      const data = lines
        .filter(line => line.startsWith('data:'))
        .map(line => line.slice(5).trimStart())
        .join('\n')
      if (!data) return
      const payload = JSON.parse(data)
      if (event === 'delta' && payload.delta) onDelta(payload.delta)
      if (event === 'result') finalResult = payload.result
      if (event === 'error') throw new Error(payload.message || 'AI 评测失败')
    }

    while (true) {
      const { value, done } = await reader.read()
      buffer += decoder.decode(value || new Uint8Array(), { stream: !done })
      const blocks = buffer.split(/\r?\n\r?\n/)
      buffer = blocks.pop() || ''
      for (const block of blocks) consumeEvent(block)
      if (done) break
    }
    if (buffer.trim()) consumeEvent(buffer)
    if (!finalResult) throw new Error('AI 流已结束，但没有返回评测结果')
    return finalResult
  },
}

export const learning = {
  progress: (storyId) => http.get('/learning/progress', { params: { storyId } }),
  recordActivity: (payload) => http.post('/learning/activity', payload),
}

export const ai = {
  // Story generation includes input and output safety checks, so it can take
  // longer than ordinary API calls. Keep the normal client timeout unchanged.
  generateStoryOptions: (payload) => http.post('/ai/story-options', payload, { timeout: 120000 }),
  continueInteractiveStory: (payload) => http.post('/ai/story-turn', payload, { timeout: 120000 }),
  askReading: (question, storyId, chapterId) =>
    http.post('/ai/reading/ask', { question, storyId, chapterId }, { timeout: 120000 }),
  askAssistant: (question, storyId = null, chapterId = null, context = null) =>
    http.post('/ai/assistant/ask', { question, storyId, chapterId, context }, { timeout: 120000 }),
  async askAssistantStream(question, storyId = null, chapterId = null, onDelta = () => {}, context = null, onStatus = () => {}) {
    const baseUrl = (import.meta.env.VITE_API_BASE_URL || '/api/v1').replace(/\/$/, '')
    const requestId = newRequestId('assistant')
    const response = await fetch(`${baseUrl}/ai/assistant/ask/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'text/event-stream',
        'Cache-Control': 'no-cache',
        'X-Request-Id': requestId,
        Authorization: `Bearer ${localStorage.getItem('lexical_token') || ''}`,
      },
      body: JSON.stringify({ question, storyId, chapterId, context }),
    })
    if (!response.ok || !response.body) {
      let message = `小镜请求失败 (${response.status})`
      try { message = (await response.json())?.message || message } catch (_) { /* non-JSON error body */ }
      const error = new Error(message)
      error.requestId = response.headers.get('X-Request-Id') || requestId
      throw error
    }
    const reader = response.body.getReader(); const decoder = new TextDecoder('utf-8')
    let buffer = ''; let result = null
    const consume = (block) => {
      const event = block.match(/^event:\s*(.+)$/m)?.[1]?.trim() || 'message'
      const raw = block.split(/\r?\n/).filter(line => line.startsWith('data:')).map(line => line.slice(5).trimStart()).join('\n')
      if (!raw) return
      const data = JSON.parse(raw)
      if (event === 'delta' && data.delta) onDelta(data.delta)
      if (event === 'status' && data.message) onStatus(data.message)
      if (event === 'result') result = data.result
      if (event === 'error') throw new Error(data.message || '小镜暂时无法回答')
    }
    while (true) {
      const { value, done } = await reader.read()
      buffer += decoder.decode(value || new Uint8Array(), { stream: !done })
      const blocks = buffer.split(/\r?\n\r?\n/); buffer = blocks.pop() || ''
      blocks.forEach(consume)
      if (done) break
    }
    if (buffer.trim()) consume(buffer)
    if (!result) throw new Error('小镜回答已结束，但没有返回结果')
    return result
  },
  readingInsight: (storyId, chapterId) =>
    http.post('/ai/reading/insight', { storyId, chapterId }, { timeout: 120000 }),
  quota: () => http.get('/ai/quota'),
}

export const payments = {
  plans: () => http.get('/payments/plans'),
  createOrder: (planCode) => http.post('/payments/orders', { planCode }),
  mockPay: (orderNo) => http.post(`/payments/orders/${encodeURIComponent(orderNo)}/mock-pay`),
}

export const notifications = {
  list: () => http.get('/notifications'),
  markRead: (id) => http.patch(`/notifications/${id}/read`),
  markAllRead: () => http.patch('/notifications/read-all'),
}

export const notebook = {
  list: (params) => http.get('/notebook', { params }),
  stats: () => http.get('/notebook/stats'),
  add: (payload) => http.post('/notebook', payload),
  remove: (vocabularyId) => http.delete(`/notebook/${vocabularyId}`),
  addToReview: (vocabularyId) => http.post(`/notebook/${vocabularyId}/review-queue`),
  reviewQueue: (limit) => http.get('/notebook/review/queue', { params: { limit } }),
  submitReview: (payload) => http.post('/notebook/review/submit', payload),
}
