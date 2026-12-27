<template>
  <AppLayout>
    <main
      class="library-page flex-grow w-full max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop py-8 md:py-12"
    >
      <!-- Header -->
      <header class="mb-8 space-y-2">
        <h1 class="font-h1-mobile md:font-h1 text-h1-mobile md:text-h1 text-on-surface">
          全部故事库
        </h1>
        <p class="font-body text-body text-on-surface-variant">
          探索所有可用剧情，按你的兴趣和水平找到最适合的内容
        </p>
      </header>

      <div class="flex flex-col lg:flex-row gap-8">
        <!-- Sidebar Filters (Desktop) -->
        <aside class="hidden lg:block w-64 flex-shrink-0">
          <div
            class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-6 lg:sticky lg:top-[100px] space-y-6"
          >
            <div
              v-for="filter in sidebarFilters"
              :key="filter.key"
              class="space-y-3"
            >
              <h3
                class="font-label text-label uppercase tracking-wider text-on-surface-variant font-bold"
              >
                {{ filter.label }}
              </h3>
              <div class="flex flex-wrap gap-2">
                <button
                  v-for="opt in filter.options"
                  :key="opt.value"
                  class="px-3 py-1.5 rounded-full font-label text-label whitespace-nowrap transition-colors border"
                  :class="
                    filter.selected === opt.value
                      ? 'bg-primary/10 text-primary border-primary/30 font-bold'
                      : 'bg-surface-container text-on-surface-variant border-transparent hover:bg-surface-container-high'
                  "
                  @click="filter.selected = opt.value"
                >
                  {{ opt.label }}
                </button>
              </div>
            </div>

            <button
              class="w-full h-10 rounded-full bg-surface-container text-on-surface-variant font-label text-label hover:bg-surface-container-high transition-colors"
              @click="resetFilters"
            >
              重置筛选
            </button>
          </div>
        </aside>

        <!-- Main Column -->
        <section class="flex-grow min-w-0 space-y-6">
          <!-- Search + View toggle -->
          <div class="flex flex-col md:flex-row gap-4 items-stretch md:items-center">
            <!-- Search Input -->
            <div class="relative flex-grow">
              <span
                class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline text-2xl"
                >search</span
              >
              <input
                v-model="searchInput"
                class="w-full pl-14 pr-6 py-3 bg-surface-container-lowest border border-outline-variant rounded-full focus:ring-2 focus:ring-primary/40 focus:border-primary font-body text-body outline-none text-on-surface placeholder:text-outline transition-all"
                placeholder="搜索故事名称、描述或关键词..."
                type="text"
                @input="onSearchInput"
              />
            </div>

            <!-- Mobile Filters Toggle -->
            <button
              class="lg:hidden h-12 px-4 bg-surface-container-lowest border border-outline-variant rounded-full font-label text-label flex items-center gap-2 hover:bg-surface-container transition-colors"
              @click="showMobileFilters = true"
            >
              <span class="material-symbols-outlined">tune</span>
              筛选
            </button>

            <!-- View Toggle -->
            <div
              class="flex-shrink-0 bg-surface-container rounded-full p-1 flex items-center border border-outline-variant"
            >
              <button
                class="px-3 py-1.5 rounded-full font-label text-label transition-colors flex items-center gap-1"
                :class="
                  viewMode === 'grid'
                    ? 'bg-primary text-on-primary shadow-sm'
                    : 'text-on-surface-variant'
                "
                aria-label="网格视图"
                @click="viewMode = 'grid'"
              >
                <span class="material-symbols-outlined text-[18px]">grid_view</span>
                <span class="hidden md:inline">网格</span>
              </button>
              <button
                class="px-3 py-1.5 rounded-full font-label text-label transition-colors flex items-center gap-1"
                :class="
                  viewMode === 'list'
                    ? 'bg-primary text-on-primary shadow-sm'
                    : 'text-on-surface-variant'
                "
                aria-label="列表视图"
                @click="viewMode = 'list'"
              >
                <span class="material-symbols-outlined text-[18px]">view_list</span>
                <span class="hidden md:inline">列表</span>
              </button>
            </div>
          </div>

          <!-- Mobile Filters Drawer -->
          <transition name="slide-down">
            <div
              v-if="showMobileFilters"
              class="lg:hidden bg-surface-container-lowest rounded-[20px] border border-outline-variant p-4 space-y-5"
            >
              <div class="flex items-center justify-between">
                <h3 class="font-section-title text-section-title text-on-surface">
                  筛选条件
                </h3>
                <button
                  class="text-on-surface-variant"
                  aria-label="关闭"
                  @click="showMobileFilters = false"
                >
                  <span class="material-symbols-outlined">close</span>
                </button>
              </div>
              <div v-for="filter in sidebarFilters" :key="filter.key" class="space-y-2">
                <h4
                  class="font-label text-label uppercase tracking-wider text-on-surface-variant font-bold"
                >
                  {{ filter.label }}
                </h4>
                <div class="flex flex-wrap gap-2">
                  <button
                    v-for="opt in filter.options"
                    :key="opt.value"
                    class="px-3 py-1.5 rounded-full font-label text-label transition-colors border"
                    :class="
                      filter.selected === opt.value
                        ? 'bg-primary/10 text-primary border-primary/30 font-bold'
                        : 'bg-surface-container text-on-surface-variant border-transparent'
                    "
                    @click="filter.selected = opt.value"
                  >
                    {{ opt.label }}
                  </button>
                </div>
              </div>
            </div>
          </transition>

          <!-- Sort + Count -->
          <div class="flex items-center justify-between flex-wrap gap-2">
            <p class="font-caption text-caption text-on-surface-variant">
              找到
              <span class="text-primary font-bold">{{ filteredStories.length }}</span>
              个故事
            </p>
            <div class="flex items-center gap-2">
              <span class="font-caption text-caption text-on-surface-variant"
                >排序:</span
              >
              <select
                v-model="sortBy"
                class="bg-surface-container-lowest border border-outline-variant rounded-full px-4 py-1.5 font-label text-label text-on-surface focus:outline-none focus:ring-2 focus:ring-primary/40"
              >
                <option value="latest">最新</option>
                <option value="popular">最热</option>
                <option value="alpha">字母</option>
              </select>
            </div>
          </div>

          <!-- Story Grid -->
          <transition name="fade" mode="out-in">
            <div
              v-if="viewMode === 'grid'"
              key="grid"
              class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6"
            >
              <article
                v-for="story in paginatedStories"
                :key="story.id"
                class="bg-surface-container-lowest rounded-[24px] overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] hover:border-primary/30 hover:shadow-[0_18px_42px_rgba(72,57,142,0.14)] hover:-translate-y-1 transition-all duration-300 group cursor-pointer relative"
                @click="goToStory(story.id, 'start')"
              >
                <div class="aspect-[3/4] overflow-hidden relative">
                  <img
                    class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                    :src="story.cover"
                    :alt="story.title"
                    v-img-error:story
                  />
                  <span
                    class="absolute top-3 left-3 px-2.5 py-1 rounded-full font-label text-[11px] text-on-primary font-bold backdrop-blur-sm"
                    :style="{ backgroundColor: story.levelColor }"
                    >{{ story.level }}</span
                  >
                  <div
                    class="absolute top-3 right-3 px-2 py-1 rounded-full bg-surface/80 backdrop-blur-sm font-caption text-caption text-on-surface font-bold flex items-center gap-1"
                  >
                    <span
                      class="material-symbols-outlined text-[14px] text-accent"
                      style="font-variation-settings: 'FILL' 1;"
                      >star</span
                    >
                    {{ story.rating }}
                  </div>

                  <!-- Hover Overlay -->
                  <div
                    class="absolute inset-0 bg-gradient-to-t from-[#292440]/95 via-[#42386d]/76 to-[#6859cd]/25 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex flex-col items-center justify-center gap-3 p-6"
                  >
                    <button
                      class="w-full h-11 px-4 bg-gradient-to-r from-[#6859cd] to-[#8879e1] text-on-primary font-label text-label rounded-[14px] shadow-[0_10px_22px_rgba(43,32,99,0.34)] flex items-center justify-center gap-2 transition-all hover:-translate-y-0.5 hover:brightness-105"
                      @click.stop="goToStory(story.id, 'start')"
                    >
                      <span class="material-symbols-outlined text-[18px]"
                        >play_arrow</span
                      >
                      开始学习
                    </button>
                    <button
                      class="w-full h-11 px-4 bg-white/95 text-on-surface font-label text-label rounded-[14px] flex items-center justify-center gap-2 transition-colors hover:bg-white"
                      @click.stop="goToStory(story.id)"
                    >
                      <span class="material-symbols-outlined text-[18px]"
                        >visibility</span
                      >
                      查看详情
                    </button>
                    <button
                      class="w-full h-10 px-4 bg-transparent text-surface-container-lowest border border-surface-container-lowest/45 font-label text-label rounded-[14px] flex items-center justify-center gap-2 hover:bg-surface-container-lowest/10 transition-colors"
                      @click.stop="toggleStoryFavorite(story.id)"
                    >
                      <span
                        class="material-symbols-outlined text-[18px]"
                        :class="story.favorited ? 'filled text-rose' : ''"
                        >{{ story.favorited ? 'favorite' : 'bookmark_add' }}</span
                      >
                      {{ story.favorited ? '已收藏' : '加入收藏' }}
                    </button>
                  </div>
                </div>

                <div class="p-4 space-y-2">
                  <div class="flex items-center gap-1 text-accent">
                    <span
                      v-for="n in 5"
                      :key="n"
                      class="material-symbols-outlined text-[14px]"
                                            :class="'filled'"
                      >{{
                        n <= Math.round(story.rating) ? 'star' : 'star_outline'
                      }}</span
                    >
                    <span class="font-caption text-caption text-outline ml-1"
                      >({{ story.reviewCount }})</span
                    >
                  </div>
                  <h3
                    class="font-section-title text-section-title text-on-surface truncate"
                  >
                    {{ story.title }}
                  </h3>
                  <p
                    class="font-caption text-caption text-on-surface-variant line-clamp-2"
                  >
                    {{ story.description }}
                  </p>
                  <div
                    class="flex items-center gap-4 pt-1 font-caption text-caption text-on-surface-variant"
                  >
                    <span class="flex items-center gap-1">
                      <span class="material-symbols-outlined text-[14px]"
                        >menu_book</span
                      >
                      {{ story.chapters }} 章
                    </span>
                    <span class="flex items-center gap-1">
                      <span class="material-symbols-outlined text-[14px]"
                        >schedule</span
                      >
                      {{ story.duration }}
                    </span>
                  </div>
                </div>
              </article>
            </div>

            <!-- List View -->
            <div v-else key="list" class="space-y-3">
              <article
                v-for="story in paginatedStories"
                :key="story.id"
                class="bg-surface-container-lowest rounded-[20px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-4 flex gap-4 cursor-pointer hover:-translate-y-0.5 transition-all"
                @click="goToStory(story.id, 'start')"
              >
                <div class="w-24 h-32 rounded-[12px] overflow-hidden flex-shrink-0 relative">
                  <img
                    class="w-full h-full object-cover"
                    :src="story.cover"
                    :alt="story.title"
                    v-img-error:story
                  />
                  <span
                    class="absolute top-1 left-1 px-1.5 py-0.5 rounded-full font-label text-[9px] text-on-primary font-bold"
                    :style="{ backgroundColor: story.levelColor }"
                    >{{ story.level }}</span
                  >
                </div>
                <div class="flex-grow min-w-0 flex flex-col gap-2">
                  <div class="flex items-start justify-between gap-2">
                    <h3
                      class="font-section-title text-section-title text-on-surface truncate"
                    >
                      {{ story.title }}
                    </h3>
                    <span
                      class="flex items-center gap-1 font-caption text-caption text-accent flex-shrink-0"
                    >
                      <span
                        class="material-symbols-outlined text-[14px]"
                        style="font-variation-settings: 'FILL' 1;"
                        >star</span
                      >
                      {{ story.rating }}
                    </span>
                  </div>
                  <p
                    class="font-caption text-caption text-on-surface-variant line-clamp-2"
                  >
                    {{ story.description }}
                  </p>
                  <div class="flex items-center gap-2 flex-wrap">
                    <span
                      v-for="tag in story.tags"
                      :key="tag"
                      class="px-2 py-0.5 rounded-full bg-surface-container text-on-surface-variant font-caption text-[10px]"
                      >{{ tag }}</span
                    >
                  </div>
                  <div
                    class="flex items-center gap-4 font-caption text-caption text-on-surface-variant mt-auto"
                  >
                    <span class="flex items-center gap-1">
                      <span class="material-symbols-outlined text-[14px]"
                        >menu_book</span
                      >
                      {{ story.chapters }} 章
                    </span>
                    <span class="flex items-center gap-1">
                      <span class="material-symbols-outlined text-[14px]"
                        >schedule</span
                      >
                      {{ story.duration }}
                    </span>
                    <span class="flex items-center gap-1">
                      <span class="material-symbols-outlined text-[14px]"
                        >group</span
                      >
                      {{ story.students }}
                    </span>
                  </div>
                </div>
              </article>
            </div>
          </transition>

          <!-- Empty State -->
          <div
            v-if="filteredStories.length === 0"
            class="bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] p-12 text-center"
          >
            <span
              class="material-symbols-outlined text-outline text-[64px] mx-auto"
              >search_off</span
            >
            <h3 class="font-h3 text-h3 text-on-surface mt-4">
              没有找到匹配的故事
            </h3>
            <p class="font-body text-body text-on-surface-variant mt-2">
              尝试调整筛选条件或更换关键词
            </p>
            <button
              class="mt-6 h-11 px-6 bg-primary text-on-primary font-label text-label rounded-full hover:bg-primary-fixed-dim transition-colors"
              @click="resetFilters"
            >
              重置筛选
            </button>
          </div>

          <!-- Pagination -->
          <div
            v-if="filteredStories.length > pageSize"
            class="flex justify-center pt-4"
          >
            <button
              v-if="hasMore"
              class="h-12 px-8 bg-surface-container-lowest border border-outline-variant rounded-full font-label text-label text-on-surface hover:bg-surface-container transition-colors flex items-center gap-2"
              @click="loadMore"
            >
              加载更多
              <span class="material-symbols-outlined text-[18px]">expand_more</span>
            </button>
            <p v-else class="font-caption text-caption text-outline">
              已显示全部 {{ filteredStories.length }} 个故事
            </p>
          </div>
        </section>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, reactive, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { stories as storiesApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'

const router = useRouter()

const searchInput = ref('')
const searchQuery = ref('')
const showMobileFilters = ref(false)
const viewMode = ref('grid')
const sortBy = ref('latest')
const pageSize = ref(9)
const currentPage = ref(1)
const loading = ref(false)

// 故事数据 (从 API 加载)
const stories = ref([])
const storiesTotal = ref(0)

let searchDebounce = null

const onSearchInput = () => {
  if (searchDebounce) clearTimeout(searchDebounce)
  searchDebounce = setTimeout(() => {
    searchQuery.value = searchInput.value.trim().toLowerCase()
    currentPage.value = 1
  }, 300)
}

/**
 * 加载故事列表 (从真实 API)
 */
const levelColorMap = {
  A1: '#34A853', A2: '#34A853',
  B1: '#6859CD', B2: '#8879E1',
  C1: '#EA4335', C2: '#EA4335',
}

const categoryToTopic = {
  business: 'business', campus: 'campus', dining: 'campus',
  travel: 'travel', hotel: 'travel', academic: 'campus',
  sci: 'scifi', scifi: 'scifi', mystery: 'mystery',
  history: 'history', romance: 'romance', daily: 'campus',
}

const coverPool = [
  'https://images.unsplash.com/photo-1686315179231-f63e5c8d6d06?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=1200&q=80',
]
const coverFor = (id) => coverPool[Number(id || 0) % coverPool.length]

const loadStories = async () => {
  // 首次加载显示 loading，后续静默刷新
  if (stories.value.length === 0) loading.value = true
  try {
    const data = await storiesApi.list({ pageSize: 50 })
    const rawList = data?.list || []
    // 把后端 story 数据适配到 UI 期望的字段
    stories.value = rawList.map(s => {
      const tags = typeof s.tags === 'string'
        ? JSON.parse(s.tags || '[]')
        : (s.tags || [])
      return {
        ...s,
        cover: s.coverImageUrl || coverFor(s.id),
        level: s.cefrLevel,
        levelColor: levelColorMap[s.cefrLevel] || '#7857F8',
        chapters: s.totalChapters,
        duration: s.estimatedMinutes,
        tags,
        topic: categoryToTopic[s.category] || 'all',
        difficulty: s.difficulty || 1,
        status: 'new',
        students: (s.studentsCount || 0).toLocaleString(),
        reviewCount: s.reviewCount || 0,
        rating: s.rating || 4.5,
        favorited: s.favorited || false,
      }
    })
    storiesTotal.value = data?.total || stories.value.length
  } catch (e) {
    console.error('加载故事失败:', e)
    stories.value = []
    storiesTotal.value = 0
  } finally {
    loading.value = false
  }
}

// 不再每 30 秒全量拉列表：仅在页面重新可见时刷新一次。
const refreshIfVisible = () => {
  if (document.visibilityState === 'visible') loadStories()
}

onMounted(() => {
  loadStories()
  document.addEventListener('visibilitychange', refreshIfVisible)
})
onBeforeUnmount(() => {
  document.removeEventListener('visibilitychange', refreshIfVisible)
})

const sidebarFilters = reactive([
  {
    key: 'topic',
    label: '题材',
    selected: 'all',
    options: [
      { value: 'all', label: '全部' },
      { value: 'campus', label: '校园' },
      { value: 'business', label: '商务' },
      { value: 'travel', label: '旅行' },
      { value: 'romance', label: '浪漫' },
      { value: 'scifi', label: '科幻' },
      { value: 'mystery', label: '悬疑' },
      { value: 'history', label: '历史' },
    ],
  },
  {
    key: 'level',
    label: 'CEFR 等级',
    selected: 'all',
    options: [
      { value: 'all', label: '全部' },
      { value: 'A1-A2', label: 'A1-A2' },
      { value: 'B1-B2', label: 'B1-B2' },
      { value: 'C1-C2', label: 'C1-C2' },
    ],
  },
  {
    key: 'difficulty',
    label: '难度',
    selected: 'all',
    options: [
      { value: 'all', label: '全部' },
      { value: '1', label: '★' },
      { value: '2', label: '★★' },
      { value: '3', label: '★★★' },
    ],
  },
  {
    key: 'duration',
    label: '时长',
    selected: 'all',
    options: [
      { value: 'all', label: '全部' },
      { value: 'short', label: '<30分钟' },
      { value: 'medium', label: '30-60分钟' },
      { value: 'long', label: '>60分钟' },
    ],
  },
  {
    key: 'status',
    label: '状态',
    selected: 'all',
    options: [
      { value: 'all', label: '全部' },
      { value: 'new', label: '未开始' },
      { value: 'progress', label: '进行中' },
      { value: 'done', label: '已完成' },
    ],
  },
])

const resetFilters = () => {
  sidebarFilters.forEach((f) => (f.selected = 'all'))
  searchInput.value = ''
  searchQuery.value = ''
  currentPage.value = 1
}


const levelMap = {
  A1: 'A1-A2',
  A2: 'A1-A2',
  B1: 'B1-B2',
  B2: 'B1-B2',
  C1: 'C1-C2',
  C2: 'C1-C2',
}

const filteredStories = computed(() => {
  let list = stories.value

  // Topic filter
  const topicFilter = sidebarFilters.find((f) => f.key === 'topic').selected
  if (topicFilter !== 'all') {
    list = list.filter((s) => s.topic === topicFilter)
  }

  // Level filter
  const levelFilter = sidebarFilters.find((f) => f.key === 'level').selected
  if (levelFilter !== 'all') {
    list = list.filter((s) => levelMap[s.level] === levelFilter)
  }

  // Difficulty filter
  const diffFilter = sidebarFilters.find((f) => f.key === 'difficulty').selected
  if (diffFilter !== 'all') {
    list = list.filter((s) => s.difficulty === Number(diffFilter))
  }

  // Duration filter
  const durFilter = sidebarFilters.find((f) => f.key === 'duration').selected
  if (durFilter !== 'all') {
    if (durFilter === 'short') list = list.filter((s) => s.duration < 30)
    else if (durFilter === 'medium')
      list = list.filter((s) => s.duration >= 30 && s.duration <= 60)
    else if (durFilter === 'long') list = list.filter((s) => s.duration > 60)
  }

  // Status filter
  const statusFilter = sidebarFilters.find((f) => f.key === 'status').selected
  if (statusFilter !== 'all') {
    list = list.filter((s) => s.status === statusFilter)
  }

  // Search
  if (searchQuery.value) {
    const q = searchQuery.value
    list = list.filter(
      (s) =>
        s.title.toLowerCase().includes(q) ||
        s.description.toLowerCase().includes(q) ||
        s.tags.some((t) => t.toLowerCase().includes(q))
    )
  }

  // Sort
  if (sortBy.value === 'alpha') {
    list = [...list].sort((a, b) => (a.title || '').localeCompare(b.title || ''))
  } else if (sortBy.value === 'popular') {
    list = [...list].sort((a, b) => (b.reviewCount || 0) - (a.reviewCount || 0))
  } else {
    list = [...list].sort((a, b) => (b.id || 0) - (a.id || 0))
  }

  return list
})

const paginatedStories = computed(() => {
  return filteredStories.value.slice(0, currentPage.value * pageSize.value)
})

const hasMore = computed(
  () => paginatedStories.value.length < filteredStories.value.length
)

const loadMore = () => {
  currentPage.value += 1
}

watch(viewMode, () => {
  currentPage.value = 1
})

const goToStory = (id, mode) => {
  if (mode === 'start') {
    // 直接跳到故事详情, 让用户从那里选择章节, 避免硬编码 chapterId
    router.push(`/story/${id}?intent=阅读`)
  } else {
    router.push(`/story/${id}`)
  }
}

const toggleStoryFavorite = (id) => {
  const s = stories.value.find((x) => x.id === id)
  if (s) s.favorited = !s.favorited
}
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.3s ease;
  overflow: hidden;
}
.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  max-height: 0;
}
.slide-down-enter-to,
.slide-down-leave-from {
  opacity: 1;
  max-height: 1200px;
}
</style>
