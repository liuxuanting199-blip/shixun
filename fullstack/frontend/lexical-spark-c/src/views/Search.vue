<template>
  <AppLayout>
    <main class="flex-grow w-full max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop py-8 md:py-12">
      <!-- Search Header -->
      <header class="mb-8">
        <div
          class="flex items-center bg-surface-container-lowest border border-outline-variant/40 rounded-2xl px-5 h-14 shadow-[0_2px_8px_rgba(0,0,0,0.04)] focus-within:border-primary focus-within:shadow-[0_0_0_3px_rgba(38,80,207,0.15)] transition-all"
        >
          <span class="material-symbols-outlined text-on-surface-variant mr-3 text-[22px]">search</span>
          <input
            ref="searchInput"
            v-model="searchQuery"
            @input="onSearchInput"
            @keyup.enter="executeSearch"
            class="flex-1 bg-transparent border-none focus:ring-0 text-body font-body text-on-surface placeholder:text-on-surface-variant p-0"
            placeholder="搜索故事、单词、章节..."
            type="text"
            autocomplete="off"
          />
          <button
            v-if="searchQuery"
            @click="clearSearch"
            class="ml-2 w-8 h-8 rounded-full flex items-center justify-center hover:bg-surface-container text-on-surface-variant transition-colors"
            aria-label="清除"
          >
            <span class="material-symbols-outlined text-[20px]">close</span>
          </button>
        </div>
      </header>

      <!-- Empty State: Recent + Trending -->
      <div v-if="!hasQuery" class="space-y-10">
        <!-- Recent Searches -->
        <section v-if="recentSearches.length > 0">
          <div class="flex items-center justify-between mb-4 px-2">
            <h2 class="font-h3 text-h3 text-on-surface">最近搜索</h2>
            <button
              @click="clearRecent"
              class="font-label text-label text-on-surface-variant hover:text-primary transition-colors"
            >
              清空
            </button>
          </div>
          <div class="flex flex-wrap gap-2">
            <div
              v-for="(item, idx) in recentSearches"
              :key="idx"
              class="flex items-center gap-1 pl-4 pr-2 py-2 bg-surface-container-lowest border border-outline-variant/30 rounded-full hover:border-primary/40 transition-colors group"
            >
              <button
                @click="applyRecent(item)"
                class="font-body text-body text-on-surface"
              >
                {{ item }}
              </button>
              <button
                @click="removeRecent(idx)"
                class="w-6 h-6 rounded-full flex items-center justify-center hover:bg-surface-container text-on-surface-variant"
                aria-label="删除"
              >
                <span class="material-symbols-outlined text-[16px]">close</span>
              </button>
            </div>
          </div>
        </section>

        <!-- Trending Searches -->
        <section>
          <h2 class="font-h3 text-h3 text-on-surface mb-4 px-2 flex items-center gap-2">
            <span class="material-symbols-outlined text-error">local_fire_department</span>
            搜索建议
          </h2>
          <div class="flex flex-wrap gap-2">
            <button
              v-for="(trend, idx) in trendingSearches"
              :key="idx"
              @click="applyRecent(trend)"
              class="px-4 py-2 bg-surface-container-lowest border border-outline-variant/30 rounded-full font-body text-body text-on-surface hover:border-primary/40 hover:bg-primary/5 transition-colors flex items-center gap-2"
            >
              <span
                class="font-label text-label font-bold w-5 text-center"
                :class="idx < 3 ? 'text-error' : 'text-on-surface-variant'"
              >
                {{ idx + 1 }}
              </span>
              {{ trend }}
            </button>
          </div>
        </section>

        <!-- Browse Categories -->
        <section>
          <h2 class="font-h3 text-h3 text-on-surface mb-4 px-2">浏览分类</h2>
          <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
            <router-link
              v-for="cat in categories"
              :key="cat.name"
              :to="cat.to"
              class="bg-surface-container-lowest border border-outline-variant/30 rounded-[20px] p-5 hover:border-primary/40 hover:shadow-[0_4px_16px_rgba(38,80,207,0.08)] transition-all group"
            >
              <div
                class="w-12 h-12 rounded-xl flex items-center justify-center mb-3"
                :class="cat.bg"
              >
                <span class="material-symbols-outlined text-[24px]" :class="cat.color">{{ cat.icon }}</span>
              </div>
              <p class="font-body text-body font-semibold text-on-surface">{{ cat.name }}</p>
              <p class="font-caption text-caption text-on-surface-variant mt-1">{{ cat.count }}</p>
            </router-link>
          </div>
        </section>
      </div>

      <!-- Results -->
      <div v-else class="space-y-6">
        <!-- Result Tabs -->
        <div class="flex gap-2 overflow-x-auto hide-scrollbar -mx-margin_mobile px-margin_mobile md:mx-0 md:px-0">
          <button
            v-for="tab in resultTabs"
            :key="tab.id"
            @click="activeResultTab = tab.id"
            class="px-4 py-2 rounded-full font-label text-label whitespace-nowrap transition-all border"
            :class="
              activeResultTab === tab.id
                ? 'bg-primary text-on-primary border-primary'
                : 'bg-surface-container-lowest text-on-surface-variant border-outline-variant/30 hover:bg-surface-container'
            "
          >
            {{ tab.label }}
            <span
              v-if="tab.count > 0"
              class="ml-1 px-1.5 rounded-full text-[10px] font-bold"
              :class="activeResultTab === tab.id ? 'bg-white/20 text-on-primary' : 'bg-surface-container text-on-surface-variant'"
            >
              {{ tab.count }}
            </span>
          </button>
        </div>

        <p v-if="loading" class="font-body text-body text-on-surface-variant px-2" role="status">正在检索真实内容…</p>
        <p v-else-if="searchError" class="font-body text-body text-error px-2" role="alert">{{ searchError }}</p>
        <!-- Result Count -->
        <p v-else class="font-body text-body text-on-surface-variant px-2">
          找到 <span class="font-semibold text-on-surface">{{ totalResults }}</span> 个结果
        </p>

        <!-- Stories -->
        <section v-if="showSection('story') && filteredResults.stories.length > 0" class="space-y-3">
          <h3 class="font-label text-label uppercase text-on-surface-variant px-2">故事</h3>
          <div class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] divide-y divide-outline-variant/20 overflow-hidden">
            <router-link
              v-for="story in filteredResults.stories"
              :key="story.id"
              :to="`/story/${story.id}`"
              class="flex gap-4 p-5 hover:bg-surface-bright transition-colors group"
            >
              <div class="w-20 h-28 rounded-xl overflow-hidden flex-shrink-0 bg-primary-fixed">
                <img v-if="story.coverImageUrl" :src="story.coverImageUrl" :alt="story.title" class="w-full h-full object-cover" />
                <div v-else class="w-full h-full flex items-center justify-center text-primary">
                  <span class="material-symbols-outlined text-3xl">auto_stories</span>
                </div>
              </div>
              <div class="flex-1 min-w-0">
                <div class="flex items-center gap-2 mb-1">
                  <span class="px-2 py-0.5 bg-primary/10 text-primary rounded-full font-label text-label">{{ story.cefr }}</span>
                  <span class="font-caption text-caption text-on-surface-variant">{{ story.chapters }} 章节</span>
                </div>
                <h4 class="font-h3 text-h3 text-on-surface mb-1" v-html="highlight(story.title)"></h4>
                <p class="font-body text-body text-on-surface-variant line-clamp-2" v-html="highlight(story.description)"></p>
              </div>
              <span class="material-symbols-outlined text-outline opacity-0 group-hover:opacity-100 transition-opacity self-center">chevron_right</span>
            </router-link>
          </div>
        </section>

        <!-- Chapters -->
        <section v-if="showSection('chapter') && filteredResults.chapters.length > 0" class="space-y-3">
          <h3 class="font-label text-label uppercase text-on-surface-variant px-2">章节</h3>
          <div class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] divide-y divide-outline-variant/20 overflow-hidden">
            <router-link
              v-for="chapter in filteredResults.chapters"
              :key="chapter.id"
              :to="`/reading/${chapter.storyId}/${chapter.chapterNumber}`"
              class="block p-5 hover:bg-surface-bright transition-colors group"
            >
              <p class="font-caption text-caption text-on-surface-variant mb-1">{{ chapter.storyTitle }}</p>
              <h4 class="font-h3 text-h3 text-on-surface mb-2" v-html="highlight(chapter.title)"></h4>
              <p class="font-body text-body text-on-surface-variant italic border-l-2 border-primary/40 pl-3" v-html="highlight(chapter.excerpt)"></p>
            </router-link>
          </div>
        </section>

        <!-- Words -->
        <section v-if="showSection('word') && filteredResults.words.length > 0" class="space-y-3">
          <h3 class="font-label text-label uppercase text-on-surface-variant px-2">单词</h3>
          <div class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] divide-y divide-outline-variant/20 overflow-hidden">
            <div
              v-for="word in filteredResults.words"
              :key="word.id"
              class="flex items-center justify-between p-5 hover:bg-surface-bright transition-colors"
            >
              <div class="flex-1 min-w-0">
                <div class="flex items-baseline gap-3 mb-1">
                  <span class="font-h3 text-h3 text-on-surface" v-html="highlight(word.word)"></span>
                  <span class="font-caption text-caption text-on-surface-variant font-mono">{{ word.ipa }}</span>
                </div>
                <p class="font-body text-body text-on-surface-variant" v-html="highlight(word.meaning)"></p>
              </div>
              <button
                @click.stop="addToNotebook(word)"
                class="ml-4 px-3 py-1.5 bg-primary/10 text-primary rounded-full font-label text-label hover:bg-primary/20 transition-colors flex items-center gap-1"
              >
                <span class="material-symbols-outlined text-[16px]">add</span>
                加入生词本
              </button>
            </div>
          </div>
        </section>

        <!-- Empty Results -->
        <div
          v-if="totalResults === 0 && !loading && !searchError"
          class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] py-16 px-8 flex flex-col items-center text-center"
        >
          <span class="material-symbols-outlined text-[64px] text-on-surface-variant mb-4">search_off</span>
          <h3 class="font-h3 text-h3 text-on-surface mb-2">未找到结果</h3>
          <p class="font-body text-body text-on-surface-variant max-w-sm">
            试试其他关键词，或浏览分类看看？
          </p>
        </div>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'
