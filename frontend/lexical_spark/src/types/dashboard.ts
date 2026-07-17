// Dashboard types — referenced from services/dashboard.ts
export interface HeroData {
  title: string
  subtitle: string
  imageUrl: string
}

export interface TodayChapterBadge {
  text: string
  icon?: string
  variant?: 'brand' | 'muted'
}

export interface TodayChapter {
  title: string
  subtitle: string
  progress: number
  badges: TodayChapterBadge[]
  step: number
}

export interface StorySummary {
  id: string
  title: string
  chapterInfo: string
  cover: string
  progress: number
}

export interface AIAssistance {
  title: string
  body: string
  ctaText: string
}

export interface StatItem {
  icon: string
  value: string
  label: string
  trend?: { direction: 'up' | 'down' | 'flat'; text: string }
}

export interface JourneyData {
  levels: string[]
  currentIndex: number
  currentLabel: string
}

export interface DashboardData {
  hero: HeroData
  todayChapter: TodayChapter
  stories: StorySummary[]
  ai: AIAssistance
  stats: StatItem[]
  journey: JourneyData
}
