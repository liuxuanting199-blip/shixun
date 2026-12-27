<template>
  <AppLayout>
    <main class="flex-grow w-full px-margin_mobile md:px-margin_desktop py-gutter">
      <div class="max-w-[720px] mx-auto flex flex-col gap-8">
        <!-- Hero Celebration -->
        <section class="flex flex-col items-center text-center gap-4 py-8">
          <XiaojingOrb :size="112" state="cheer" />
          <h1 class="font-h1 text-h1 text-primary">小镜认识你一点点了</h1>

          <!-- CEFR Badge with SVG ring -->
          <div class="relative w-44 h-44 mt-4 flex items-center justify-center">
            <svg class="w-full h-full -rotate-90" viewBox="0 0 100 100">
              <circle
                cx="50"
                cy="50"
                r="44"
                fill="none"
                stroke="#dce1ff"
                stroke-width="6"
              ></circle>
              <circle
                cx="50"
                cy="50"
                r="44"
                fill="none"
                stroke="url(#cefr-grad)"
                stroke-width="6"
                stroke-linecap="round"
                stroke-dasharray="276"
                stroke-dashoffset="46"
              ></circle>
              <defs>
                <linearGradient id="cefr-grad" x1="0" x2="1" y1="0" y2="1">
                  <stop offset="0%" stop-color="#6859cd" />
                  <stop offset="100%" stop-color="#9688eb" />
                </linearGradient>
              </defs>
            </svg>
            <div
              class="absolute inset-3 rounded-[24px] bg-gradient-to-br from-primary to-secondary flex flex-col items-center justify-center text-on-primary shadow-ambient"
            >
              <span class="font-h1 text-h1 text-[80px] leading-none font-bold">
                {{ level }}
              </span>
              <span class="font-label text-label opacity-90 mt-1">
                CEFR
              </span>
            </div>
          </div>

          <p class="font-body text-body text-on-surface-variant mt-2 max-w-md">
            这次故事互动给出的起点是 {{ levelDescription }}。它只是推荐难度，小镜会继续根据你的表达调整。
          </p>
        </section>

        <!-- CEFR Description Card -->
        <article
          class="bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-8 flex flex-col gap-6"
        >
          <div>
            <h3 class="font-h3 text-h3 text-on-surface mb-2">你的英语水平</h3>
            <p class="font-body text-body text-on-surface-variant leading-relaxed">
              {{ levelFullDescription }}
            </p>
          </div>

          <!-- 6-level CEFR Scale Progress -->
          <div class="flex flex-col gap-3">
            <div class="flex justify-between items-center font-label text-label">
              <span class="text-on-surface-variant">CEFR 6级量表</span>
              <span class="text-primary">当前: {{ level }}</span>
            </div>
            <div class="relative h-3 rounded-full bg-surface-variant overflow-visible">
              <div
                class="absolute top-0 left-0 h-full rounded-full bg-gradient-to-r from-primary to-secondary transition-all duration-700"
                :style="{ width: scalePercent + '%' }"
              ></div>
              <div
                class="absolute top-1/2 -translate-y-1/2 w-5 h-5 rounded-full bg-surface-container-lowest border-[3px] border-primary shadow-md transition-all duration-700"
                :style="{ left: `calc(${scalePercent}% - 10px)` }"
              ></div>
            </div>
            <div class="flex justify-between font-label text-label text-on-surface-variant">
              <span v-for="lvl in cefrLevels" :key="lvl">{{ lvl }}</span>
            </div>
          </div>
        </article>

        <!-- 5-Dimension Radar -->
        <article
          class="bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-8 flex flex-col gap-6"
        >
          <h3 class="font-h3 text-h3 text-on-surface">五维能力雷达</h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-8 items-center">
            <!-- SVG Pentagon Radar -->
            <div class="relative aspect-square w-full max-w-[320px] mx-auto">
              <svg viewBox="-110 -110 220 220" class="w-full h-full overflow-visible">
                <!-- Concentric pentagons -->
                <polygon
                  v-for="r in [20, 40, 60, 80, 100]"
                  :key="r"
                  fill="none"
                  stroke="#c4c5d6"
                  stroke-width="0.5"
                  :points="pentagonPoints(r)"
                ></polygon>
                <!-- Spokes -->
                <line
                  v-for="(_, i) in 5"
                  :key="i"
                  stroke="#c4c5d6"
                  stroke-width="0.5"
                  x1="0"
                  :y1="0"
                  :x2="polarX(100, i)"
                  :y2="polarY(100, i)"
                ></line>
                <!-- Data polygon -->
                <polygon
                  fill="#6859cd"
                  fill-opacity="0.2"
                  stroke="#6859cd"
                  stroke-width="2"
                  :points="computedDataPoints"
                ></polygon>
                <!-- Data points -->
                <circle
                  v-for="(d, i) in dimensions"
                  :key="i"
                  fill="#6859cd"
                  :cx="polarX(d.score, i)"
                  :cy="polarY(d.score, i)"
                  r="4"
                ></circle>
                <!-- Labels -->
                <text
                  v-for="(d, i) in dimensions"
                  :key="'l'+i"
                  text-anchor="middle"
                  fill="#1b1b1d"
                  font-size="14"
                  font-weight="600"
                  :x="polarX(118, i)"
                  :y="polarY(118, i) + 4"
                >
                  {{ d.name }}
                </text>
              </svg>
            </div>

            <!-- Score breakdown -->
            <div class="flex flex-col gap-3">
              <div
                v-for="d in dimensions"
                :key="d.name"
                class="flex items-center justify-between p-3 rounded-[14px] bg-surface-container-low border border-outline-variant"
              >
                <div class="flex items-center gap-3">
                  <span
                    class="w-10 h-10 rounded-[12px] bg-primary-fixed text-primary flex items-center justify-center"
                  >
                    <span class="material-symbols-outlined">{{ d.icon }}</span>
                  </span>
                  <div>
                    <p class="font-label text-label text-on-surface">{{ d.name }}</p>
                    <p class="font-caption text-caption text-on-surface-variant">
                      {{ d.tag }}
                    </p>
                  </div>
                </div>
                <span class="font-h3 text-h3 text-primary">{{ d.score }}</span>
              </div>
            </div>
          </div>
        </article>

        <!-- Recommended Learning Path -->
        <article class="flex flex-col gap-4">
          <h3 class="font-h3 text-h3 text-on-surface">推荐学习路径</h3>
          <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
            <article
              v-for="story in recommendedStories"
              :key="story.id"
              class="bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] overflow-hidden flex flex-col hover:border-primary transition-colors group"
            >
              <div class="h-32 bg-surface-container overflow-hidden relative">
                <img
                  :src="story.cover"
                  :alt="story.title"
                  class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                  v-img-error:story
                />
                <span
                  class="absolute top-3 left-3 bg-surface-container-lowest/90 backdrop-blur-sm text-primary px-3 py-1 rounded-full font-label text-label"
                >
                  {{ story.match }}
                </span>
              </div>
              <div class="p-5 flex flex-col gap-3 flex-grow">
                <h4 class="font-h3 text-h3 text-on-surface">{{ story.title }}</h4>
                <p class="font-caption text-caption text-on-surface-variant">
                  {{ story.desc }}
                </p>
                <button
                  class="mt-auto h-10 bg-primary text-on-primary rounded-[12px] font-label text-label hover:bg-primary-fixed-dim transition-colors shadow-sm"
                  @click="router.push(`/story/${story.id}`)"
                >
                  开始学习
                </button>
              </div>
            </article>
          </div>
        </article>

        <!-- AI Learning Advice -->
        <article
          class="bg-gradient-to-br from-secondary-fixed/40 to-primary-fixed/30 rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-8 flex flex-col gap-4 relative overflow-hidden"
        >
          <div
            class="absolute -right-12 -top-12 w-40 h-40 bg-secondary/20 rounded-full blur-3xl pointer-events-none"
          ></div>
          <div class="flex items-center gap-2 relative z-10">
            <span class="material-symbols-outlined text-secondary">auto_awesome</span>
            <h3 class="font-h3 text-h3 text-on-surface">AI 学习建议</h3>
          </div>
          <p class="font-body text-body text-on-surface leading-relaxed relative z-10">
            {{ learningAdvice }}
          </p>
          <div class="flex flex-wrap gap-2 relative z-10">
            <span
              v-for="tag in recommendedTags"
              :key="tag"
              class="rounded-full bg-surface-container-lowest border border-outline-variant text-on-surface px-4 py-1.5 font-label text-label hover:border-primary hover:text-primary cursor-pointer transition-colors"
            >
              {{ tag }}
            </span>
          </div>
        </article>

        <!-- Stats Panel -->
        <section
          class="grid grid-cols-3 gap-3 bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-6"
        >
          <div class="flex flex-col items-center text-center gap-1">
            <span class="material-symbols-outlined text-primary">schedule</span>
            <span class="font-h3 text-h3 text-on-surface">{{ testStats.time }}</span>
            <span class="font-caption text-caption text-on-surface-variant"
              >测试用时</span
            >
          </div>
          <div
            class="flex flex-col items-center text-center gap-1 border-x border-outline-variant"
          >
            <span class="material-symbols-outlined text-tertiary">check_circle</span>
            <span class="font-h3 text-h3 text-on-surface">
              {{ testStats.correct }}/{{ testStats.total }}
            </span>
            <span class="font-caption text-caption text-on-surface-variant"
              >答对题数</span
            >
          </div>
          <div class="flex flex-col items-center text-center gap-1">
            <span class="material-symbols-outlined text-secondary">percent</span>
            <span class="font-h3 text-h3 text-on-surface">
              {{ testStats.accuracy }}%
            </span>
            <span class="font-caption text-caption text-on-surface-variant"
              >准确率</span
            >
          </div>
        </section>

        <!-- Action Buttons -->
        <div class="flex flex-col sm:flex-row gap-3 sticky bottom-4 z-10">
          <router-link
            to="/story-center"
            class="flex-1 h-12 bg-primary text-on-primary rounded-[14px] font-label text-label hover:bg-primary-fixed-dim transition-colors shadow-ambient flex items-center justify-center"
          >
            查看推荐学习路径
            <span class="material-symbols-outlined text-[18px] ml-1"
              >arrow_forward</span
            >
          </router-link>
          <button
            class="h-12 px-6 bg-surface-container-lowest text-on-surface border border-outline-variant rounded-[14px] font-label text-label hover:bg-surface-container transition-colors"
            @click="$router.push('/diagnostic')"
          >
            再次测试
          </button>
          <router-link
            to="/dashboard"
            class="h-12 px-6 bg-transparent text-on-surface-variant rounded-[14px] font-label text-label hover:text-primary transition-colors flex items-center justify-center"
          >
            跳到首页
          </router-link>
        </div>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'