import { search, notebook } from '@/api'

const router = useRouter()
const searchInput = ref(null)
const searchQuery = ref('')
const activeResultTab = ref('all')
const loading = ref(false)
const searchError = ref('')
const serverResults = ref({ stories: [], chapters: [], words: [] })
let searchTimer
let requestSequence = 0

// Recent searches persisted in localStorage
const storageKey = () => {
  try {
    const id = JSON.parse(localStorage.getItem('lexical_user') || '{}').id
    return `lexical-recent-searches:${id || 'guest'}`
  } catch { return 'lexical-recent-searches:guest' }
}
const recentSearches = ref([])

const trendingSearches = ['商务', '旅行', '面试', 'conversation', 'opportunity']

const categories = [
  { name: '故事', count: '浏览全部', icon: 'auto_stories', bg: 'bg-primary-fixed', color: 'text-primary', to: '/library' },
  { name: '生词本', count: '查看已收藏', icon: 'menu_book', bg: 'bg-[#FEF3C7]', color: 'text-[#B45309]', to: '/notebook' },
  { name: '成就', count: '查看学习成果', icon: 'emoji_events', bg: 'bg-[#FCE7F3]', color: 'text-[#BE185D]', to: '/achievements' },
  { name: '学习档案', count: '查看真实进度', icon: 'leaderboard', bg: 'bg-[#EDE9FE]', color: 'text-secondary', to: '/profile' },
]

