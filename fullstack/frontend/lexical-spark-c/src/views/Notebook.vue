<template>
  <AppLayout>
    <main
      class="notebook-desktop max-w-content_max_width mx-auto px-margin_desktop py-12 pt-6"
    >
      <!-- Header Section -->
      <header class="notebook-header mb-10">
        <div><p class="mb-2 text-[11px] font-bold uppercase tracking-[.16em] text-primary">Vocabulary workspace</p><h1 class="font-h1 text-h1 text-on-surface mb-2">生词本</h1><p class="font-body text-on-surface-variant">所有学习过程中收藏的单词都会保存在这里。</p></div>
        <div class="notebook-header-stat"><span class="material-symbols-outlined">auto_stories</span><span><strong>{{ stats.total.toLocaleString() }}</strong> 个已收藏单词</span></div>
      </header>

      <!-- Search and Filters -->
      <section class="notebook-toolbar mb-8 space-y-4">
        <div class="notebook-search relative w-full">
          <span
            class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline text-2xl"
            >search</span
          >
          <input
            v-model="searchQuery"
            class="w-full pl-12 pr-5 py-3.5 bg-surface-container-lowest border border-outline-variant rounded-2xl focus:ring-2 focus:ring-primary/20 focus:border-primary shadow-[0_8px_24px_rgba(39,31,83,0.05)] font-body text-body outline-none text-on-surface placeholder:text-outline transition-all"
            placeholder="搜索生词..."
            type="text"
            @input="onSearchInput"
          />
        </div>
        <div class="notebook-filters flex gap-2 overflow-x-auto pb-2 scrollbar-hide">
          <button
            v-for="filter in filters"
            :key="filter"
            class="px-6 py-2 rounded-full font-medium text-label whitespace-nowrap transition-colors"
            :class="
              activeFilter === filter
                ? 'bg-spark-blue text-on-primary border border-transparent'
                : 'bg-surface-container-lowest text-on-surface-variant border border-outline-variant hover:border-spark-blue'
            "
            @click="setFilter(filter)"
          >
            {{ filter }}
          </button>
        </div>
      </section>

      <!-- Loading State -->
      <div v-if="loading" class="flex items-center justify-center py-20">
        <div class="text-on-surface-variant">加载中...</div>
      </div>

      <p v-else-if="errorMessage && !words.length" role="alert" class="text-error mb-4">{{ errorMessage }}</p>

      <!-- Empty State -->
      <div v-else-if="words.length === 0" class="text-center py-20">
        <span class="material-symbols-outlined text-outline text-[64px]">menu_book</span>
        <h3 class="font-h3 text-h3 text-on-surface mt-4">生词本为空</h3>
        <p class="font-body text-on-surface-variant mt-2">在阅读时点击单词加入生词本</p>
        <button
          class="mt-6 h-11 px-6 bg-spark-blue text-white font-label text-label rounded-full hover:shadow-lg transition-all"
          @click="goToStoryCenter"
        >
          去故事中心
        </button>
      </div>

      <div v-else class="notebook-layout flex flex-col lg:flex-row gap-gutter">
        <!-- Left Column: Word Cards -->
        <div class="w-full lg:w-8/12 space-y-4">
          <p v-if="errorMessage" role="alert" class="text-error">{{ errorMessage }}</p>
          <article
            v-for="word in words"
            :key="word.id"
            class="notebook-word-row bg-surface-container-lowest rounded-2xl border border-outline-variant px-5 py-4 shadow-[0_8px_24px_rgba(39,31,83,0.045)] cursor-pointer transition-all overflow-hidden"
          >
            <div class="notebook-word-summary" @click="toggleWord(word.id)">
              <div class="flex items-center gap-3 min-w-0">
                  <h3 class="font-h3 text-h3 text-on-surface">
                    {{ word.name }}
                  </h3>
                  <span
                    class="px-2 py-0.5 rounded bg-surface-container text-outline text-[10px] font-bold uppercase"
                    >{{ word.level }}</span
                  >
              </div>
              <span class="notebook-ipa">{{ word.ipa || '—' }}</span>
              <span class="notebook-pos">{{ word.pos || '—' }}</span>
              <span class="notebook-meaning">{{ word.meaning || '释义补全中' }}</span>
              <span class="material-symbols-outlined notebook-chevron" :class="expandedWord === word.id ? 'rotate-180' : ''">keyboard_arrow_down</span>
            </div>

            <!-- Expandable Content -->
            <transition name="expand">
              <div v-show="expandedWord === word.id">
                <div class="notebook-details pt-5 mt-5 border-t border-outline-variant space-y-4">
                  <div>
                    <h4
                      class="text-label uppercase tracking-wider text-outline mb-2"
                    >
                      英文释义
                    </h4>
                    <p class="font-body text-on-surface">
                      {{ word.definition || '暂无' }}
                    </p>
                  </div>
                  <div>
                    <h4
                      class="text-label uppercase tracking-wider text-outline mb-2"
                    >
                      例句
                    </h4>
                    <p class="font-body text-on-surface italic">
                      "{{ word.example || '暂无' }}"
                    </p>
                  </div>
                  <div v-if="word.synonyms && word.synonyms.length > 0">
                    <h4
                      class="text-label uppercase tracking-wider text-outline mb-2"
                    >
                      同义词
                    </h4>
                    <div class="flex flex-wrap gap-2">
                      <span
                        v-for="syn in word.synonyms"
                        :key="syn"
                        class="px-3 py-1 bg-primary/10 text-primary rounded-full text-label font-medium"
                      >
                        {{ syn }}
                      </span>
                    </div>
                  </div>
                  <div v-if="word.collocations && word.collocations.length > 0">
                    <h4
                      class="text-label uppercase tracking-wider text-outline mb-2"
                    >
                      搭配词
                    </h4>
                    <div class="flex flex-wrap gap-2">
                      <span
                        v-for="col in word.collocations"
                        :key="col"
                        class="px-3 py-1 bg-tertiary/10 text-tertiary rounded-full text-label font-medium"
                      >
                        {{ col }}
                      </span>
                    </div>
                  </div>
                  <div
                    class="flex items-center gap-2 py-2 px-3 bg-surface-container-low rounded-xl w-fit"
                  >
                    <span class="material-symbols-outlined text-sm text-outline"
                      >menu_book</span
                    >
                    <span
                      class="text-label text-on-surface-variant font-medium"
                      >来源: {{ word.source || '手工录入' }}</span
                    >
                  </div>
                  <div class="flex items-center justify-between pt-4">
                    <div class="flex gap-3">
                      <button
                        class="flex items-center gap-2 px-4 py-2 bg-spark-blue/10 text-spark-blue rounded-xl font-medium text-label hover:bg-spark-blue/20 transition-colors"
                        @click.stop="playPronunciation(word.name)"
                      >
                        <span class="material-symbols-outlined text-lg">{{
                          playingWord === word.name ? 'pause' : 'volume_up'
                        }}</span>
                        播放
                      </button>
                      <button
                        class="flex items-center gap-2 px-4 py-2 bg-spark-blue text-white rounded-xl font-medium text-label hover:shadow-lg transition-all"
                        @click.stop="addToReview(word)"
                      >
                        <span class="material-symbols-outlined text-lg"
                          >add_task</span
                        >
                        加入复习
                      </button>
                    </div>
                    <button
                      class="p-2 text-error hover:bg-error-container/20 rounded-xl transition-colors"
                      :aria-label="`删除 ${word.name}`"
                      @click.stop="deleteWord(word)"
                    >
                      <span class="material-symbols-outlined">delete</span>
                    </button>
                  </div>
                </div>
              </div>
            </transition>
          </article>

          <!-- Load More -->
          <div v-if="hasMore" class="flex justify-center pt-4">
            <button
              class="h-12 px-8 bg-surface-container-lowest border border-outline-variant rounded-full font-label text-label text-on-surface hover:bg-surface-container transition-colors"
              @click="loadMore"
              :disabled="loadingMore"
            >
              {{ loadingMore ? '加载中...' : '加载更多' }}
            </button>
          </div>
        </div>

        <!-- Right Column: Sidebar Stats -->
        <aside class="w-full lg:w-4/12 space-y-6">
          <div
            class="bg-surface-container-lowest rounded-3xl border border-outline-variant p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] lg:sticky lg:top-[100px]"
          >
            <h2 class="font-h3 text-h3 text-on-surface mb-6">学习统计</h2>
            <div class="grid grid-cols-2 gap-y-8 gap-x-4 mb-10">
              <div>
                <span class="text-label text-outline block mb-1">单词总数</span>
                <span class="text-h2 font-bold text-on-surface">{{ stats.total.toLocaleString() }}</span>
              </div>
              <div>
                <span class="text-label text-outline block mb-1">今日新增</span>
                <span class="text-h2 font-bold text-spark-blue">+{{ stats.todayNew }}</span>
              </div>
              <div>
                <span class="text-label text-outline block mb-1">累计已复习</span>
                <span class="text-h2 font-bold text-on-surface">{{ stats.weekReviewed }}</span>
              </div>
              <div>
                <span class="text-label text-outline block mb-1">复习率</span>
                <span class="text-h2 font-bold text-tertiary">{{ stats.masteryRate }}%</span>
              </div>
            </div>

            <button
              class="w-full h-12 bg-spark-blue text-white rounded-full font-bold flex items-center justify-center gap-2 hover:opacity-90 active:scale-[0.98] transition-all shadow-lg shadow-spark-blue/20"
              @click="startReview"
            >
              开启今日复习
              <span class="material-symbols-outlined">arrow_forward</span>
            </button>

            <!-- AI Recommendation -->
            <div
              class="mt-8 p-4 bg-secondary-container/5 rounded-2xl border border-secondary-container/10 flex items-start gap-3"
            >
              <span
                class="material-symbols-outlined text-secondary"
                style="font-variation-settings: 'FILL' 1"
                >auto_awesome</span
              >
              <div>
                <p class="text-label font-bold text-secondary mb-1">
                  AI 学习建议
                </p>
                <p
                  class="text-[11px] leading-relaxed text-on-surface-variant"
                >
                  定期复习生词可以显著提升记忆效果。建议每天早晚各复习一次，每次10-15分钟。
                </p>
              </div>
            </div>
          </div>
        </aside>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { notebook } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import { publishAssistantContext } from '@/utils/assistantContext'

