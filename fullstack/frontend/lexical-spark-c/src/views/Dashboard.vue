<template>
  <AppLayout>
    <!-- Main Content -->
    <main
      class="dashboard-page flex-grow w-full px-margin_mobile md:px-margin_desktop max-w-content_max_width mx-auto py-6 flex flex-col gap-6"
    >
      <!-- Hero Section -->
      <section
        class="relative min-h-[208px] rounded-[22px] overflow-hidden bg-gradient-to-r from-[#F5F8FF] to-primary-fixed border border-[#ECECEC] flex items-center px-6 py-5 md:px-10 md:py-5 shadow-[0_8px_30px_rgba(0,0,0,0.06)]"
      >
        <div class="absolute inset-0 z-0">
          <div
            class="absolute -right-12 -top-24 w-80 h-80 rounded-full bg-primary/15 blur-2xl"
          ></div>
          <div class="absolute right-44 bottom-[-90px] w-56 h-56 rounded-full bg-secondary/15 blur-2xl"></div>
          <div
            class="absolute inset-0 bg-gradient-to-r from-surface/90 via-surface/70 to-transparent"
          ></div>
        </div>
        <div class="relative z-10 grid w-full grid-cols-1 items-center gap-5 lg:grid-cols-[minmax(0,0.82fr)_minmax(460px,1.18fr)]">
          <div class="flex flex-col gap-2.5 lg:pl-2">
            <div>
              <h1 class="font-h1 text-h1 text-on-surface">你好，{{ userName }}。</h1>
              <p class="font-body text-body text-on-surface-variant mt-1">
                {{ greeting }}
              </p>
            </div>
            <div class="flex flex-wrap gap-3 mt-0.5">
              <button
                @click="continueLearning"
                class="h-[44px] px-5 bg-primary text-on-primary rounded-[13px] font-label text-label hover:bg-primary-fixed-dim transition-colors shadow-sm flex items-center"
              >
                {{ mobilePrimaryAction.label }}
              </button>
              <router-link
                to="/story-center"
                class="hidden h-[44px] px-5 bg-surface text-primary border border-primary rounded-[13px] font-label text-label hover:bg-primary-fixed transition-colors shadow-sm md:flex items-center"
              >
                查看故事中心
              </router-link>
              <router-link
                to="/story-create"
                class="hidden h-[44px] px-4 bg-[#7664ca] text-white rounded-[13px] font-label text-label hover:bg-[#6653b7] transition-colors shadow-sm md:flex items-center gap-2"
              >
                <span class="material-symbols-outlined text-[18px]">auto_awesome</span>让小镜写故事
              </router-link>
            </div>
          </div>
          <aside class="relative overflow-hidden rounded-[18px] border border-primary/15 bg-surface/80 p-4 shadow-[0_10px_24px_rgba(38,80,207,0.09)] backdrop-blur-sm">
            <div class="flex flex-col gap-3 sm:flex-row sm:items-center">
              <div class="flex shrink-0 flex-col items-center text-center sm:w-[94px]">
                <XiaojingOrb :size="72" :state="storyProgress?.hasProgress ? 'happy' : 'curious'" />
                <p class="mt-0.5 text-xs font-semibold text-on-surface">小镜在这里</p>
                <p class="mt-0.5 text-[10px] leading-4 text-on-surface-variant">{{ storyProgress?.hasProgress ? '一起继续。' : '陪你开口。' }}</p>
              </div>
              <div class="min-w-0 flex-1">
                <div class="flex items-center justify-between gap-3 text-primary font-label text-label">
                  <span class="flex items-center gap-1.5"><span class="material-symbols-outlined text-[17px]">format_quote</span>每日一句</span>
                  <span class="shrink-0 text-on-surface-variant text-[11px]">{{ dailyQuote.source }}</span>
                </div>
                <p class="mt-1.5 font-serif text-[16px] leading-6 text-on-surface">{{ dailyQuote.en }}</p>
                <p class="mt-1 text-caption text-on-surface-variant">{{ dailyQuote.cn }}</p>
                <div class="mt-2 flex items-center gap-2 border-t border-outline-variant pt-2 text-caption text-on-surface-variant">
                  <span class="material-symbols-outlined text-[16px] text-primary">lightbulb</span>
                  今天试着朗读两遍，再用自己的话复述。
                </div>
              </div>
            </div>
          </aside>
        </div>
      </section>

      <!-- Bento Grid Layout -->
      <div class="grid grid-cols-1 md:grid-cols-12 gap-8">
        <!-- Left Column -->
        <div class="md:col-span-8 flex flex-col gap-8">
          <!-- Today's Chapter Card -->
          <div
            v-if="featuredStory"
            class="bg-surface-container-lowest rounded-[24px] p-5 md:p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] flex flex-col gap-5 md:gap-6"
          >
            <div class="flex justify-between items-start">
              <div class="flex flex-col gap-2">
                <div class="flex items-center gap-2">
                  <span class="bg-primary/10 text-primary px-3 py-1 rounded-full font-label text-label">
                    {{ featuredStory.cefrLevel }}
                  </span>
                  <span class="bg-surface-variant text-on-surface-variant px-3 py-1 rounded-full font-label text-label flex items-center gap-1">
                    <span class="material-symbols-outlined text-[14px]">schedule</span>
                    {{ featuredStory.estimatedMinutes }}分钟
                  </span>
                </div>
                <h2 class="font-h2 text-h2 text-on-surface mt-2">
                  {{ featuredStory.title }}
                </h2>
                <p class="font-body text-body text-on-surface-variant">
                  {{ featuredStory.titleCn }} · {{ featuredStory.description }}
                </p>
              </div>
              <div class="w-16 h-16 rounded-full p-1 flex items-center justify-center"
                :style="{ background: `conic-gradient(#5856d6 ${(storyProgress?.storyProgressPercentage || 0) * 3.6}deg, #e9e5f5 0deg)` }"
                aria-label="故事学习进度">
                <span class="w-full h-full rounded-full bg-surface-container-lowest flex items-center justify-center font-label font-bold">
                  {{ storyProgress ? `${storyProgress.storyProgressPercentage}%` : '—' }}
                </span>
              </div>
            </div>

            <!-- Learning Flow -->
            <div class="mt-4 pt-6 border-t border-outline-variant">
              <p class="font-label text-label text-on-surface-variant mb-4 uppercase tracking-wider">
                学习流程
              </p>
              <div class="flex items-center justify-between relative">
                <div class="absolute top-1/2 left-0 w-full h-[2px] bg-surface-variant -z-10 -translate-y-1/2"></div>
                <div
                  v-for="(step, i) in steps"
                  :key="i"
                  class="flex flex-col items-center gap-2 bg-surface-container-lowest px-2 cursor-pointer"
                  :class="{ 'opacity-50': !step.active && !step.done }"
                  @click="goToStep(step)"
                >
                  <div
                    class="w-8 h-8 rounded-full flex items-center justify-center"
                    :class="
                      step.done
                        ? 'bg-primary text-on-primary'
                        : step.active
                        ? 'border-2 border-primary bg-surface-container-lowest text-primary shadow-[0_0_10px_rgba(38,80,207,0.3)]'
                        : 'bg-surface-variant text-on-surface-variant'
                    "
                  >
                    <span v-if="step.done" class="material-symbols-outlined text-[16px]">check</span>
                    <div v-else-if="step.active" class="w-3 h-3 rounded-full bg-primary"></div>
                    <span v-else class="material-symbols-outlined text-[16px]">{{ step.icon }}</span>
                  </div>
                  <span
                    class="font-caption text-caption"
                    :class="step.active ? 'text-primary font-medium' : 'text-on-surface'"
                  >{{ step.label }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Story Library Grid -->
          <div class="flex flex-col gap-4">
            <div class="flex justify-between items-end">
              <h3 class="font-section-title text-section-title text-on-surface">故事库</h3>
              <router-link
                to="/story-center"
                class="font-caption text-caption text-primary hover:underline"
              >查看全部</router-link>
            </div>
            <div v-if="loading" class="text-center py-8 text-on-surface-variant">加载中...</div>
            <div v-else-if="storyList.length === 0" class="text-center py-8 text-on-surface-variant">
              暂无故事, 请稍后再试
            </div>
            <div v-else class="dashboard-story-grid grid grid-cols-2 md:grid-cols-3 gap-4">
              <div
                v-for="(story, index) in storyList.slice(0, 6)"
                :key="story.id"
                class="dashboard-story-card bg-surface-container-lowest rounded-[20px] p-3 md:p-4 border border-[#ECECEC] hover:shadow-[0_8px_30px_rgba(0,0,0,0.06)] transition-all cursor-pointer group"
                :class="index >= 3 ? 'hidden md:block' : ''"
                @click="goToStory(story)"
              >
                <div class="dashboard-story-cover aspect-[3/4] rounded-[12px] bg-surface-variant mb-3 overflow-hidden relative">
                  <img
                    class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                    :src="story.displayCover"
                    :alt="story.title"
                    v-img-error:story
                  />
                  <div v-if="storyProgressById[story.id]" class="absolute bottom-2 left-2 right-2 h-1 bg-surface/50 rounded-full overflow-hidden"
                    :aria-label="`故事学习进度 ${storyProgressById[story.id].storyProgressPercentage}%`">
                    <div class="h-full bg-primary" :style="{ width: `${storyProgressById[story.id].storyProgressPercentage}%` }"></div>
                  </div>
                </div>
                <h4 class="font-caption text-caption font-medium text-on-surface truncate">{{ story.title }}</h4>
                <p class="font-label text-label text-on-surface-variant">
                  {{ story.totalChapters }} 章节 · CEFR {{ story.cefrLevel }}
                </p>
              </div>
            </div>
          </div>
        </div>

        <!-- Right Column -->
        <div class="md:col-span-4 flex flex-col gap-6">
          <!-- CEFR Level + Diagnostic CTA -->
          <router-link
            to="/diagnostic"
            class="hidden bg-surface-container-lowest rounded-[20px] p-5 border border-[#ECECEC] hover:shadow-[0_8px_30px_rgba(0,0,0,0.06)] hover:border-primary/40 transition-all md:flex items-center gap-4 group"
          >
            <div
              class="w-14 h-14 rounded-2xl bg-gradient-to-br from-primary to-secondary flex flex-col items-center justify-center text-white shadow-[0_4px_12px_rgba(38,80,207,0.35)] flex-shrink-0"
            >
              <span class="font-h3 text-[18px] font-bold leading-none">{{ userLevel }}</span>
              <span class="font-label text-[8px] uppercase tracking-wider mt-0.5">CEFR</span>
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-1.5">
                <h3 class="font-h3 text-h3 text-on-surface">{{ diagnosticCompleted ? '我的故事起点' : '和小镜初次见面' }}</h3>
                <span class="font-caption text-caption font-medium" :class="diagnosticCompleted ? 'text-tertiary' : 'text-primary'">{{ diagnosticCompleted ? '已评估' : '建议完成' }}</span>
              </div>
              <p class="font-caption text-caption text-on-surface-variant mt-0.5">
                {{ diagnosticCompleted ? `${userLevel} 起步 · 小镜会持续调整` : '在微型情景里认识你的英语节奏' }}
              </p>
            </div>
            <span
              class="material-symbols-outlined text-on-surface-variant group-hover:text-primary group-hover:translate-x-1 transition-all"
            >arrow_forward</span>
          </router-link>

          <!-- Stats Cards -->
          <div class="hidden md:grid grid-cols-2 gap-3">
            <div
              v-for="stat in stats"
              :key="stat.label"
              class="bg-surface-container-lowest rounded-[20px] p-4 border border-[#ECECEC] flex flex-col gap-2"
            >
              <span class="material-symbols-outlined text-primary text-[24px]">{{ stat.icon }}</span>
              <span class="font-h2 text-h2 text-on-surface">{{ stat.value }}</span>
              <span class="font-caption text-caption text-on-surface-variant">{{ stat.label }}</span>
            </div>
          </div>

          <!-- Quick Skills -->
          <div class="hidden bg-surface-container-lowest rounded-[20px] p-5 border border-[#ECECEC] md:block">
            <h3 class="font-h3 text-h3 text-on-surface mb-3">快速训练</h3>
            <div class="dashboard-quick-skills grid grid-cols-2 gap-3">
              <button
                v-for="skill in quickSkills"
                :key="skill.label"
                @click="quickSkill(skill)"
                class="dashboard-quick-skill flex flex-col items-center justify-center gap-2 p-4 rounded-[16px] hover:bg-surface-container transition-colors group"
              >
                <span class="material-symbols-outlined text-primary text-[28px] group-hover:scale-110 transition-transform">{{ skill.icon }}</span>
                <span class="font-caption text-caption text-on-surface">{{ skill.label }}</span>
              </button>
            </div>
          </div>

          <!-- Today's practical plan: fills the long right column with useful next actions. -->
          <section class="bg-gradient-to-br from-primary-fixed/35 to-surface-container-lowest rounded-[20px] p-5 border border-primary/15 shadow-[0_8px_24px_rgba(38,80,207,0.06)]">
            <div class="flex items-start justify-between gap-3">
              <div>
                <p class="font-caption text-caption text-primary font-medium">TODAY'S PLAN</p>
                <h3 class="font-h3 text-h3 text-on-surface mt-1">今天学一点</h3>
              </div>
              <span class="rounded-full bg-surface/80 px-2.5 py-1 font-label text-label text-primary">{{ todayStudyMinutes }}/{{ dailyStudyGoal }} 分钟</span>
            </div>
            <div class="mt-4 h-2 overflow-hidden rounded-full bg-primary/10">
              <div class="h-full rounded-full bg-gradient-to-r from-primary to-secondary transition-all duration-500" :style="{ width: `${dailyProgress}%` }"></div>
            </div>
            <div class="mt-4 flex flex-col gap-2">
              <button
                v-for="item in todayPlan"
                :key="item.label"
                type="button"
                @click="runTodayPlan(item)"
                class="group flex w-full items-center gap-3 rounded-xl bg-surface/70 px-3 py-2.5 text-left transition-colors hover:bg-surface-container-lowest"
              >
                <span class="material-symbols-outlined text-[20px]" :class="item.done ? 'text-tertiary' : 'text-primary'">{{ item.done ? 'check_circle' : item.icon }}</span>
                <span class="min-w-0 flex-1 font-caption text-caption text-on-surface">{{ item.label }}</span>
                <span class="material-symbols-outlined text-[17px] text-on-surface-variant transition-transform group-hover:translate-x-0.5">arrow_forward</span>
              </button>
            </div>
          </section>
        </div>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { stories as storiesApi, notebook as notebookApi, user as userApi, learning as learningApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import XiaojingOrb from '@/components/xiaojing/XiaojingOrb.vue'
import { getMobilePrimaryAction } from '@/utils/dashboardMobile'

const router = useRouter()
const storyList = ref([])
const featuredStory = ref(null)
const storyProgress = ref(null)
const storyProgressById = ref({})
let progressRequest = 0
const loading = ref(false)
const mobilePrimaryAction = computed(() => getMobilePrimaryAction({
  story: featuredStory.value,
  hasProgress: Boolean(storyProgress.value?.hasProgress),
}))

// 用户统计数据
const userStats = ref({
  activeDays: 0,
  studyMinutes: 0,
  chaptersLearned: 0,
  vocabularyCount: 0,
})
const userOverview = ref(null)

const userName = computed(() => {
  if (userOverview.value?.profile?.displayName) return userOverview.value.profile.displayName
  if (userOverview.value?.username) return userOverview.value.username
  try {
    const user = JSON.parse(localStorage.getItem('lexical_user') || '{}')
    return user.username || user.displayName || '同学'
  } catch {
    return '同学'
  }
})

const userLevel = computed(() => {
  if (!diagnosticCompleted.value) return '未测'
  try {
    const user = JSON.parse(localStorage.getItem('lexical_user') || '{}')
    return userOverview.value?.cefrLevel || user.cefrLevel || '未定级'
  } catch {
    return '未定级'
  }
})

const diagnosticCompleted = computed(() => {
  if (typeof userOverview.value?.diagnosticCompleted === 'boolean') return userOverview.value.diagnosticCompleted
  try {
    return JSON.parse(localStorage.getItem('lexical_user') || '{}').diagnosticCompleted === true
  } catch {
    return false
  }
})

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜色安静，适合复习一句真正会用到的英语。'
  if (hour < 12) return '为今天留出一小段英语时间，让积累自然发生。'
  if (hour < 18) return '用一个故事换个语境，继续把英语用起来。'
  return '完成今天的一小步，也是在靠近更流畅的表达。'
})