const allResults = computed(() => {
  return { ...serverResults.value, users: [] }
})

const filteredResults = computed(() => {
  if (activeResultTab.value === 'all') return allResults.value
  return {
    ...allResults.value,
    stories: activeResultTab.value === 'story' ? allResults.value.stories : [],
    chapters: activeResultTab.value === 'chapter' ? allResults.value.chapters : [],
    words: activeResultTab.value === 'word' ? allResults.value.words : [],
    users: activeResultTab.value === 'user' ? allResults.value.users : [],
  }
})

const resultTabs = computed(() => {
  const r = allResults.value
  return [
    { id: 'all', label: '全部', count: r.stories.length + r.chapters.length + r.words.length + r.users.length },
    { id: 'story', label: '故事', count: r.stories.length },
    { id: 'chapter', label: '章节', count: r.chapters.length },
    { id: 'word', label: '单词', count: r.words.length },
  ]
})

const totalResults = computed(() => {
  const r = filteredResults.value
  return r.stories.length + r.chapters.length + r.words.length + r.users.length
})

const hasQuery = computed(() => searchQuery.value.trim().length > 0)

function showSection(type) {
  return activeResultTab.value === 'all' || activeResultTab.value === type
}

function highlight(text) {
  const q = searchQuery.value.trim()
  if (!q || !text) return escapeHtml(text || '')
  const escaped = escapeHtml(text)
  const escapedQ = escapeHtml(q)
  const regex = new RegExp(`(${escapedQ.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')})`, 'gi')
  return escaped.replace(regex, '<mark class="bg-[#FEF3C7] text-on-surface px-0.5 rounded">$1</mark>')
}

