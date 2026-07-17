import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { VocabItem, VocabStats, VocabFilters, ReviewLog, ReviewResult } from '@/types'

/**
 * vocabulary store
 * Personal notebook + SRS review queue.
 */
export const useVocabularyStore = defineStore('vocabulary', () => {
  const list = ref<VocabItem[]>([])
  const stats = ref<VocabStats | null>(null)
  const filters = ref<VocabFilters>({ active: 'all' })

  const totalCount = computed(() => list.value.length)
  const filteredList = computed<VocabItem[]>(() => {
    return filters.value.active === 'all'
      ? list.value
      : list.value.filter((v) => v.id /* TODO: source-based filter when field lands */)
  })

  function setList(items: VocabItem[]) {
    list.value = items
  }
  function setStats(s: VocabStats | null) {
    stats.value = s
  }
  function setFilter(active: VocabFilters['active']) {
    filters.value.active = active
  }
  /**
   * Apply a review result, recalc mastery for the matching vocab item.
   * Mastery uses an exponential moving average weighted by ReviewResult.
   */
  function applyReview(vocabId: string, result: ReviewResult) {
    const item = list.value.find((v) => v.id === vocabId)
    if (!item) return
    const log: ReviewLog = {
      vocabId,
      result,
      reviewedAt: new Date().toISOString()
    }
    const weights: Record<ReviewResult, number> = {
      forgot: 0,
      hard: 0.25,
      good: 0.6,
      easy: 1.0
    }
    const target = Math.round(weights[result] * 100)
    // EMA: 70% previous + 30% new
    item.masteryLevel = Math.round(item.masteryLevel * 0.7 + target * 0.3)
    return log
  }

  return {
    list,
    stats,
    filters,
    totalCount,
    filteredList,
    setList,
    setStats,
    setFilter,
    applyReview
  }
})