const dailyQuotes = [
  { en: 'A journey of a thousand miles begins with a single step.', cn: '千里之行，始于足下。', source: '《道德经》· Laozi' },
  { en: 'The wise find joy in water; the benevolent find joy in mountains.', cn: '知者乐水，仁者乐山。', source: '《论语》· Confucius' },
  { en: 'Learning without thought is labor lost; thought without learning is perilous.', cn: '学而不思则罔，思而不学则殆。', source: '《论语》· Confucius' },
  { en: 'Great knowledge is broad and open; small knowledge is narrow and busy.', cn: '大知闲闲，小知间间。', source: '《庄子》· Zhuangzi' },
]

// 同一浏览会话里刷新页面时不重复上一句；后续接入内容库时保持这一交互规则即可。
const nextQuoteIndex = () => {
  try {
    const previous = Number(sessionStorage.getItem('lexical_last_quote_index'))
    const candidates = dailyQuotes.map((_, index) => index).filter(index => index !== previous)
    const next = candidates[Math.floor(Math.random() * candidates.length)] ?? 0
    sessionStorage.setItem('lexical_last_quote_index', String(next))
    return next
  } catch {
    return Math.floor(Math.random() * dailyQuotes.length)
  }
}
const dailyQuoteIndex = ref(nextQuoteIndex())
const dailyQuote = computed(() => dailyQuotes[dailyQuoteIndex.value])

