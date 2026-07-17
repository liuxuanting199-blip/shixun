import type {
  HeroData, TodayChapter, StorySummary, AIAssistance,
  StatItem, JourneyData, DashboardData
} from '@/types/dashboard'

const DELAY = 200

const HERO_IMG = 'https://lh3.googleusercontent.com/aida-public/AB6AXuBpFYGRq5AOxZKywdrkyDW7FJ5nyZzjBKsMFna9-6j8LBRWE6Wn6AdIQHInBatWQthrRPVirIiwDITNDmHqrw0FdNqeQPmO3QA16VaGtxQ31dINM0cBc4r6TEPLVc2UuVM5IoRtBeiVDzqorKZfGZDW27ebn2pbwbPdcB7FgIR2EsXXB-MJ8vqiGCruODLvbPFEM_IfbPr9HlXA73FSEmbkqx3iouEwG-FBIpD1yV4YLj93Zup2Rz9xPc0C80pFXhakBEqPlteP0w0'
const IMG_CAMPUS = 'https://lh3.googleusercontent.com/aida-public/AB6AXuAS6-CBEnTUPUOpRahhJC48L6N53nDS1iniykvf1b7Y6o_M2uJDnQ6jDQZ_mjNYNjhDhnH9Zxg89i4FoNdnMf7NbMOfrTrd9YrjwxqI3jqmefh1hTByrasFgj7zYvdmo8q_1rZ8UrIeQY8rTgSuPHT1H8bvK4d_vJbxM-tNueQVXhu1KuQglltulnAlkl-lCyYHhxiXup1K5LN_JtUSAc0F3Uzw4wOE_hnR0VjuAkqGtHXqHes4s-hDsZQtJcZqVlH-8GFbHLDuLks'
const IMG_COFFEE = 'https://lh3.googleusercontent.com/aida-public/AB6AXuAzYd6z9YBkkB4Npd3VLBY-hacmqAtr03ow6pZqdhtt_Ya9PwO5WprIjBtNLF55aV5RTpqCgsVjOMmIqouv1M-HFuc16SRbdC91P16-plpTR-OaGNQBgCv71ES9a0_goaqYFPKue9rhWBFkTuW3b9LjmZwBnakc7ZNfdWx__LwRb7qvVRdJvcJWiJ9d5Gl0RdvC5Jic8mKORgLrjxRNEs1R7wZLbj5U04YTRjl5nKLdq-QDoupRhkwaqsLhNNHd79WvjnlCT4KFCp4'

export function fetchDashboard(): Promise<DashboardData> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      hero: {
        title: '早安，李晓。',
        subtitle: '连续学习 12 天。保持热情。',
        imageUrl: HERO_IMG
      } satisfies HeroData,
      todayChapter: {
        title: 'Business Interview, Chapter 05',
        subtitle: 'Emily 的第一次面试。重点关注专业自我介绍和情境应对。',
        progress: 72,
        badges: [
          { text: 'B1', variant: 'brand' },
          { text: '45分钟', icon: 'schedule', variant: 'muted' }
        ],
        step: 1
      } satisfies TodayChapter,
      stories: [
        { id: 'campus-life', title: 'Campus Life', chapterInfo: '第 12 / 15 章', cover: IMG_CAMPUS, progress: 80 },
        { id: 'coffee-shop', title: 'Coffee Shop', chapterInfo: '第 2 / 8 章', cover: IMG_COFFEE, progress: 30 }
      ] satisfies StorySummary[],
      ai: {
        title: 'AI 建议',
        body: '您的商务词汇听力理解能力有所提高。尝试接下来挑战高级播客模块，以巩固这些成果。',
        ctaText: '开始模块'
      } satisfies AIAssistance,
      stats: [
        { icon: 'calendar_today', value: '18', label: '活跃天数', trend: { direction: 'flat', text: '稳定' } },
        { icon: 'timer', value: '56', label: '学习时长(小时)' },
        { icon: 'menu_book', value: '25', label: '已学章节', trend: { direction: 'up', text: '+5%' } },
        { icon: 'sort_by_alpha', value: '3850', label: '掌握词汇' }
      ] satisfies StatItem[],
      journey: {
        levels: ['A1', 'A2', 'B1', 'B2', 'C1'],
        currentIndex: 2,
        currentLabel: '进行中'
      } satisfies JourneyData
    } satisfies DashboardData), DELAY)
  })
}
