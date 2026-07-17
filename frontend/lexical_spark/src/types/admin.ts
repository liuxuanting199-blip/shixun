/**
 * Admin / Studio types
 * Inferred from B1, B2, B3, B4 (Studio side).
 */

import type { CEFRLevel } from './user'
import type { StoryStatus } from './story'

export interface AdminUserRow {
  id: string
  nickname: string
  email: string
  avatar: string
  cefr: CEFRLevel
  cefrLabelEn: string                     // "B2 Upper Int." etc.
  completedStories: number
  chapterCount: number
  studyHours: string                      // "84h 12m"
  streakDays: number
  lastSeenAgo: string                     // "2 分钟前"
  status: 'active' | 'inactive' | 'restricted'
}

export interface AdminUserStats {
  total: number                           // 1284
  showing: number                         // 10
}

export interface AdminStats {
  storyCount: number                      // 24
  chapterCount: number                    // 168
  publishedCount: number                  // 142
  draftCount: number                      // 26
  trends: {
    stories: string                       // '+12%'
    chapters: string
    published: string
    drafts: string                        // 'stable'
  }
}

export interface PendingPublishItem {
  id: string
  title: string
  modifiedBy: string
  modifiedAgo: string
}

export interface ActivityItem {
  id: string
  type: 'new' | 'edit' | 'publish' | 'delete'
  actor: string
  target: string
  timeAgo: string
}

export interface AdminStoryRow {
  id: string
  title: string
  subtitle: string
  cefr: CEFRLevel
  cefrLabelEn: string
  chapterCount: number
  studyDuration: string                    // '45分钟' / '1.5小时'
  cover: string
  updatedAt: string
  status: StoryStatus
}

export interface AdminDraftChapter {
  id: string
  order: number
  title: string
}

export interface VocabEditorRow {
  id: string
  word: string
  phonetic: string
  meaning: string
  example: string
}

export interface ContentFilters {
  categories: string[]
  active: string
}

export interface UserFilters {
  cefr: 'all' | CEFRLevel
  status: 'all' | 'active' | 'inactive' | 'restricted'
}
