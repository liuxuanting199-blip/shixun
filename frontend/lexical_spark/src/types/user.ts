/**
 * User domain types
 * Inferred from UI drafts (lexical_spark_2, _8, _9) + V6 doc.
 */

export type CEFRLevel = 'A1' | 'A2' | 'B1' | 'B2' | 'C1' | 'C2'

export interface UserProfile {
  id: string
  nickname: string
  email: string
  avatar: string
  cefr: CEFRLevel
  cefrScore: number                    // e.g. B1.2
  streakDays: number
  joinedAt: string                     // ISO
  plan: 'free' | 'premium'
}

export type Accent = 'us' | 'uk'
export type ListeningSpeed = '0.75x' | '1.0x' | '1.25x' | '1.5x'
export type AIModel = 'openai' | 'deepseek' | 'siliconflow'
export type ASRModel = 'whisper-1' | 'local-whisper'
export type TTSVoice = 'alloy' | 'echo' | 'nova'
export type ThemeMode = 'light' | 'dark'
export type Language = 'en' | 'zh'

export interface LearningSettings {
  accent: Accent
  listeningSpeed: ListeningSpeed
  dailyReminder: { enabled: boolean; time: string }   // time: '20:00'
}

export interface NotificationSettings {
  email: boolean
  push: boolean
}

export interface AIAndThemeSettings {
  aiModel: AIModel
  language: Language
  theme: ThemeMode
}

export interface PrivacySettings {
  publicProfile: boolean
  anonymousRanking: boolean
}

export interface ApiKeyConfig {
  // BYOK mode: stored encrypted server-side (Spring Boot AES).
  // Frontend only displays masked last-4.
  openai?: string
  deepseek?: string
  siliconflow?: string
}

export interface EngineConfig {
  asrModel: ASRModel
  ttsVoice: TTSVoice
  apiKeys: ApiKeyConfig
}

export interface UserSettings {
  learning: LearningSettings
  notifications: NotificationSettings
  aiAndTheme: AIAndThemeSettings
  privacy: PrivacySettings
  engine: EngineConfig
}

export interface HeatmapCell {
  level: 0 | 1 | 2 | 3 | 4
}

export interface UserStats {
  activeDays: number
  studyHours: number
  learnedChapters: number
  vocabSize: number
  radar: {
    vocabulary: number   // 0-100
    grammar: number
    listening: number
    speaking: number
    reading: number
  }
  heatmap: HeatmapCell[][]              // 40 weeks × 7 days
}
