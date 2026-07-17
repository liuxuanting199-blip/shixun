import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserProfile, UserSettings, UserStats } from '@/types'

/**
 * user store
 * Single source of truth for the authenticated user, settings, and stats.
 * Replace mocked data with API calls as each page is built.
 */
export const useUserStore = defineStore('user', () => {
  const profile = ref<UserProfile | null>(null)
  const settings = ref<UserSettings | null>(null)
  const stats = ref<UserStats | null>(null)

  const isLoggedIn = computed(() => !!profile.value)
  const isAdmin = computed(() => profile.value?.plan === 'premium')
  const cefr = computed(() => profile.value?.cefr ?? 'A1')

  function setProfile(p: UserProfile | null) {
    profile.value = p
  }
  function setSettings(s: UserSettings | null) {
    settings.value = s
  }
  function setStats(s: UserStats | null) {
    stats.value = s
  }
  function logout() {
    profile.value = null
    settings.value = null
    stats.value = null
    localStorage.removeItem('ls_token')
  }

  return {
    profile,
    settings,
    stats,
    isLoggedIn,
    isAdmin,
    cefr,
    setProfile,
    setSettings,
    setStats,
    logout
  }
})