import XiaojingOrb from '@/components/xiaojing/XiaojingOrb.vue'
import { stories as storiesApi, diagnostic as diagnosticApi } from '@/api'

const route = useRoute()
const router = useRouter()

// CEFR level from Diagnostic query param (default B1)
const level = ref(route.query.level || 'B1')
const sessionResult = ref(null)

const levelInfo = {
  A1: { desc: '入门', full: '入门 (A1) - 能用基本短语表达需求,在缓慢清晰的语速下能理解简单信息。' },
  A2: { desc: '初级', full: '初级 (A2) - 能理解日常场景中的高频表达,能就熟悉话题进行简单交流。' },
  B1: { desc: '中级', full: '中级 (B1) - 能理解日常场景中的英语,可独立应对旅行、学习等场景;能就熟悉话题发表观点。' },
  B2: { desc: '中高级', full: '中高级 (B2) - 能理解复杂文章主旨,能就广泛话题进行流利自然的互动。' },
  C1: { desc: '高级', full: '高级 (C1) - 能理解长篇复杂文本,能灵活表达,适合职场与学术场景。' },
  C2: { desc: '精通', full: '精通 (C2) - 接近母语者水平,能处理极复杂文本与微妙表达。' },
}

const cefrLevels = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2']
const scalePercent = computed(() => {
  const idx = cefrLevels.indexOf(level.value)
  return ((idx + 0.5) / cefrLevels.length) * 100
})
const levelDescription = computed(() => levelInfo[level.value]?.desc || '中级')
const levelFullDescription = computed(
  () =>
    levelInfo[level.value]?.full ||
    '中级 (B1) - 能理解日常场景中的英语,可独立应对旅行、学习等场景。'
)

