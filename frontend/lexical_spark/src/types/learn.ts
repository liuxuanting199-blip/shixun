/**
 * Learn session types (runtime learning state).
 * Covers C1 Reading, C5 Speaking, C6 Listening, C7 Writing.
 */

export type LearnMode = 'reading' | 'listening' | 'speaking' | 'writing'

export interface ReadingSession {
  chapterId: string
  highlightedWordId: string | null        // clicked interactive word
}

export interface ListeningSession {
  chapterId: string
  audioCurrentTime: number
  audioSpeed: '0.75x' | '1.0x' | '1.25x' | '1.5x'
  activeTab: 'blind' | 'detail' | 'transcript' | 'shadow'
  isPlaying: boolean
}

export interface SpeakingScore {
  total: number                           // 0-100
  pronunciation: number                   // 0-100
  grammar: number
  vocabulary: number
  fluency: number
  label: '优秀' | '良好' | '一般' | '需改进'
}

export interface SpeakingMessage {
  from: 'ai' | 'user'
  avatar?: string
  text: string
  transcript?: string
  audioUrl?: string
  timestamp: number
}

export interface SpeakingSession {
  chapterId: string
  messages: SpeakingMessage[]
  liveTranscript: string
  audioBlob?: Blob
  score?: SpeakingScore
  isRecording: boolean
}

export interface WritingFeedback {
  total: number
  grammar: number
  vocabulary: number
  coherence: number
  rewrite?: { before: string; after: string }
  improvements?: string[]
}

export interface WritingSession {
  chapterId: string
  taskId: string
  draft: string
  wordCount: number
  feedback?: WritingFeedback
}

export interface LearnSession {
  mode: LearnMode
  chapterId: string
  currentStep: 1 | 2 | 3 | 4               // Reading → Listening → Speaking → Writing
  progress: number                        // 0-100
  startedAt: string
  reading?: ReadingSession
  listening?: ListeningSession
  speaking?: SpeakingSession
  writing?: WritingSession
}

export const STEP_ORDER: LearnMode[] = ['reading', 'listening', 'speaking', 'writing']

export function nextStep(current: LearnMode): LearnMode | null {
  const idx = STEP_ORDER.indexOf(current)
  if (idx < 0 || idx === STEP_ORDER.length - 1) return null
  return STEP_ORDER[idx + 1]
}
