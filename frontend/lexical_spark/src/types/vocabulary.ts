/**
 * Vocabulary Notebook types
 * Inferred from C4 (Notebook) and B2 (Editor vocabulary tab).
 */

import type { CEFRLevel } from './user'

export type VocabSource = 'reading' | 'listening' | 'speaking' | 'writing'

export interface VocabItem {
  id: string
  word: string
  phonetic: string                        // /səˈblaɪm/
  pos: string                             // noun, verb, adj, adv...
  meaningZh: string                       // 释义（中文）
  englishDef: string                      // English definition
  example: string
  cefr: CEFRLevel
  sourceChapterId: string
  dateAdded: string                       // ISO
  isStarred: boolean
  // Mastery 0-100 calculated from SRS review results (Forgot/Hard/Good/Easy)
  masteryLevel: number
  audioUrl?: string
}

export interface VocabStats {
  total: number
  todayNew: number
  thisWeek: number
  masteryRate: number                     // 0-1
}

export interface VocabFilters {
  active: 'all' | VocabSource
}

/**
 * SRS review result — used by mastery calculation
 */
export type ReviewResult = 'forgot' | 'hard' | 'good' | 'easy'

export interface ReviewLog {
  vocabId: string
  result: ReviewResult
  reviewedAt: string                      // ISO
}

export const REVIEW_WEIGHTS: Record<ReviewResult, number> = {
  forgot: 0,
  hard: 0.25,
  good: 0.6,
  easy: 1.0
}

export function calcMastery(logs: ReviewLog[]): number {
  if (!logs.length) return 0
  const sum = logs.reduce((acc, l) => acc + REVIEW_WEIGHTS[l.result], 0)
  return Math.min(100, Math.round((sum / logs.length) * 100))
}