const router = useRouter()

const searchQuery = ref('')
const activeFilter = ref('全部')
const expandedWord = ref(null)
const playingWord = ref(null)
const errorMessage = ref('')
let requestVersion = 0
const loading = ref(false)
const loadingMore = ref(false)
let pollInterval = null

const filters = ['全部', '阅读', '听力', '口语', '写作']

const sourceMap = {
  '全部': 'all',
  '阅读': 'reading',
  '听力': 'listening',
  '口语': 'speaking',
  '写作': 'writing',
}

/**
 * 将后端返回的生词数据标准化为前端期望的字段格式
 * 后端: { id, vocabularyId, vocabulary: { id, word, phonetic, wordType, cefrLevel, meaningCn, meaningEn, exampleSentence }, ... }
 * 前端期望: { id, wordId, name(word), ipa(phonetic), pos(wordType), level(cefrLevel), meaning(meaningCn), definition(meaningEn), example(exampleSentence), ... }
 */
const normalizeBackendWord = (item) => {
  if (!item) return null
  const v = item.vocabulary || {}
  return {
    id: item.id || v.id || Date.now(),
    wordId: item.vocabularyId || v.id,
    name: v.word || '',
    word: v.word || '',
    ipa: v.phonetic || '',
    phonetic: v.phonetic || '',
    pos: v.wordType || '',
    wordType: v.wordType || '',
    level: v.cefrLevel || item.cefrLevel || '',
    cefrLevel: v.cefrLevel || item.cefrLevel || '',
    meaning: v.meaningCn || '',
    meaningCn: v.meaningCn || '',
    definition: v.meaningEn || '',
    meaningEn: v.meaningEn || '',
    example: v.exampleSentence || '',
    exampleSentence: v.exampleSentence || '',
    sourceType: item.sourceType || 'reading',
    isReviewed: item.isReviewed || 0,
    masteryLevel: item.masteryLevel || 0,
    collectedAt: item.collectedAt || new Date().toISOString(),
    addedAt: item.collectedAt || new Date().toISOString(),
  }
}

