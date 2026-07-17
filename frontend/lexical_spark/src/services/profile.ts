import type { UserProfile, UserStats } from '@/types/user'

const DELAY = 200

export function fetchProfile(): Promise<{ profile: UserProfile; stats: UserStats }> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      profile: {
        id: 'user-1',
        nickname: '李晓',
        email: 'lixiao@example.com',
        avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=Lixiao',
        cefr: 'B1',
        cefrScore: 1.8,
        streakDays: 12,
        joinedAt: '2026-01-15',
        plan: 'premium'
      } satisfies UserProfile,
      stats: {
        activeDays: 18,
        studyHours: 56,
        learnedChapters: 25,
        vocabSize: 3850,
        radar: {
          vocabulary: 78,
          grammar: 65,
          listening: 72,
          speaking: 58,
          reading: 85
        },
        heatmap: Array.from({ length: 40 }, () =>
          Array.from({ length: 7 }, () => ({ level: Math.floor(Math.random() * 4) as 0 | 1 | 2 | 3 | 4 }))
        )
      } satisfies UserStats
    }), DELAY)
  })
}