const dailyStudyGoal = computed(() => Math.max(5, Number(userOverview.value?.profile?.dailyStudyGoalMinutes || 20)))
const todayStudyMinutes = computed(() => Math.max(0, Number(userOverview.value?.todayStudyMinutes || 0)))
const dailyProgress = computed(() => Math.min(100, Math.round((todayStudyMinutes.value / dailyStudyGoal.value) * 100)))
const todayPlan = computed(() => [
  {
    label: featuredStory.value ? `阅读《${featuredStory.value.title}》` : '从故事中心选择一篇故事',
    icon: 'auto_stories',
    done: Number(userOverview.value?.todayCompleted || 0) > 0,
    action: 'story',
  },
  { label: '复习今天需要记住的生词', icon: 'school', done: false, action: 'review' },
  diagnosticCompleted.value
    ? { label: '完成一次听力或跟读训练', icon: 'headphones', done: false, action: 'listening' }
    : { label: '和小镜完成一次初遇，找到故事起点', icon: 'auto_awesome', done: false, action: 'diagnostic' },
])

const steps = computed(() => {
  const data = storyProgress.value
  const definitions = [
    { label: '阅读', icon: 'auto_stories', key: 'readingCompleted' },
    { label: '听力', icon: 'headphones', key: 'listeningCompleted' },
    { label: '口语', icon: 'record_voice_over', key: 'speakingCompleted' },
    { label: '写作', icon: 'edit_note', key: 'writingCompleted' },
  ]
  const next = data ? definitions.findIndex(step => !data[step.key]) : -1
  return definitions.map((step, i) => ({ ...step, done: Boolean(data?.[step.key]), active: i === next }))
})

