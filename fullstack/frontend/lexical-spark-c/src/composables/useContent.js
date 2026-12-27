import { ref, computed } from 'vue'
import { stories as storiesApi, chapters as chaptersApi, vocabulary as vocabularyApi } from '@/api'
import localApi from '@/data/localApi'

/**
 * 统一内容加载器 - 生产环境只使用真实 API。
 *
 * 关键改进:
 * 1. 仅在显式设置 VITE_DEMO_MODE=true 时允许本地演示数据
 * 2. 兼容后端同时返回 `chapters` (from include) 和 `chapterList` (renamed) 两种字段
 * 3. storyId 支持字符串 (如 'business-interview') 和数字
 */
export function useContent() {
  const demoMode = import.meta.env.VITE_DEMO_MODE === 'true'
  const loading = ref(false)
  const error = ref('')

  // 故事列表
  const storyList = ref([])
  const storyListTotal = ref(0)
  const fetchStories = async (params = {}) => {
    loading.value = true
    error.value = ''
    try {
      const data = await storiesApi.list(params)
      const list = data?.list || []
      if (list.length === 0 && demoMode) {
        const local = localApi.getLocalStories(params)
        storyList.value = local.list
        storyListTotal.value = local.total
      } else {
        storyList.value = list
        storyListTotal.value = data.total || list.length
      }
      return data
    } catch (e) {
      error.value = e.message
      if (demoMode) {
        const local = localApi.getLocalStories(params)
        storyList.value = local.list
        storyListTotal.value = local.total
      } else {
        storyList.value = []
        storyListTotal.value = 0
      }
      return null
    } finally {
      loading.value = false
    }
  }

  // 单个故事 + 章节列表 (兼容多种字段名)
  const story = ref(null)
  const chapterList = ref([])
  const fetchStory = async (storyId) => {
    loading.value = true
    error.value = ''
    try {
      const data = await storiesApi.detail(storyId)
      // 后端同时返回 chapters (来自 include) 和 chapterList (重命名后), 任选其一
      const list = data?.chapterList || data?.chapters || []
      if (list.length === 0 && demoMode) {
        const local = localApi.getLocalStoryDetail(storyId)
        if (local) {
          story.value = local
          chapterList.value = local.chapterList || []
        } else {
          story.value = data?.story || data
          chapterList.value = list
        }
      } else {
        story.value = data?.story || data
        chapterList.value = list
      }
      return data
    } catch (e) {
      error.value = e.message
      const local = demoMode ? localApi.getLocalStoryDetail(storyId) : null
      if (local && demoMode) {
        story.value = local
        chapterList.value = local.chapterList || []
      } else {
        story.value = null
        chapterList.value = []
      }
      return null
    } finally {
      loading.value = false
    }
  }

  // 单个章节 (通过 storyId + chapterId 或 chapterId)
  const chapter = ref(null)
  const fetchChapter = async (chapterIdOrStoryId, chapterIdMaybe) => {
    loading.value = true
    error.value = ''
    try {
      // 兼容两种调用: fetchChapter(chapterId) 或 fetchChapter(storyId, chapterId)
      let result
      if (chapterIdMaybe !== undefined) {
        result = await chaptersApi.detail(chapterIdOrStoryId, chapterIdMaybe)
      } else {
        result = await chaptersApi.detail(chapterIdOrStoryId)
      }
      const generatedWritingPrompt = result?.writingPrompt
      chapter.value = result?.chapter || result
      if (generatedWritingPrompt && chapter.value) {
        chapter.value = { ...chapter.value, writingPrompt: generatedWritingPrompt }
      }
      if (!chapter.value?.readingContentEn && demoMode) {
        const storyId = result?.story?.id || chapterIdOrStoryId
        const localChapter = localApi.getLocalChapterDetail(storyId, chapterIdMaybe || chapterIdOrStoryId)
        if (localChapter) {
          chapter.value = {
            ...localChapter,
            ...(generatedWritingPrompt ? { writingPrompt: generatedWritingPrompt } : {}),
          }
        }
      }
      return chapter.value
    } catch (e) {
      error.value = e.message
      chapter.value = null
      if (demoMode && chapterIdMaybe !== undefined) {
        const local = localApi.getLocalChapterDetail(chapterIdOrStoryId, chapterIdMaybe)
        if (local) chapter.value = local
      } else if (demoMode) {
        // 只有 chapterId 时, 尝试在所有故事中找
        for (const story of localApi.getLocalStories({}).list) {
          const found = localApi.getLocalChapterDetail(story.id, chapterIdOrStoryId)
          if (found) {
            chapter.value = found
            break
          }
        }
      }
      return chapter.value
    } finally {
      loading.value = false
    }
  }

  // 词汇列表
  const wordList = ref([])
  const wordTotal = ref(0)
  const fetchVocabulary = async (params = {}) => {
    loading.value = true
    error.value = ''
    try {
      const data = await vocabularyApi.list(params)
      const list = data?.list || []
      if (list.length === 0 && demoMode) {
        const local = localApi.getLocalVocabulary(params)
        wordList.value = local.list
        wordTotal.value = local.total
      } else {
        wordList.value = list
        wordTotal.value = data.total || list.length
      }
      return data
    } catch (e) {
      error.value = e.message
      if (demoMode) {
        const local = localApi.getLocalVocabulary(params)
        wordList.value = local.list
        wordTotal.value = local.total
      } else {
        wordList.value = []
        wordTotal.value = 0
      }
      return null
    } finally {
      loading.value = false
    }
  }

  return {
    loading,
    error,
    storyList,
    storyListTotal,
    chapterList,
    story,
    chapter,
    wordList,
    wordTotal,
    fetchStories,
    fetchStory,
    fetchChapter,
    fetchVocabulary,
  }
}
