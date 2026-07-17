import { defineStore } from 'pinia'
import { ref } from 'vue'
import type {
  AdminStats,
  PendingPublishItem,
  ActivityItem,
  AdminStoryRow,
  AdminUserRow,
  ContentFilters,
  UserFilters,
  AdminDraftChapter
} from '@/types'

/**
 * admin store
 * Studio state for B-end.
 */
export const useAdminStore = defineStore('admin', () => {
  const stats = ref<AdminStats | null>(null)
  const pendingPublish = ref<PendingPublishItem[]>([])
  const activityFeed = ref<ActivityItem[]>([])
  const stories = ref<AdminStoryRow[]>([])
  const users = ref<AdminUserRow[]>([])
  const draftChapters = ref<AdminDraftChapter[]>([])

  const contentFilters = ref<ContentFilters>({
    categories: ['全部', '商务', '校园', '旅行', '餐饮', '酒店'],
    active: '全部'
  })
  const userFilters = ref<UserFilters>({
    cefr: 'all',
    status: 'all'
  })

  // ===== Setters =====
  function setStats(s: AdminStats | null) {
    stats.value = s
  }
  function setPendingPublish(items: PendingPublishItem[]) {
    pendingPublish.value = items
  }
  function setActivity(items: ActivityItem[]) {
    activityFeed.value = items
  }
  function setStories(rows: AdminStoryRow[]) {
    stories.value = rows
  }
  function setUsers(rows: AdminUserRow[]) {
    users.value = rows
  }
  function setDraftChapters(items: AdminDraftChapter[]) {
    draftChapters.value = items
  }
  function setContentFilterActive(name: string) {
    contentFilters.value.active = name
  }
  function setUserCefr(c: UserFilters['cefr']) {
    userFilters.value.cefr = c
  }
  function setUserStatus(s: UserFilters['status']) {
    userFilters.value.status = s
  }

  return {
    stats,
    pendingPublish,
    activityFeed,
    stories,
    users,
    draftChapters,
    contentFilters,
    userFilters,
    setStats,
    setPendingPublish,
    setActivity,
    setStories,
    setUsers,
    setDraftChapters,
    setContentFilterActive,
    setUserCefr,
    setUserStatus
  }
})
