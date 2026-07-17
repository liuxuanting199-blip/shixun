import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { ReminderState } from '@/types'

/**
 * reminder store
 * Today's learning reminder modal state, shown from Dashboard.
 */
export const useReminderStore = defineStore('reminder', () => {
  const state = ref<ReminderState>({
    open: false,
    illustration: '',
    title: '今日学习提醒',
    body: '你今天还没开始学习，坚持就是进步。',
    recommended: undefined,
    primaryLabel: '开始学习',
    secondaryLabel: '稍后再说'
  })

  function open(payload?: Partial<ReminderState>) {
    state.value = { ...state.value, ...payload, open: true }
  }
  function close() {
    state.value.open = false
  }

  return { state, open, close }
})
