const storageKey = () => {
  try {
    const id = JSON.parse(localStorage.getItem('lexical_user') || '{}').id
    return `lexical-assistant-context:${id || 'guest'}`
  } catch { return 'lexical-assistant-context:guest' }
}
const EVENT_NAME = 'lexical-assistant-context'

// This is deliberately limited to visible learning material. Never put free-form
// drafts, authentication data, recordings, or other private page state here.
export const publishAssistantContext = (context) => {
  const value = { ...context, updatedAt: Date.now() }
  sessionStorage.setItem(storageKey(), JSON.stringify(value))
  window.dispatchEvent(new CustomEvent(EVENT_NAME, { detail: value }))
}

export const readAssistantContext = () => {
  try { return JSON.parse(sessionStorage.getItem(storageKey()) || 'null') } catch (_) { return null }
}

export const ASSISTANT_CONTEXT_EVENT = EVENT_NAME