const words = ref([])
const stats = ref({
  total: 0,
  todayNew: 0,
  weekReviewed: 0,
  masteryRate: 0,
})
const currentPage = ref(1)
const pageSize = 20
const hasMore = ref(false)

let searchDebounce = null

const onSearchInput = () => {
  if (searchDebounce) clearTimeout(searchDebounce)
  searchDebounce = setTimeout(() => {
    currentPage.value = 1
    loadWords()
  }, 300)
}

const setFilter = (filter) => {
  activeFilter.value = filter
  currentPage.value = 1
  loadWords()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', year: 'numeric' })
}

const loadWords = async () => {
  const version = ++requestVersion
  const requestedPage = currentPage.value
  loading.value = true
  errorMessage.value = ''
  try {
    const source = sourceMap[activeFilter.value] || 'all'
    const data = await notebook.list({
      page: requestedPage, pageSize,
      source: source !== 'all' ? source : undefined,
      keyword: searchQuery.value || undefined,
    })
    if (version !== requestVersion) return
    const list = (data?.list || []).map(normalizeBackendWord).filter(Boolean)
    words.value = requestedPage === 1 ? list : [...words.value, ...list]
    hasMore.value = requestedPage < (data?.totalPages || 0)
  } catch (e) {
    if (version !== requestVersion) return
    errorMessage.value = e.message || '加载生词失败，请稍后重试'
    if (requestedPage === 1) words.value = []
  } finally {
    if (version === requestVersion) loading.value = false
  }
}

