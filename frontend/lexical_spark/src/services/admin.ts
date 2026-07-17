import type { AdminStats, AdminUserRow, AdminUserStats, AdminStoryRow, ContentFilters, UserFilters, ActivityItem } from '@/types/admin'

const DELAY = 200

export function fetchAdminStats(): Promise<AdminStats> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      storyCount: 24,
      chapterCount: 168,
      publishedCount: 142,
      draftCount: 26,
      trends: {
        stories: '+12%',
        chapters: '+8%',
        published: '+15%',
        drafts: 'stable'
      }
    } satisfies AdminStats), DELAY)
  })
}

export function fetchAdminUsers(_filters?: UserFilters): Promise<{ rows: AdminUserRow[]; stats: AdminUserStats }> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      rows: [
        { id: 'u1', nickname: '张伟', email: 'zhang@example.com', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=Zhang', cefr: 'B2', cefrLabelEn: 'B2 Upper Int.', completedStories: 8, chapterCount: 42, studyHours: '84h 12m', streakDays: 30, lastSeenAgo: '2 分钟前', status: 'active' },
        { id: 'u2', nickname: '李娜', email: 'lina@example.com', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=Lina', cefr: 'B1', cefrLabelEn: 'B1 Intermediate', completedStories: 5, chapterCount: 28, studyHours: '56h 30m', streakDays: 12, lastSeenAgo: '1 小时前', status: 'active' },
        { id: 'u3', nickname: '王鹏', email: 'wang@example.com', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=Wang', cefr: 'A2', cefrLabelEn: 'A2 Elementary', completedStories: 3, chapterCount: 15, studyHours: '32h 45m', streakDays: 5, lastSeenAgo: '3 天前', status: 'inactive' }
      ] satisfies AdminUserRow[],
      stats: { total: 1284, showing: 10 } satisfies AdminUserStats
    }), DELAY)
  })
}

export function fetchAdminStories(_filters?: ContentFilters): Promise<{ rows: AdminStoryRow[] }> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      rows: [
        { id: 's1', title: 'Campus Life', subtitle: '校园生活的点点滴滴', cefr: 'A2', cefrLabelEn: 'A2 Elementary', chapterCount: 15, studyDuration: '45分钟', cover: 'https://lh3.googleusercontent.com/aida-public/AB6AXuAS6-CBEnTUPUOpRahhJC48L6N53nDS1iniykvf1b7Y6o_M2uJDnQ6jDQZ_mjNYNjhDhnH9Zxg89i4FoNdnMf7NbMOfrTrd9YrjwxqI3jqmefh1hTByrasFgj7zYvdmo8q_1rZ8UrIeQY8rTgSuPHT1H8bvK4d_vJbxM-tNueQVXhu1KuQglltulnAlkl-lCyYHhxiXup1K5LN_JtUSAc0F3Uzw4wOE_hnR0VjuAkqGtHXqHes4s-hDsZQtJcZqVlH-8GFbHLDuLks', updatedAt: '2026-07-01', status: 'published' },
        { id: 's2', title: 'Coffee Shop', subtitle: '咖啡馆日常英语', cefr: 'B1', cefrLabelEn: 'B1 Intermediate', chapterCount: 8, studyDuration: '1.5小时', cover: 'https://lh3.googleusercontent.com/aida-public/AB6AXuAzYd6z9YBkkB4Npd3VLBY-hacmqAtr03ow6pZqdhtt_Ya9PwO5WprIjBtNLF55aV5RTpqCgsVjOMmIqouv1M-HFuc16SRbdC91P16-plpTR-OaGNQBgCv71ES9a0_goaqYFPKue9rhWBFkTuW3b9LjmZwBnakc7ZNfdWx__LwRb7qvVRdJvcJWiJ9d5Gl0RdvC5Jic8mKORgLrjxRNEs1R7wZLbj5U04YTRjl5nKLdq-QDoupRhkwaqsLhNNHd79WvjnlCT4KFCp4', updatedAt: '2026-07-10', status: 'published' }
      ] satisfies AdminStoryRow[]
    }), DELAY)
  })
}

export function fetchAdminActivity(): Promise<ActivityItem[]> {
  return new Promise((resolve) => {
    setTimeout(() => resolve([
      { id: 'a1', type: 'new', actor: '张伟', target: 'Business Interview', timeAgo: '5 分钟前' },
      { id: 'a2', type: 'publish', actor: '李娜', target: 'Coffee Shop Chapter 08', timeAgo: '1 小时前' },
      { id: 'a3', type: 'edit', actor: '王鹏', target: 'Campus Life Chapter 12', timeAgo: '3 小时前' }
    ] satisfies ActivityItem[]), DELAY)
  })
}
