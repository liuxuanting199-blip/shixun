<template>
  <AppLayout :story-chapter="chapterList[0]">
    <div v-if="loading" class="flex items-center justify-center min-h-[60vh]">
      <div class="text-on-surface-variant">加载中...</div>
    </div>
    <div v-else-if="error" class="p-8 text-center">
      <div class="text-error mb-4">{{ error }}</div>
      <button @click="loadData" class="px-4 py-2 bg-primary text-on-primary rounded-lg">重试</button>
    </div>
    <div v-else-if="!story" class="p-8 text-center text-on-surface-variant">
      故事不存在
    </div>

    <main v-else class="flex-grow w-full max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop py-8 md:py-12 space-y-12 md:space-y-16">
      <!-- Hero Section -->
      <section class="grid grid-cols-1 md:grid-cols-12 gap-8 md:gap-12 items-start">
        <div class="md:col-span-5 relative aspect-[4/5] rounded-[24px] overflow-hidden bg-surface-container shadow-lg">
          <img v-if="story.coverImageUrl" :src="story.coverImageUrl" :alt="story.title" class="w-full h-full object-cover" v-img-error:story />
          <div v-else class="w-full h-full bg-gradient-to-br from-primary to-secondary flex items-center justify-center">
            <span class="material-symbols-outlined text-on-primary text-9xl">menu_book</span>
          </div>
          <div class="absolute top-4 left-4">
            <span class="px-3 py-1 rounded-full text-caption font-bold"
                  :style="{ backgroundColor: story.levelColor || '#6859CD', color: 'white' }">
              {{ story.cefrLevel }}
            </span>
          </div>
        </div>

        <div class="md:col-span-7 space-y-6">
          <div>
            <p class="font-caption text-caption text-on-surface-variant mb-2">
              {{ story.category }} · {{ chapterList.length }} 章节 · {{ story.estimatedMinutes }} 分钟
            </p>
            <h1 class="font-h1-mobile md:font-h1 text-h1-mobile md:text-h1 text-on-surface">{{ story.title }}</h1>
            <h2 class="font-h3 text-h3 text-on-surface-variant mt-2">{{ story.titleCn }}</h2>
            <p v-if="story.subtitle" class="font-body text-body text-on-surface-variant mt-3">{{ story.subtitle }}</p>
          </div>

          <p class="font-body text-body text-on-surface">{{ story.description }}</p>

          <!-- Stats -->
          <div class="grid grid-cols-3 gap-4">
            <div class="bg-surface-container-lowest rounded-[16px] p-4 text-center">
              <div class="font-h3 text-h3 text-primary">{{ story.viewCount || 0 }}</div>
              <div class="font-caption text-caption text-on-surface-variant">学习人数</div>
            </div>
            <div class="bg-surface-container-lowest rounded-[16px] p-4 text-center">
              <div class="font-h3 text-h3 text-primary">{{ story.rating || '0.0' }}</div>
              <div class="font-caption text-caption text-on-surface-variant">平均评分</div>
            </div>
            <div class="bg-surface-container-lowest rounded-[16px] p-4 text-center">
              <div class="font-h3 text-h3 text-primary">{{ chapterList.length }}</div>
              <div class="font-caption text-caption text-on-surface-variant">章节数</div>
            </div>
          </div>

          <!-- Action Buttons -->
          <div class="flex flex-wrap gap-3">
            <button
              v-if="chapterList.length > 0"
              @click="startSkill(intent || 'reading')"
              class="h-14 px-8 rounded-[16px] bg-primary text-on-primary font-label text-label shadow-md hover:opacity-90 transition-opacity flex items-center gap-2"
            >
              <span class="material-symbols-outlined">play_arrow</span>
              {{ intentLabel }}
            </button>
            <button
              class="h-14 w-14 rounded-[16px] border border-outline-variant flex items-center justify-center hover:bg-surface-container"
              @click="toggleFavorite"
            >
              <span class="material-symbols-outlined" :class="favorited ? 'text-error' : ''">
                {{ favorited ? 'favorite' : 'favorite_border' }}
              </span>
            </button>
          </div>

          <!-- Tags -->
          <div v-if="story.tags" class="flex flex-wrap gap-2">
            <span
              v-for="(tag, idx) in parseTags(story.tags)"
              :key="idx"
              class="px-3 py-1 rounded-full bg-surface-container text-caption font-caption text-on-surface-variant"
            >
              #{{ tag }}
            </span>
          </div>
        </div>
      </section>

      <!-- Chapters Section -->
      <section>
        <h2 class="font-h2 text-h2 text-on-surface mb-6">章节目录 ({{ chapterList.length }})</h2>
        <div v-if="chapterList.length === 0" class="text-center py-12 text-on-surface-variant">
          该故事暂无章节内容
        </div>
        <div v-else class="space-y-3">
          <article
            v-for="(chapter, idx) in chapterList"
            :key="chapter.id"
            class="bg-surface-container-lowest rounded-[16px] p-5 hover:shadow-md transition-shadow cursor-pointer"
            @click="goToChapter(chapter)"
          >
            <div class="flex items-start gap-4">
              <div class="flex-shrink-0 w-12 h-12 rounded-full bg-primary-fixed text-primary font-bold flex items-center justify-center">
                {{ chapter.chapterNumber || (idx + 1) }}
              </div>
              <div class="flex-1">
                <div class="flex items-baseline gap-3 mb-1">
                  <h3 class="font-label text-label text-on-surface font-bold">{{ chapter.title }}</h3>
                  <span class="font-caption text-caption text-on-surface-variant">{{ chapter.titleCn }}</span>
                </div>
                <p class="font-caption text-caption text-on-surface-variant line-clamp-2">
                  {{ truncate(chapter.readingContentEn || chapter.summary || '', 120) }}
                </p>
                <div class="flex items-center gap-4 mt-2 text-caption text-on-surface-variant">
                  <span class="flex items-center gap-1">
                    <span class="material-symbols-outlined text-[14px]">schedule</span>
                    {{ chapter.estimatedMinutes }} 分钟
                  </span>
                  <span class="flex items-center gap-1">
                    <span class="material-symbols-outlined text-[14px]">play_circle</span>
                    点击进入 · 阅读/听力/口语/写作
                  </span>
                </div>
              </div>
              <span class="material-symbols-outlined text-on-surface-variant">arrow_forward</span>
            </div>
          </article>
        </div>
      </section>

      <!-- Reviews Section -->
      <section>
        <h2 class="font-h2 text-h2 text-on-surface mb-6">读者评论</h2>
        <div v-if="reviews.length === 0" class="text-center py-8 text-on-surface-variant">
          暂无评论
        </div>
        <div v-else class="space-y-4">
          <article
            v-for="r in reviews"
            :key="r.id"
            class="bg-surface-container-lowest rounded-[16px] p-6"
          >
            <div class="flex items-center gap-3 mb-3">
              <img :src="r.avatar" :alt="r.name" class="w-10 h-10 rounded-full" v-img-error:avatar />
              <div>
                <p class="font-label text-label text-on-surface">{{ r.name }}</p>
                <p class="font-caption text-caption text-on-surface-variant">{{ formatReviewDate(r.createdAt) }} · ⭐ {{ r.rating }}</p>
              </div>
            </div>
            <p class="font-body text-body text-on-surface mb-3">{{ r.comment }}</p>
            <p class="text-caption text-on-surface-variant">{{ formatReviewDate(r.createdAt) }}</p>
          </article>
        </div>
      </section>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { stories as storiesApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'

const route = useRoute()
const router = useRouter()

const story = ref(null)
const chapterList = ref([])
const loading = ref(false)
const error = ref('')
const favorited = ref(false)

// 接收从 StoryCenter 来的 intent (阅读/听力/口语/写作)
const intent = computed(() => route.query.intent || '')
const intentLabel = computed(() => {
  const map = {
    '阅读': '开始阅读',
    '听力': '开始听力',
    '口语': '开始口语',
    '写作': '开始写作',
  }
  return map[intent.value] || '开始学习'
})

const reviews = ref([])

const storyId = computed(() => route.params.storyId)
const coverPool = [
  'https://images.unsplash.com/photo-1686315179231-f63e5c8d6d06?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=1200&q=80',
]
const coverFor = (id) => coverPool[Number(id || 0) % coverPool.length]

const loadData = async () => {
  if (!storyId.value) return
  loading.value = true
  error.value = ''
  try {
    const data = await storiesApi.detail(storyId.value)
    const loadedStory = data?.story || data
    story.value = loadedStory ? { ...loadedStory, coverImageUrl: loadedStory.coverImageUrl || coverFor(loadedStory.id) } : null
    // 兼容: 后端同时返回 chapterList 和 chapters
    chapterList.value = data?.chapterList || data?.chapters || []
    reviews.value = await storiesApi.reviews(storyId.value)
    if (localStorage.getItem('lexical_token')) {
      const state = await storiesApi.favoriteState(storyId.value)
      favorited.value = Boolean(state?.favorited)
    }
  } catch (e) {
    error.value = e.message
    story.value = null
    chapterList.value = []
    reviews.value = []
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
watch(storyId, loadData)

/**
 * 关键: 根据 intent 跳到对应技能页
 * 使用 chapterNumber (1,2,3...) 而不是 chapter.id (数据库主键)
 */
const startSkill = (skillLabel) => {
  if (chapterList.value.length === 0) {
    error.value = '该故事暂无章节, 请稍后再试'
    return
  }
  const firstChapter = chapterList.value[0]
  const num = firstChapter.chapterNumber || firstChapter.id
  const routeMap = {
    '阅读': `/reading/${storyId.value}/${num}`,
    '听力': `/listening/${storyId.value}/${num}`,
    '口语': `/speaking/${storyId.value}/${num}`,
    '写作': `/writing/${storyId.value}/${num}`,
    'reading': `/reading/${storyId.value}/${num}`,
    'listening': `/listening/${storyId.value}/${num}`,
    'speaking': `/speaking/${storyId.value}/${num}`,
    'writing': `/writing/${storyId.value}/${num}`,
  }
  const target = routeMap[skillLabel] || routeMap['阅读']
  router.push(target)
}

const goToChapter = (chapter) => {
  // 使用 chapterNumber (1,2,3...) 而不是 chapter.id
  const num = chapter.chapterNumber || chapter.id
  router.push(`/reading/${storyId.value}/${num}`)
}

const toggleFavorite = async () => {
  if (!localStorage.getItem('lexical_token')) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  try {
    const state = favorited.value
      ? await storiesApi.unfavorite(storyId.value)
      : await storiesApi.favorite(storyId.value)
    favorited.value = Boolean(state?.favorited)
  } catch (e) {
    error.value = e.message || '收藏操作失败'
  }
}

const formatReviewDate = (value) => value ? new Date(value).toLocaleDateString('zh-CN') : ''

const parseTags = (json) => {
  try {
    if (!json) return []
    if (Array.isArray(json)) return json
    return JSON.parse(json)
  } catch { return [] }
}

const truncate = (text, n) => {
  if (!text) return ''
  return text.length > n ? text.substring(0, n) + '...' : text
}
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hide-scrollbar::-webkit-scrollbar { display: none; }
.hide-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }
</style>