function escapeHtml(text) {
  return String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
}

async function executeSearch() {
  const q = searchQuery.value.trim()
  if (!q) return
  const idx = recentSearches.value.indexOf(q)
  if (idx !== -1) recentSearches.value.splice(idx, 1)
  recentSearches.value.unshift(q)
  recentSearches.value = recentSearches.value.slice(0, 8)
  persistRecent()
  const sequence = ++requestSequence
  loading.value = true
  searchError.value = ''
  try {
    const result = await search.content(q)
    if (sequence === requestSequence) {
      serverResults.value = {
        stories: result?.stories || [],
        chapters: result?.chapters || [],
        words: result?.words || [],
      }
    }
  } catch (error) {
    if (sequence === requestSequence) {
      serverResults.value = { stories: [], chapters: [], words: [] }
      searchError.value = error.message || '搜索服务暂时不可用'
    }
  } finally {
    if (sequence === requestSequence) loading.value = false
  }
}

function onSearchInput() {
  clearTimeout(searchTimer)
  if (!searchQuery.value.trim()) {
    requestSequence += 1
    serverResults.value = { stories: [], chapters: [], words: [] }
    searchError.value = ''
    loading.value = false
    return
  }
  searchTimer = setTimeout(executeSearch, 300)
}

function clearSearch() {
  searchQuery.value = ''
  requestSequence += 1
  serverResults.value = { stories: [], chapters: [], words: [] }
  searchError.value = ''
  loading.value = false
  searchInput.value?.focus()
}

function applyRecent(term) {
  searchQuery.value = term
  executeSearch()
}

function removeRecent(idx) {
  recentSearches.value.splice(idx, 1)
  persistRecent()
}

function clearRecent() {
  recentSearches.value = []
  persistRecent()
}

function persistRecent() {
  try {
    localStorage.setItem(storageKey(), JSON.stringify(recentSearches.value))
  } catch (_) {
    // ignore quota errors
  }
}

function loadRecent() {
  try {
    const stored = localStorage.getItem(storageKey())
    if (stored) recentSearches.value = JSON.parse(stored)
    else recentSearches.value = []
  } catch (_) {
    recentSearches.value = []
  }
}

async function addToNotebook(word) {
  try {
    await notebook.add({ vocabularyId: word.id, word: word.word, phonetic: word.ipa, meaningCn: word.meaning })
  } catch (error) {
    searchError.value = error.message || '加入生词本失败'
  }
}

watch(searchQuery, () => {
  if (searchQuery.value.trim()) activeResultTab.value = 'all'
})

onMounted(() => {
  loadRecent()
  searchInput.value?.focus()
})

onBeforeUnmount(() => clearTimeout(searchTimer))
</script>
