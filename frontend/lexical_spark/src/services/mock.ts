/**
 * Mock router — name → handler.
 * Real data will come from Spring Boot later. Each handler returns a Promise
 * shaped exactly like the planned backend response.
 *
 * All handlers receive an extra artificial delay for realism.
 */

const DELAY = 300

function delay<T>(value: T, ms = DELAY): Promise<T> {
  return new Promise((resolve) => setTimeout(() => resolve(value), ms))
}

export const mockRouter = (name: string, _body?: unknown, _params?: unknown) => {
  // Handlers live in topic-specific mock modules and will be moved there
  // once we start filling them in per page.
  console.warn(`[mock] No handler for "${name}", returning empty.`)
  return delay({ code: 0, data: null })
}

export const MOCK_NAMES = {
  // User
  USER_PROFILE: 'user.profile',
  USER_STATS: 'user.stats',
  USER_SETTINGS: 'user.settings',
  // Story
  STORIES_LIST: 'story.list',
  STORY_DETAIL: 'story.detail',
  CHAPTER_DETAIL: 'chapter.detail',
  CHAPTER_TRANSCRIPT: 'chapter.transcript',
  // Vocabulary
  VOCAB_LIST: 'vocab.list',
  VOCAB_REVIEW: 'vocab.review',
  // Learn
  SPEAKING_SCORE: 'learn.speaking.score',
  WRITING_FEEDBACK: 'learn.writing.feedback',
  // Admin
  ADMIN_STATS: 'admin.stats',
  ADMIN_STORIES: 'admin.stories',
  ADMIN_USERS: 'admin.users',
  // Diagnostic
  DIAGNOSTIC_QUESTIONS: 'diagnostic.questions',
  DIAGNOSTIC_SUBMIT: 'diagnostic.submit'
} as const
