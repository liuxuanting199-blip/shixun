import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import type { UserSettings } from '@/types'

/**
 * settings store
 * User-set learning/notifications/AI/engine preferences.
 * Persists to localStorage; submits to backend on save.
 */
const STORAGE_KEY = 'ls_settings'

const defaultSettings: UserSettings = {
  learning: {
    accent: 'us',
    listeningSpeed: '1.0x',
    dailyReminder: { enabled: true, time: '20:00' }
  },
  notifications: { email: true, push: false },
  aiAndTheme: {
    aiModel: 'openai',
    language: 'zh',
    theme: 'light'
  },
  privacy: { publicProfile: true, anonymousRanking: false },
  engine: {
    asrModel: 'whisper-1',
    ttsVoice: 'alloy',
    apiKeys: {}
  }
}

function loadFromStorage(): UserSettings {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return defaultSettings
    return { ...defaultSettings, ...JSON.parse(raw) }
  } catch {
    return defaultSettings
  }
}

export const useSettingsStore = defineStore('settings', () => {
  const draft = ref<UserSettings>(loadFromStorage())

  watch(
    draft,
    (val) => {
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(val))
      } catch {
        /* noop */
      }
    },
    { deep: true }
  )

  function reset() {
    draft.value = JSON.parse(JSON.stringify(defaultSettings))
  }

  return { draft, reset }
})