const loadStats = async () => {
  try {
    const data = await notebook.stats()
    const reviewed = data?.reviewed || 0
    const total = data?.total || 0
    stats.value = {
      total,
      // Server-side Asia/Shanghai collection date is authoritative. Never
      // approximate today's additions from total minus reviewed.
      todayNew: data?.todayAdded || 0,
      weekReviewed: reviewed,
      // 掌握率 = 已复习 / 总数
      masteryRate: total > 0 ? Math.round((reviewed / total) * 100) : 0,
    }
  } catch (e) {
    errorMessage.value = e.message || '加载统计失败，请稍后重试'
  }
}

const loadMore = async () => {
  if (loadingMore.value) return
  loadingMore.value = true
  currentPage.value++
  await loadWords()
  loadingMore.value = false
}

onMounted(() => {
  loadWords()
  loadStats()
  // 每 30 秒自动刷新生词本和统计
  pollInterval = setInterval(() => {
    if (currentPage.value === 1) loadWords()
    loadStats()
  }, 30000)
})
onBeforeUnmount(() => {
  if (pollInterval) clearInterval(pollInterval)
})

const toggleWord = (id) => {
  expandedWord.value = expandedWord.value === id ? null : id
  const word = words.value.find(item => item.id === id)
  if (word && expandedWord.value === id) publishAssistantContext({
    mode: 'notebook', selectedWord: word.name || word.word || '', wordMeaning: word.meaning || word.meaningCn || '',
    activityHint: '用户在生词本中展开了这个单词；可提供词义辨析、记忆法、搭配和例句学习建议。',
  })
}

const playPronunciation = (name) => {
  if (playingWord.value === name) {
    speechSynthesis.cancel()
    playingWord.value = null
    return
  }
  playingWord.value = name
  const utter = new SpeechSynthesisUtterance(name)
  utter.lang = 'en-US'
  utter.rate = 0.9
  utter.onend = () => {
    if (playingWord.value === name) playingWord.value = null
  }
  utter.onerror = () => {
    if (playingWord.value === name) playingWord.value = null
  }
  speechSynthesis.cancel()
  speechSynthesis.speak(utter)
}

const addToReview = async (word) => {
  try {
    const wordId = word.wordId || word.id
    if (!wordId) {
      console.warn('[Notebook] 单词缺少ID，无法加入复习')
      return
    }
    await notebook.addToReview(wordId)
  } catch (e) {
    errorMessage.value = e.message || '加入复习失败，请稍后重试'
  }
}