const stats = computed(() => [
  { icon: 'calendar_today', value: userStats.value.activeDays || 0, label: '连续天数' },
  { icon: 'timer', value: userStats.value.studyMinutes || 0, label: '学习时长' },
  { icon: 'menu_book', value: userStats.value.chaptersLearned || 0, label: '已学章节' },
  { icon: 'sort_by_alpha', value: userStats.value.vocabularyCount || 0, label: '掌握词汇' },
])

const quickSkills = [
  { label: '阅读', icon: 'auto_stories', type: 'reading' },
  { label: '听力', icon: 'headphones', type: 'listening' },
  { label: '口语', icon: 'record_voice_over', type: 'speaking' },
  { label: '写作', icon: 'edit_note', type: 'writing' },
]

const storyCoverPool = [
  'https://images.unsplash.com/photo-1686315179231-f63e5c8d6d06?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=1200&q=80',
]

const fallbackStoryCover = (story, index) => {
  const seed = Number(story?.id || index || 0) + index
  return storyCoverPool[seed % storyCoverPool.length]
}

const loadStories = async () => {
  const version = ++progressRequest
  if (storyList.value.length === 0) loading.value = true
  try {
    const data = await storiesApi.list({ pageSize: 12 })
    if (version !== progressRequest) return
    const rawStories = data?.list || []
    const coverFrequency = rawStories.reduce((counts, story) => {
      const cover = story.coverImageUrl?.trim()
      if (cover) counts[cover] = (counts[cover] || 0) + 1
      return counts
    }, {})
    storyList.value = rawStories.map((story, index) => ({
      ...story,
      // 首页需要快速区分内容；空封面或重复的占位封面改用稳定的书籍主题图。
      displayCover: story.coverImageUrl && coverFrequency[story.coverImageUrl] === 1
        ? story.coverImageUrl
        : fallbackStoryCover(story, index),
    }))
    featuredStory.value = storyList.value[0] || null
    storyProgress.value = null
    storyProgressById.value = {}
    const displayedStories = storyList.value.slice(0, 6)
    const results = await Promise.allSettled(displayedStories.map(story => learningApi.progress(story.id)))
    if (version !== progressRequest) return
    const byId = {}
    results.forEach((result, index) => {
      if (result.status === 'fulfilled') byId[displayedStories[index].id] = result.value
    })
    storyProgressById.value = byId
    storyProgress.value = featuredStory.value ? byId[featuredStory.value.id] || null : null
  } catch (e) {
    if (version === progressRequest) {
      storyList.value = []
      featuredStory.value = null
      storyProgress.value = null
      storyProgressById.value = {}
    }
  } finally {
    if (version === progressRequest) loading.value = false
  }
}

