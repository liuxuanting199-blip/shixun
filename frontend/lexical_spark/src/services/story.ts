import type { Story, StoryFilter } from '@/types/story'

const DELAY = 200

const IMG_CAMPUS = 'https://lh3.googleusercontent.com/aida-public/AB6AXuAS6-CBEnTUPUOpRahhJC48L6N53nDS1iniykvf1b7Y6o_M2uJDnQ6jDQZ_mjNYNjhDhnH9Zxg89i4FoNdnMf7NbMOfrTrd9YrjwxqI3jqmefh1hTByrasFgj7zYvdmo8q_1rZ8UrIeQY8rTgSuPHT1H8bvK4d_vJbxM-tNueQVXhu1KuQglltulnAlkl-lCyYHhxiXup1K5LN_JtUSAc0F3Uzw4wOE_hnR0VjuAkqGtHXqHes4s-hDsZQtJcZqVlH-8GFbHLDuLks'
const IMG_COFFEE = 'https://lh3.googleusercontent.com/aida-public/AB6AXuAzYd6z9YBkkB4Npd3VLBY-hacmqAtr03ow6pZqdhtt_Ya9PwO5WprIjBtNLF55aV5RTpqCgsVjOMmIqouv1M-HFuc16SRbdC91P16-plpTR-OaGNQBgCv71ES9a0_goaqYFPKue9rhWBFkTuW3b9LjmZwBnakc7ZNfdWx__LwRb7qvVRdJvcJWiJ9d5Gl0RdvC5Jic8mKORgLrjxRNEs1R7wZLbj5U04YTRjl5nKLdq-QDoupRhkwaqsLhNNHd79WvjnlCT4KFCp4'
const IMG_INTERVIEW = 'https://lh3.googleusercontent.com/aida-public/AB6AXuB7jZq1mZKz7x9Q2wLhVG7fP6nT3xJ5mC8vN1qK4wA3dF8eR0tY7uI2oP9sA6vB4cX1zL3hJ8kN2mT5rQ7wE0'

export function fetchStories(): Promise<{ stories: Story[]; filter: StoryFilter }> {
  return new Promise((resolve) => {
    setTimeout(() => resolve({
      stories: [
        {
          id: 'campus-life',
          title: 'Campus Life',
          subtitle: '校园生活的点点滴滴',
          cover: IMG_CAMPUS,
          cefr: 'A2',
          tags: ['校园', '生活'],
          estimatedTime: 45,
          totalChapters: 15,
          status: 'published',
          authorId: 'system',
          updatedAt: '2026-07-01',
          progress: 80
        },
        {
          id: 'coffee-shop',
          title: 'Coffee Shop',
          subtitle: '咖啡馆日常英语',
          cover: IMG_COFFEE,
          cefr: 'B1',
          tags: ['生活', '商务'],
          estimatedTime: 60,
          totalChapters: 8,
          status: 'published',
          authorId: 'system',
          updatedAt: '2026-07-10',
          progress: 30
        },
        {
          id: 'business-interview',
          title: 'Business Interview',
          subtitle: '商务面试实战',
          cover: IMG_INTERVIEW,
          cefr: 'B1',
          tags: ['商务'],
          estimatedTime: 45,
          totalChapters: 10,
          status: 'published',
          authorId: 'system',
          updatedAt: '2026-07-15',
          progress: 0
        }
      ] satisfies Story[],
      filter: {
        categories: ['全部', '校园', '商务', '生活', '旅行'],
        active: '全部'
      } satisfies StoryFilter
    }), DELAY)
  })
}
