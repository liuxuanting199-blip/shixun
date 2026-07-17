/**
 * Service entry. Granular service modules are added per-feature:
 *
 *   services/user.ts       → api(USER_PROFILE), api(USER_STATS)
 *   services/story.ts      → api(STORIES_LIST), api(STORY_DETAIL), ...
 *   services/vocabulary.ts → api(VOCAB_LIST), api(VOCAB_REVIEW)
 *   services/learn.ts      → api(SPEAKING_SCORE), api(WRITING_FEEDBACK)
 *   services/admin.ts      → api(ADMIN_STATS), ...
 *   services/diagnostic.ts → api(DIAGNOSTIC_QUESTIONS), api(DIAGNOSTIC_SUBMIT)
 *
 * Each will live in its own file as we build per page.
 */

export { http, api } from './http'
export { MOCK_NAMES } from './mock'
