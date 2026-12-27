/**
 * 本地 Fallback API - 后端无响应时, 使用本地 seed 数据
 * 保证 UI 在网络故障时也能正常展示
 */
import seedContent from '@/data/seedContent'

/**
 * 获取故事列表 (fallback)
 */
export function getLocalStories(params = {}) {
  let list = seedContent.stories.map(s => ({ ...s }))
  if (params.category) {
    list = list.filter(s => s.category === params.category)
  }
  return {
    list,
    total: list.length,
    page: params.page || 1,
    pageSize: params.pageSize || 20,
  }
}

/**
 * 获取故事详情 (fallback)
 */
export function getLocalStoryDetail(storyId) {
  const id = Number(storyId)
  const story = seedContent.stories.find(s => s.id === id)
  if (!story) return null
  const chapterList = seedContent.getChapterListForStory(id)
  const vocabularies = seedContent.getVocabularyForStory(id)
  return {
    ...story,
    chapters: chapterList,
    chapterList,
    vocabularies,
    favorited: false,
    progressInfo: { progressCount: 0, progress: 0 },
  }
}

/**
 * 获取章节详情 (fallback)
 */
export function getLocalChapterDetail(storyId, chapterId) {
  const sid = Number(storyId)
  const story = seedContent.stories.find(s => s.id === sid)
  if (!story) return null
  const chapter = seedContent.getChapterById(sid, chapterId)
  if (!chapter) return null
  return {
    ...chapter,
    story: {
      id: story.id,
      title: story.title,
      titleCn: story.titleCn,
      cefrLevel: story.cefrLevel,
    },
  }
}

/**
 * 获取词汇列表 (fallback)
 */
export function getLocalVocabulary(params = {}) {
  const sid = Number(params.storyId || params.chapterId)
  const words = seedContent.getVocabularyForStory(sid)
  return { list: words, total: words.length }
}

export default {
  getLocalStories,
  getLocalStoryDetail,
  getLocalChapterDetail,
  getLocalVocabulary,
}