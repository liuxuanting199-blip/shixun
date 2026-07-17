/**
 * Story / Chapter domain types
 * Inferred from C1 (Reading), C3 (Story Center), B1 (Content), B2 (Editor).
 */

import type { CEFRLevel } from './user'

export type StoryStatus = 'draft' | 'published' | 'pending'

export interface Story {
  id: string
  title: string
  subtitle?: string
  cover: string                          // gradient string OR image URL
  cefr: CEFRLevel
  tags: string[]
  estimatedTime: number                  // minutes
  totalChapters: number
  status: StoryStatus
  authorId: string
  updatedAt: string                       // ISO
  progress?: number                       // 0-100 (only meaningful for end-user view)
}

export interface InteractiveWord {
  id: string
  word: string
  range: { start: number; end: number }
  pos: string                             // noun, verb, adj...
  meaning: string
  phonetic: string
  example?: string
}

export interface Paragraph {
  enText: string
  zhText?: string
  interactiveWordIds: string[]
}

export interface TranscriptLine {
  id: string
  text: string
  startTime: number                       // seconds
  endTime: number
  translation?: string
}

export interface SpeakingConfig {
  aiRole: { name: string; avatar?: string }
  systemPrompt: string
  greetings: string
  farewells: string
}

export interface WritingTask {
  id: string
  prompt: string
  requirements: string[]                  // one per line
  aiPromptTemplates: string[]             // for AI rewrite
  referenceAnswer?: string                // for offline self-check
}

export interface ChapterAudio {
  src: string
  duration: number                        // seconds
  waveform: number[]                      // 60 bars
}

export interface Chapter {
  id: string
  storyId: string
  order: number                           // 01, 02...
  title: string
  cefr: CEFRLevel
  paragraphs: Paragraph[]
  interactiveWords: InteractiveWord[]
  audio?: ChapterAudio
  transcript?: TranscriptLine[]
  vocabularyIds: string[]
  speakingConfig?: SpeakingConfig
  writingTasks?: WritingTask[]
}

export interface StoryFilter {
  categories: string[]                    // ['全部','校园','商务',...]
  active: string
}
