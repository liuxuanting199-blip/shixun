import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Story, Chapter, StoryFilter } from '@/types'

/**
 * story store
 * Stories list + chapter cache for the learning flow.
 */
export const useStoryStore = defineStore('story', () => {
  const stories = ref<Story[]>([])
  const chaptersById = ref<Record<string, Chapter>>({})
  const currentChapterId = ref<string | null>(null)
  const filter = ref<StoryFilter>({
    categories: ['全部', '校园', '商务', '旅行', '浪漫', '科幻'],
    active: '全部'
  })

  const currentChapter = computed<Chapter | null>(() => {
    const id = currentChapterId.value
    return id ? (chaptersById.value[id] ?? null) : null
  })

  function setStories(list: Story[]) {
    stories.value = list
  }
  function setChapter(ch: Chapter) {
    chaptersById.value[ch.id] = ch
  }
  function setCurrentChapterId(id: string | null) {
    currentChapterId.value = id
  }
  function setFilterActive(name: string) {
    filter.value.active = name
  }

  return {
    stories,
    chaptersById,
    currentChapterId,
    filter,
    currentChapter,
    setStories,
    setChapter,
    setCurrentChapterId,
    setFilterActive
  }
})