// 加载用户统计数据
const loadUserStats = async () => {
  try {
    const [profileData, notebookData] = await Promise.all([
      userApi.overview().catch(() => null),
      notebookApi.stats().catch(() => null),
    ])

    if (profileData) {
      userOverview.value = profileData
      userStats.value.studyMinutes = profileData.recordedStudyMinutes || 0
      userStats.value.chaptersLearned = profileData.completedChapters || 0
      userStats.value.activeDays = profileData.currentStreak || 0
    }

    if (notebookData) {
      userStats.value.vocabularyCount = notebookData.total || 0
    }
  } catch (e) {
    // 静默失败，使用已有多数据
  }
}

// 首页不再定时全量轮询：只在页面重新可见且数据超过 60 秒未更新时刷新，
// 避免每 30 秒打一次故事列表 + 统计接口。
let lastLoadedAt = 0
const refreshIfStale = () => {
  if (document.visibilityState !== 'visible') return
  if (Date.now() - lastLoadedAt < 60000) return
  lastLoadedAt = Date.now()
  loadStories()
  loadUserStats()
}

onMounted(() => {
  lastLoadedAt = Date.now()
  loadStories()
  loadUserStats()
  document.addEventListener('visibilitychange', refreshIfStale)
  window.addEventListener('focus', refreshIfStale)
})