const accuracy = computed(() => Math.max(0, Math.min(100, Number((sessionResult.value?.accuracy ?? route.query.accuracy) || 0))))
// 当前诊断题只测文本理解；未覆盖的能力明确显示为 0，避免伪造五维评分。
const dimensions = computed(() => [
  { name: '词汇', icon: 'sort_by_alpha', score: accuracy.value, tag: '文本题综合' },
  { name: '语法', icon: 'spellcheck', score: accuracy.value, tag: '文本题综合' },
  { name: '阅读', icon: 'menu_book', score: accuracy.value, tag: '文本题综合' },
  { name: '听力', icon: 'headphones', score: 0, tag: '本次未测' },
  { name: '写作', icon: 'edit_note', score: 0, tag: '本次未测' },
])

// Pentagon math helpers (top vertex at -90deg)
const polarX = (r, i) => r * Math.cos((-Math.PI / 2) + (i * 2 * Math.PI) / 5)
const polarY = (r, i) => r * Math.sin((-Math.PI / 2) + (i * 2 * Math.PI) / 5)
const pentagonPoints = (r) =>
  Array.from({ length: 5 }, (_, i) => `${polarX(r, i)},${polarY(r, i)}`).join(' ')
const computedDataPoints = computed(() =>
  Array.from({ length: 5 }, (_, i) => {
    const d = dimensions.value[i]
    return `${polarX(d.score, i)},${polarY(d.score, i)}`
  }).join(' ')
)