const deleteWord = async (word) => {
  if (!confirm(`确定要删除单词 "${word.word}" 吗？`)) return
  try {
    await notebook.remove(word.wordId)
    currentPage.value = 1
    await Promise.all([loadWords(), loadStats()])
  } catch (e) {
    errorMessage.value = e.message || '删除失败，请稍后重试'
  }
}

const startReview = () => {
  router.push('/review')
}

const goToStoryCenter = () => {
  router.push('/story-center')
}
</script>

<style scoped>
.notebook-desktop { max-width: 1440px; padding-inline: clamp(20px, 4vw, 56px); }
.notebook-header { display:flex; align-items:flex-end; justify-content:space-between; gap:28px; }
.notebook-header-stat { display:inline-flex; align-items:center; gap:9px; flex:none; padding:10px 14px; border:1px solid rgba(112,91,209,.16); border-radius:999px; color:#5d4bb7; background:rgba(246,243,255,.9); font-size:13px; }
.notebook-header-stat strong { color:#332574; font-size:15px; }
.notebook-toolbar { display:grid; grid-template-columns:minmax(280px,1fr) auto; align-items:center; gap:16px; padding:12px; border:1px solid rgba(41,31,92,.08); border-radius:20px; background:rgba(255,255,255,.64); box-shadow:0 10px 28px rgba(39,31,83,.035); }
.notebook-filters { padding-bottom:0; }
.notebook-filters button { padding:8px 14px; font-size:13px; }
.notebook-layout { align-items:flex-start; }
.notebook-word-row:hover { border-color:rgba(93,75,183,.32); box-shadow:0 14px 32px rgba(48,34,115,.09); transform:translateY(-2px); }
.notebook-word-summary { display:grid; grid-template-columns:minmax(175px,1.1fr) minmax(100px,.7fr) minmax(60px,.42fr) minmax(180px,1.5fr) 28px; align-items:center; gap:18px; min-height:44px; }
.notebook-word-summary h3 { overflow:hidden; text-overflow:ellipsis; white-space:nowrap; font-size:21px; letter-spacing:-.02em; }
.notebook-ipa,.notebook-pos { color:#77718d; font-size:13px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
.notebook-pos { font-style:italic; }
.notebook-meaning { color:#4d3eaf; font-size:14px; font-weight:600; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
.notebook-chevron { color:#8a849f; transition:transform .22s ease; }
.notebook-details { display:grid; grid-template-columns:1fr 1fr; column-gap:36px; }
.notebook-details > div:nth-child(n+3), .notebook-details > div:last-child { grid-column:1 / -1; }
.notebook-details > div:last-child { display:flex; }
@media (min-width: 1024px) {
  .notebook-layout > div:first-child { width:calc(100% - 360px); }
  .notebook-layout > aside { width:336px; }
}
@media (max-width: 640px) {
  .notebook-desktop { padding-inline:16px; padding-top:20px; }
  .notebook-word-row { padding:18px; }
  .notebook-header { align-items:flex-start; }
  .notebook-header-stat { display:none; }
  .notebook-toolbar { display:block; padding:0; border:0; background:transparent; box-shadow:none; }
  .notebook-filters { margin-top:12px; }
  .notebook-word-summary { grid-template-columns:minmax(0,1fr) 24px; gap:8px; }
  .notebook-ipa,.notebook-pos { display:none; }
  .notebook-meaning { grid-column:1; font-size:13px; }
  .notebook-chevron { grid-column:2; grid-row:1 / span 2; }
  .notebook-details { display:block; }
}
.scrollbar-hide::-webkit-scrollbar {
  display: none;
}
.scrollbar-hide {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.expand-enter-active,
.expand-leave-active {
  transition: opacity 0.25s ease, max-height 0.3s ease;
  overflow: hidden;
}
.expand-enter-from,
.expand-leave-to {
  opacity: 0;
  max-height: 0;
}
.expand-enter-to,
.expand-leave-from {
  opacity: 1;
  max-height: 800px;
}
</style>