onBeforeUnmount(() => {
  document.removeEventListener('visibilitychange', refreshIfStale)
  window.removeEventListener('focus', refreshIfStale)
})

const continueLearning = () => {
  if (featuredStory.value) {
    router.push(`/story/${featuredStory.value.id}`)
  } else {
    router.push('/story-center')
  }
}

const goToStory = (story) => {
  router.push(`/story/${story.id}`)
}

const goToStep = (step) => {
  if (!featuredStory.value) return
  const chapter = storyProgress.value?.chapterNumber
  if (!chapter) return router.push(`/story/${featuredStory.value.id}`)
  const routeMap = {
    '阅读': `/reading/${featuredStory.value.id}/${chapter}`,
    '听力': `/listening/${featuredStory.value.id}/${chapter}`,
    '口语': `/speaking/${featuredStory.value.id}/${chapter}`,
    '写作': `/writing/${featuredStory.value.id}/${chapter}`,
  }
  const target = routeMap[step.label]
  if (target) router.push(target)
}

const quickSkill = (skill) => {
  if (!featuredStory.value) {
    router.push('/story-center')
    return
  }
  router.push(`/story/${featuredStory.value.id}?intent=${encodeURIComponent(skill.label)}`)
}

const runTodayPlan = (item) => {
  if (item.action === 'story') return continueLearning()
  if (item.action === 'review') return router.push('/review')
  if (item.action === 'diagnostic') return router.push('/diagnostic')
  if (item.action === 'listening') {
    return featuredStory.value
      ? router.push(`/story/${featuredStory.value.id}?intent=${encodeURIComponent('听力')}`)
      : router.push('/story-center')
  }
}
</script>