const recommendedStories = ref([])
const recommendedTags = computed(() => [...new Set(recommendedStories.value.map(story => story.category).filter(Boolean))])
const learningAdvice = computed(() => accuracy.value >= 75
  ? `本次文本理解正确率为 ${accuracy.value}%，可选择 ${level.value} 或更高一级内容继续巩固；听说写能力需通过相应练习单独评估。`
  : `本次文本理解正确率为 ${accuracy.value}%，建议先学习 ${level.value} 难度的短篇并复习生词；听说写能力需通过相应练习单独评估。`)
const testStats = computed(() => {
  const seconds = Number(route.query.seconds || 0)
  const minutes = Math.floor(seconds / 60)
  const remainder = String(seconds % 60).padStart(2, '0')
  return {
    time: seconds ? `${minutes}:${remainder}` : '未记录',
    correct: Number((sessionResult.value?.correctCount ?? route.query.correct) || 0),
    total: Number((sessionResult.value?.totalCount ?? route.query.total) || 0),
    accuracy: accuracy.value,
  }
})

const loadRecommendations = async () => {
  const data = await storiesApi.list({ cefrLevel: level.value, pageSize: 3 })
  recommendedStories.value = (data?.list || []).map(story => ({
    id: story.id,
    title: story.titleCn || story.title,
    cover: story.coverImageUrl || '/story-placeholder.svg',
    match: `${story.cefrLevel || level.value} · ${story.category || '综合'}`,
    desc: story.description || story.subtitle || '查看故事详情和学习章节',
    category: story.category,
  }))
}

onMounted(async () => {
  const sessionId = route.query.sessionId
  if (sessionId && localStorage.getItem('lexical_token')) {
    try {
      sessionResult.value = await diagnosticApi.result(sessionId)
      level.value = sessionResult.value?.cefrLevel || level.value
    } catch (error) {
      console.warn('[DiagnosticResult] persisted result unavailable', error)
    }
  }
  loadRecommendations().catch(error => {
    console.warn('[DiagnosticResult] recommendations failed', error)
    recommendedStories.value = []
  })
})
</script>
