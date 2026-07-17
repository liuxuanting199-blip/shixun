import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { LearnSession, LearnMode } from '@/types'

/**
 * learn store
 * Runtime state for the 4-step learning flow per chapter.
 * Single-session at a time; reset on chapter change.
 */
export const useLearnStore = defineStore('learn', () => {
  const session = ref<LearnSession | null>(null)

  function startSession(chapterId: string) {
    session.value = {
      mode: 'reading',
      chapterId,
      currentStep: 1,
      progress: 0,
      startedAt: new Date().toISOString()
    }
  }
  function setStep(step: 1 | 2 | 3 | 4) {
    if (!session.value) return
    session.value.currentStep = step
  }
  function setMode(mode: LearnMode) {
    if (!session.value) return
    session.value.mode = mode
  }
  function updateProgress(p: number) {
    if (!session.value) return
    session.value.progress = Math.max(0, Math.min(100, p))
  }
  function endSession() {
    session.value = null
  }

  return { session, startSession, setStep, setMode, updateProgress, endSession }
})
