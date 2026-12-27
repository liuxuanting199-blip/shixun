<template>
  <AppLayout>
    <main
      class="review-page flex-grow w-full max-w-[1280px] mx-auto px-margin_mobile md:px-margin_desktop py-8 md:py-12"
    >
      <p v-if="reviewError" role="alert" class="text-error text-center py-4">{{ reviewError }}</p>
      <transition name="fade" mode="out-in">
        <!-- Loading state -->
        <section
          v-if="loading"
          key="loading"
          class="flex items-center justify-center py-20"
        >
          <div class="text-center">
            <span class="material-symbols-outlined text-primary text-5xl animate-spin">progress_activity</span>
            <p class="text-on-surface-variant mt-4">加载中...</p>
          </div>
        </section>

        <!-- Welcome state -->
        <section
          v-else-if="stage === 'welcome'"
          key="welcome"
          class="max-w-3xl mx-auto space-y-5 md:space-y-8"
        >
          <header class="text-center space-y-2">
            <span class="font-label text-label text-primary uppercase tracking-wider"
              >每日复习</span
            >
            <h1 class="font-h1-mobile md:font-h1 text-h1-mobile md:text-h1 text-on-surface">
              今日复习
            </h1>
            <p class="font-body text-body text-on-surface-variant">
              间隔重复算法帮你精准锁定最需要巩固的生词
            </p>
          </header>

          <!-- Empty state -->
          <div v-if="cards.length === 0" class="text-center py-12">
            <span class="material-symbols-outlined text-outline text-[64px]">menu_book</span>
            <h3 class="font-h3 text-h3 text-on-surface mt-4">暂无需要复习的单词</h3>
            <p class="font-body text-on-surface-variant mt-2">去故事中心学习并添加生词吧</p>
            <router-link
              to="/story-center"
              class="mt-6 h-11 px-6 bg-spark-blue text-white font-label text-label rounded-full hover:shadow-lg transition-all inline-flex items-center gap-2"
            >
              去故事中心
              <span class="material-symbols-outlined">arrow_forward</span>
            </router-link>
          </div>

          <div v-else
            class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-5 md:p-8 grid grid-cols-2 gap-4 md:gap-6"
          >
            <div class="flex flex-col items-start gap-2">
              <div
                class="w-12 h-12 rounded-full bg-primary/10 flex items-center justify-center text-primary"
              >
                <span class="material-symbols-outlined">style</span>
              </div>
              <span class="font-caption text-caption text-on-surface-variant"
                >今日待复习</span
              >
              <span class="font-h1 text-h1 text-on-surface">{{ stats.total }} 词</span>
            </div>
            <div class="flex flex-col items-start gap-2">
              <div
                class="w-12 h-12 rounded-full bg-tertiary/10 flex items-center justify-center text-tertiary"
              >
                <span
                  class="material-symbols-outlined"
                  style="font-variation-settings: 'FILL' 1;"
                  >emoji_events</span
                >
              </div>
              <span class="font-caption text-caption text-on-surface-variant"
                >整体掌握率</span
              >
              <span class="font-h1 text-h1 text-on-surface"
                >{{ stats.mastery }}%</span
              >
            </div>
          </div>

          <div
            class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-5 md:p-8 space-y-4 md:space-y-6"
          >
            <h3 class="font-h3 text-h3 text-on-surface">选择复习模式</h3>
            <div class="space-y-3">
              <label
                v-for="mode in modes"
                :key="mode.value"
                class="flex items-start gap-3 md:gap-4 p-3 md:p-4 rounded-2xl border-2 cursor-pointer transition-colors"
                :class="
                  reviewMode === mode.value
                    ? 'border-primary bg-primary/5'
                    : 'border-outline-variant hover:bg-surface-container-low'
                "
              >
                <input
                  v-model="reviewMode"
                  :value="mode.value"
                  class="mt-1 w-5 h-5 accent-primary"
                  type="radio"
                />
                <div class="flex-grow">
                  <div class="flex items-center gap-2">
                    <span
                      class="material-symbols-outlined text-primary"
                      >{{ mode.icon }}</span
                    >
                    <span class="font-section-title text-section-title text-on-surface"
                      >{{ mode.label }}</span
                    >
                  </div>
                  <p
                    class="font-caption text-caption text-on-surface-variant mt-1"
                  >
                    {{ mode.description }}
                  </p>
                </div>
                <span
                  class="font-label text-label text-primary font-bold whitespace-nowrap"
                  >{{ mode.count }} 词</span
                >
              </label>
            </div>
          </div>

          <div class="flex flex-col md:flex-row gap-3 justify-center">
            <button
              class="h-14 px-10 bg-primary text-on-primary font-label text-label rounded-full hover:bg-primary-fixed-dim transition-colors shadow-sm disabled:cursor-not-allowed disabled:opacity-45 flex items-center justify-center gap-2"
              :disabled="cards.length === 0 || startingReview"
              @click="startReview"
            >
              {{ reviewPrimaryAction.label }}
              <span class="material-symbols-outlined">arrow_forward</span>
            </button>
            <router-link
              to="/notebook"
              class="h-14 px-8 bg-surface border border-outline-variant text-on-surface font-label text-label rounded-full hover:bg-surface-container transition-colors flex items-center justify-center gap-2"
            >
              <span class="material-symbols-outlined">arrow_back</span>
              返回生词本
            </router-link>
          </div>
        </section>

        <!-- Reviewing state -->
        <section
          v-else-if="stage === 'reviewing'"
          key="reviewing"
          class="flex flex-col lg:flex-row gap-8"
        >
          <!-- Left: Flashcard area -->
          <div class="flex-grow flex flex-col items-center">
            <!-- Top bar -->
            <div
              class="w-full max-w-[640px] flex items-center justify-between mb-6 flex-wrap gap-3"
            >
              <button
                class="flex items-center gap-2 font-label text-label text-on-surface-variant hover:text-on-surface transition-colors"
                @click="pauseSession"
              >
                <span class="material-symbols-outlined">pause</span>
                暂停
              </button>

              <div class="flex items-center gap-2">
                <span class="font-caption text-caption text-on-surface-variant">
                  {{ currentIndex + 1 }} / {{ cards.length }}
                </span>
              </div>

              <div
                class="flex items-center gap-2 bg-tertiary/10 px-3 py-1.5 rounded-full"
              >
                <span
                  class="material-symbols-outlined text-tertiary text-[20px]"
                  style="font-variation-settings: 'FILL' 1;"
                  >local_fire_department</span
                >
                <span
                  class="font-label text-label text-tertiary font-bold"
                  >{{ streak }} 连胜</span
                >
              </div>
            </div>

            <!-- Progress Bar -->
            <div
              class="w-full max-w-[640px] h-1.5 bg-surface-container rounded-full overflow-hidden mb-8"
            >
              <div
                class="h-full bg-primary rounded-full transition-all duration-500"
                :style="{ width: progressPercent + '%' }"
              ></div>
            </div>

            <!-- Flashcard -->
            <div class="w-full max-w-[480px]" style="perspective: 1200px">
              <div
                class="relative w-full cursor-pointer"
                style="min-height: 360px; transform-style: preserve-3d; transition: transform 0.6s"
                :style="{ transform: flipped ? 'rotateY(180deg)' : 'rotateY(0deg)' }"
                @click="flipCard"
              >
                <!-- Front -->
                <div
                  class="absolute inset-0 bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-8 flex flex-col items-center justify-center text-center gap-6"
                  style="backface-visibility: hidden"
                >
                  <div
                    class="absolute top-4 left-4 flex items-center gap-2 px-3 py-1 rounded-full bg-surface-container text-on-surface-variant font-label text-label"
                  >
                    <span
                      class="material-symbols-outlined text-[14px]"
                      style="font-variation-settings: 'FILL' 1;"
                      >bookmark</span
                    >
                    {{ currentCard.sourceLabel || '学习素材' }}
                  </div>
                  <div
                    class="absolute top-4 right-4 flex items-center gap-2 px-3 py-1 rounded-full font-label text-label text-on-primary"
                    :style="{ backgroundColor: levelColor(currentCard.level) }"
                  >
                    {{ currentCard.level }}
                  </div>

                  <h2
                    class="font-h1 text-h1-mobile md:text-h1 text-on-surface mt-6"
                  >
                    {{ currentCard.word }}
                  </h2>

                  <div
                    class="flex items-center gap-3 text-on-surface-variant font-body text-body"
                  >
                    <span class="italic">{{ currentCard.ipa }}</span>
                    <span class="opacity-60">{{ currentCard.pos }}</span>
                  </div>

                  <div class="flex items-center gap-3">
                    <button
                      class="w-12 h-12 rounded-full bg-primary/10 text-primary flex items-center justify-center hover:bg-primary/20 transition-colors"
                      :aria-label="`播放 ${currentCard.word}`"
                      @click.stop="playWord"
                    >
                      <span
                        class="material-symbols-outlined"
                        style="font-variation-settings: 'FILL' 1;"
                        >volume_up</span
                      >
                    </button>
                  </div>

                  <p
                    class="font-caption text-caption text-outline flex items-center gap-2 mt-auto"
                  >
                    <span class="material-symbols-outlined text-[16px]"
                      >touch_app</span
                    >
                    点击翻转
                  </p>
                </div>

                <!-- Back -->
                <div
                  class="absolute inset-0 bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-8 flex flex-col gap-4"
                  style="backface-visibility: hidden; transform: rotateY(180deg)"
                >
                  <div
                    class="flex items-center justify-between border-b border-outline-variant pb-4"
                  >
                    <h3
                      class="font-h2 text-h2 text-primary"
                    >
                      {{ currentCard.word }}
                    </h3>
                    <button
                      class="w-10 h-10 rounded-full bg-primary/10 text-primary flex items-center justify-center hover:bg-primary/20 transition-colors"
                      :aria-label="`播放 ${currentCard.word}`"
                      @click.stop="playWord"
                    >
                      <span
                        class="material-symbols-outlined text-[20px]"
                        style="font-variation-settings: 'FILL' 1;"
                        >volume_up</span
                      >
                    </button>
                  </div>

                  <div>
                    <span class="font-label text-label uppercase tracking-wider text-outline"
                      >释义</span
                    >
                    <p
                      class="font-body text-body text-on-surface mt-1 leading-relaxed"
                    >
                      {{ currentCard.definition }}
                    </p>
                  </div>

                  <div
                    v-if="currentCard.example"
                    class="bg-primary/5 border border-primary/20 rounded-2xl p-4 space-y-2"
                  >
                    <span
                      class="font-label text-label uppercase tracking-wider text-primary"
                      >{{ currentCard.example ? '故事语境例句' : '例句' }}</span
                    >
                    <p class="font-body text-body text-on-surface italic">
                      "{{ currentCard.example }}"
                    </p>
                    <p
                      class="font-caption text-caption text-on-surface-variant"
                    >
                      {{ currentCard.translation }}
                    </p>
                  </div>

                  <!-- 同义词 -->
                  <div v-if="currentCard.synonyms && currentCard.synonyms.length > 0">
                    <span class="font-label text-label uppercase tracking-wider text-outline">同义词</span>
                    <div class="flex flex-wrap gap-2 mt-2">
                      <span
                        v-for="syn in currentCard.synonyms"
                        :key="syn"
                        class="px-3 py-1 bg-primary/10 text-primary rounded-full text-label font-medium"
                      >
                        {{ syn }}
                      </span>
                    </div>
                  </div>

                  <!-- 搭配词 -->
                  <div v-if="currentCard.collocations && currentCard.collocations.length > 0">
                    <span class="font-label text-label uppercase tracking-wider text-outline">搭配词</span>
                    <div class="flex flex-wrap gap-2 mt-2">
                      <span
                        v-for="col in currentCard.collocations"
                        :key="col"
                        class="px-3 py-1 bg-tertiary/10 text-tertiary rounded-full text-label font-medium"
                      >
                        {{ col }}
                      </span>
                    </div>
                  </div>

                </div>
              </div>
            </div>

            <!-- Self-assessment buttons -->
            <div class="w-full max-w-[640px] mt-8 grid grid-cols-2 md:grid-cols-4 gap-3">
              <button
                class="flex flex-col items-center gap-2 p-4 rounded-2xl bg-error/5 border-2 border-error/30 hover:bg-error/10 transition-colors"
                :disabled="ratingSubmitting"
                @click="rateCard('again')"
              >
                <span
                  class="material-symbols-outlined text-error text-[24px]"
                  >close</span
                >
                <span class="font-label text-label text-error font-bold"
                  >不认识</span
                >
                <span
                  class="font-caption text-[10px] text-on-surface-variant hidden md:block"
                  >< 1 分钟后再复习</span
                >
              </button>
              <button
                class="flex flex-col items-center gap-2 p-4 rounded-2xl bg-warning/5 border-2 border-warning/30 hover:bg-warning/10 transition-colors"
                :disabled="ratingSubmitting"
                @click="rateCard('hard')"
              >
                <span
                  class="material-symbols-outlined text-warning text-[24px]"
                  >help</span
                >
                <span
                  class="font-label text-label text-[#B45309] font-bold"
                  >模糊</span
                >
                <span
                  class="font-caption text-[10px] text-on-surface-variant hidden md:block"
                  >今天稍后复习</span
                >
              </button>
              <button
                class="flex flex-col items-center gap-2 p-4 rounded-2xl bg-primary/5 border-2 border-primary/40 hover:bg-primary/10 transition-colors"
                :disabled="ratingSubmitting"
                @click="rateCard('good')"
              >
                <span
                  class="material-symbols-outlined text-primary text-[24px]"
                  style="font-variation-settings: 'FILL' 1;"
                  >check</span
                >
                <span class="font-label text-label text-primary font-bold"
                  >认识</span
                >
                <span
                  class="font-caption text-[10px] text-on-surface-variant hidden md:block"
                  >2 天后再复习</span
                >
              </button>
              <button
                class="flex flex-col items-center gap-2 p-4 rounded-2xl bg-tertiary/5 border-2 border-tertiary/30 hover:bg-tertiary/10 transition-colors"
                :disabled="ratingSubmitting"
                @click="rateCard('easy')"
              >
                <span
                  class="material-symbols-outlined text-tertiary text-[24px]"
                  style="font-variation-settings: 'FILL' 1;"
                  >bolt</span
                >
                <span class="font-label text-label text-tertiary font-bold"
                  >太简单</span
                >
                <span
                  class="font-caption text-[10px] text-on-surface-variant hidden md:block"
                  >7 天后再复习</span
                >
              </button>
            </div>

            <!-- Skip -->
            <button
              class="mt-6 font-label text-label text-on-surface-variant hover:text-primary transition-colors disabled:cursor-not-allowed disabled:opacity-45 flex items-center gap-1"
              :disabled="ratingSubmitting"
              @click="skipCard"
            >
              <span class="material-symbols-outlined text-[18px]">skip_next</span>
              跳过这张
            </button>
          </div>

          <!-- Right: Session Stats -->
          <aside class="w-full lg:w-80 flex-shrink-0">
            <div
              class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-6 space-y-5 lg:sticky lg:top-[100px]"
            >
              <h3 class="font-h3 text-h3 text-on-surface flex items-center gap-2">
                <span
                  class="material-symbols-outlined text-primary"
                  style="font-variation-settings: 'FILL' 1;"
                  >analytics</span
                >
                会话统计
              </h3>

              <div class="grid grid-cols-2 gap-4">
                <div
                  v-for="stat in sessionStats"
                  :key="stat.label"
                  class="bg-surface-container-low rounded-2xl p-4"
                >
                  <span class="font-caption text-caption text-on-surface-variant"
                    >{{ stat.label }}</span
                  >
                  <p
                    class="font-h3 text-h3 mt-1"
                    :class="stat.color || 'text-on-surface'"
                  >
                    {{ stat.value }}
                  </p>
                </div>
              </div>

              <div class="space-y-2">
                <div class="flex justify-between items-center">
                  <span class="font-label text-label text-on-surface-variant"
                    >掌握进度</span
                  >
                  <span class="font-label text-label text-primary font-bold"
                    >{{ progressPercent }}%</span
                  >
                </div>
                <div
                  class="h-2 w-full bg-surface-container rounded-full overflow-hidden"
                >
                  <div
                    class="h-full bg-primary rounded-full transition-all duration-500"
                    :style="{ width: progressPercent + '%' }"
                  ></div>
                </div>
              </div>

              <div
                class="bg-secondary-container/10 rounded-2xl p-4 flex items-start gap-3 border border-secondary-container/20"
              >
                <span
                  class="material-symbols-outlined text-secondary"
                  style="font-variation-settings: 'FILL' 1;"
                  >auto_awesome</span
                >
                <p class="font-caption text-caption text-on-surface">
                  根据你的反馈，AI 将动态调整下次复习时间。坚持每日复习，记忆更牢固！
                </p>
              </div>
            </div>
          </aside>
        </section>

        <!-- Finished state -->
        <section
          v-else
          key="finished"
          class="max-w-2xl mx-auto text-center space-y-8 py-8"
        >
          <div class="text-7xl md:text-8xl">🎉</div>

          <header class="space-y-2">
            <h1 class="font-h1-mobile md:font-h1 text-h1-mobile md:text-h1 text-on-surface">
              复习完成!
            </h1>
            <p class="font-body text-body text-on-surface-variant">
              你已经完成本轮所有生词复习，干得漂亮!
            </p>
          </header>

          <div
            class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] p-8 grid grid-cols-1 md:grid-cols-3 gap-6"
          >
            <div class="flex flex-col items-center gap-2">
              <div
                class="w-12 h-12 rounded-full bg-primary/10 flex items-center justify-center text-primary"
              >
                <span
                  class="material-symbols-outlined"
                  style="font-variation-settings: 'FILL' 1;"
                  >check_circle</span
                >
              </div>
              <span class="font-h3 text-h3 text-on-surface"
                >{{ stats.total }} 词</span
              >
              <span class="font-caption text-caption text-on-surface-variant"
                >本次复习</span
              >
            </div>
            <div class="flex flex-col items-center gap-2">
              <div
                class="w-12 h-12 rounded-full bg-tertiary/10 flex items-center justify-center text-tertiary"
              >
                <span
                  class="material-symbols-outlined"
                  style="font-variation-settings: 'FILL' 1;"
                  >trending_up</span
                >
              </div>
              <span class="font-h3 text-h3 text-on-surface"
                >{{ stats.mastery }}%</span
              >
              <span class="font-caption text-caption text-on-surface-variant"
                >掌握率</span
              >
            </div>
            <div class="flex flex-col items-center gap-2">
              <div
                class="w-12 h-12 rounded-full bg-secondary/10 flex items-center justify-center text-secondary"
              >
                <span
                  class="material-symbols-outlined"
                  style="font-variation-settings: 'FILL' 1;"
                  >timer</span
                >
              </div>
              <span class="font-h3 text-h3 text-on-surface"
                >{{ stats.minutes }} 分钟</span
              >
              <span class="font-caption text-caption text-on-surface-variant"
                >用时</span
              >
            </div>
          </div>

          <div
            class="inline-flex items-center gap-3 px-8 py-4 bg-tertiary/10 border border-tertiary/30 rounded-full"
          >
            <span
              class="material-symbols-outlined text-tertiary text-[28px]"
              style="font-variation-settings: 'FILL' 1;"
              >auto_awesome</span
            >
            <span class="font-h3 text-h3 text-tertiary font-bold">+50 XP</span>
          </div>

          <div class="flex flex-col md:flex-row gap-3 justify-center pt-4">
            <router-link
              to="/notebook"
              class="h-14 px-8 bg-primary text-on-primary font-label text-label rounded-full hover:bg-primary-fixed-dim transition-colors shadow-sm flex items-center justify-center gap-2"
            >
              <span class="material-symbols-outlined">arrow_back</span>
              返回生词本
            </router-link>
            <button
              class="h-14 px-8 bg-surface border border-outline-variant text-on-surface font-label text-label rounded-full hover:bg-surface-container transition-colors flex items-center justify-center gap-2"
              @click="restart"
            >
              <span class="material-symbols-outlined">refresh</span>
              再做一轮
            </button>
          </div>
        </section>
      </transition>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'
import { dictionary, notebook } from '@/api'
import { publishAssistantContext } from '@/utils/assistantContext'
import { getReviewPrimaryAction } from '@/utils/mobilePriorityContent'

const stage = ref('welcome') // welcome / reviewing / done
const reviewMode = ref('all')
const flipped = ref(false)
const currentIndex = ref(0)
const streak = ref(0)
const startedAt = ref(null)
const loading = ref(false)
const reviewError = ref('')
const startingReview = ref(false)
const ratingSubmitting = ref(false)

const allCards = ref([])
const todayNewCards = ref([])

const stats = ref({
  total: 0,
  mastery: 0,
  minutes: 0,
})

const modes = computed(() => [
  {
    value: 'all',
    label: '全部复习',
    description: '按间隔重复算法复习所有到期生词',
    icon: 'style',
    count: allCards.value.length,
  },
  {
    value: 'new',
    label: '今日新增',
    description: '今天新加入的生词',
    icon: 'auto_awesome',
    count: todayNewCards.value.length,
  },
])

// Filter cards based on review mode
const cards = computed(() => {
  if (reviewMode.value === 'new') {
    return todayNewCards.value
  }
  return allCards.value
})
const reviewPrimaryAction = computed(() => getReviewPrimaryAction(cards.value.length))

const currentCard = computed(() => cards.value[currentIndex.value] || cards.value[0] || {
  word: '',
  ipa: '',
  pos: '',
  level: '',
  definition: '',
  example: '',
  translation: '',
})

const progressPercent = computed(() => {
  return Math.round(((currentIndex.value + 1) / cards.value.length) * 100)
})

const sessionStats = computed(() => [
  { label: '已复习', value: currentIndex.value, color: 'text-primary' },
  { label: '已掌握', value: Math.max(0, currentIndex.value - 1), color: 'text-tertiary' },
  { label: '仍需复习', value: cards.value.length - currentIndex.value, color: 'text-warning' },
  { label: '连胜', value: streak.value, color: 'text-tertiary' },
])

const levelColor = (level) => {
  const colors = {
    A1: '#6859CD',
    A2: '#6859CD',
    B1: '#34A853',
    B2: '#34A853',
    C1: '#EA4335',
    C2: '#7857F8',
  }
  return colors[level] || '#6859CD'
}

const hydrateCardDetail = async (card) => {
  if (!card?.word || (card.definition && card.ipa)) return
  try {
    const detail = await dictionary.lookup(card.word)
    card.ipa ||= detail?.phoneticUs || detail?.phoneticUk || ''
    card.pos ||= detail?.partOfSpeech || ''
    card.definition ||= detail?.meaningCn || ''
    card.meaningEn ||= detail?.meaningEn || ''
    card.example ||= detail?.examples?.[0] || ''
    card.translation ||= card.definition
  } catch (error) {
    console.warn('[Review] 单词详情补全失败:', error.message)
  }
}

const startReview = async () => {
  if (startingReview.value || cards.value.length === 0) return
  startingReview.value = true
  try {
    stage.value = 'reviewing'
    currentIndex.value = 0
    flipped.value = false
    streak.value = 7
    startedAt.value = Date.now()
    await hydrateCardDetail(currentCard.value)
  } finally {
    startingReview.value = false
  }
}

const flipCard = () => {
  flipped.value = !flipped.value
}

const playWord = () => {
  if (!currentCard.value.word) return
  speechSynthesis.cancel()
  const utter = new SpeechSynthesisUtterance(currentCard.value.word)
  utter.lang = 'en-US'
  utter.rate = 0.9
  speechSynthesis.speak(utter)
}

const rateCard = async (rating) => {
  if (ratingSubmitting.value || !currentCard.value?.word) return
  ratingSubmitting.value = true
  try {
    // Only advance after the server confirms the review was saved.
    await submitReview(currentCard.value, rating)
    reviewError.value = ''
    if (rating === 'good' || rating === 'easy') streak.value += 1
    else streak.value = 0

    if (currentIndex.value < cards.value.length - 1) {
      currentIndex.value += 1
      flipped.value = false
      await hydrateCardDetail(currentCard.value)
    } else {
      finishReview()
    }
  } catch (e) {
    reviewError.value = e.message || '保存复习结果失败，请重试'
  } finally {
    ratingSubmitting.value = false
  }
}

const skipCard = () => {
  if (ratingSubmitting.value) return
  if (currentIndex.value < cards.value.length - 1) {
    currentIndex.value += 1
    flipped.value = false
    hydrateCardDetail(currentCard.value)
  } else {
    finishReview()
  }
}

const pauseSession = () => {
  if (
    confirm(
      '暂停当前复习进度? 已学习的进度会被保留，下次进入将从当前位置继续。'
    )
  ) {
    stage.value = 'welcome'
  }
}

const finishReview = () => {
  if (startedAt.value) {
    const elapsed = (Date.now() - startedAt.value) / 60000
    stats.value.minutes = Math.max(1, Math.round(elapsed))
  }
  stage.value = 'done'
}

const restart = () => {
  stage.value = 'welcome'
  currentIndex.value = 0
  flipped.value = false
}

// Load review data from backend
const loadReviewData = async () => {
  if (loading.value) return
  loading.value = true
  reviewError.value = ''
  try {
    // Get review queue (due words + new words)
    const data = await notebook.reviewQueue(50)

    const toCard = (item) => {
      const vocabulary = item?.vocabulary || item || {}
      return {
        collectionId: item?.collectionId || item?.id,
        word: vocabulary.word || item?.word || '',
        ipa: vocabulary.phonetic || item?.phonetic || '',
        pos: vocabulary.wordType || item?.wordType || '',
        level: vocabulary.cefrLevel || item?.cefrLevel || '',
        definition: vocabulary.meaningCn || item?.meaningCn || '',
        meaningEn: vocabulary.meaningEn || item?.meaningEn || '',
        example: vocabulary.exampleSentence || item?.exampleSentence || '',
        translation: vocabulary.meaningCn || item?.meaningCn || '',
        masteryLevel: item?.masteryLevel || 0,
        vocabularyId: item?.vocabularyId || vocabulary.id,
      sourceLabel: item?.sourceType === 'listening' ? '听力素材' : item?.sourceType === 'speaking' ? '口语素材' : item?.sourceType === 'writing' ? '写作素材' : '阅读素材',
      mnemonic: vocabulary.exampleSentence ? '翻面后查看该词在已保存学习素材中的使用语境。' : '',
      }
    }

    // API returns { queue, total }, not a bare list.  This was the primary
    // reason the review page appeared empty even for users with saved words.
    const cardData = Array.isArray(data?.queue) ? data.queue : []
    allCards.value = cardData.map(toCard).filter(card => card.word)

    // Calculate stats
    const total = allCards.value.length
    const mastered = allCards.value.filter(c => {
      const mastery = getMasteryLevel(c)
      return mastery >= 4
    }).length

    stats.value.total = total
    stats.value.mastery = total > 0 ? Math.round((mastered / total) * 100) : 0

    // Use the current user's server-side collection for today's new words.
    const today = new Date()
    today.setHours(0, 0, 0, 0)

    todayNewCards.value = []

    // Also check backend for today's new words
    try {
      const notebookData = await notebook.list({ page: 1, pageSize: 100 })
      const list = notebookData?.list || []
      const todayBackend = list.filter(item => {
        if (!item.collectedAt) return false
        const collectedDate = new Date(item.collectedAt)
        collectedDate.setHours(0, 0, 0, 0)
        return collectedDate.getTime() === today.getTime()
      })
      todayBackend.forEach(item => {
        const card = toCard(item)
        if (card.word && !todayNewCards.value.find(c => c.word === card.word)) {
          todayNewCards.value.push(card)
        }
      })
    } catch (e) {
      reviewError.value = e.message || '加载今日新词失败，请稍后重试'
    }

  } catch (e) {
    console.warn('[Review] Failed to load review data:', e)
    reviewError.value = e.message || '加载复习数据失败，请稍后重试'
    allCards.value = []
    todayNewCards.value = []
  } finally {
    loading.value = false
  }
}

const getMasteryLevel = (card) => {
  // Default mastery based on whether it's been reviewed
  return card.masteryLevel || 0
}

const submitReview = async (card, quality) => {
  if (!card.collectionId) throw new Error('复习记录不存在，请刷新后重试')
  const masteryLevel = quality === 'easy' ? 5 : quality === 'good' ? 4 : quality === 'hard' ? 2 : 1
  await notebook.submitReview({ collectionId: card.collectionId, masteryLevel })
}

onMounted(() => {
  loadReviewData()
  publishAssistantContext({ mode: 'review', activityHint: '用户正在生词复习流程中；当复习卡片出现时，可帮助记忆当前单词。' })
})

watch([currentCard, stage], ([card, reviewStage]) => {
  publishAssistantContext({
    mode: 'review',
    selectedWord: reviewStage === 'reviewing' ? card?.word || '' : '',
    wordMeaning: reviewStage === 'reviewing' ? card?.definition || card?.translation || '' : '',
    activityHint: reviewStage === 'reviewing'
      ? '用户正在复习当前单词；可提供联想记忆、词根词缀、搭配和例句建议。'
      : '用户正在复习页面，可引导其开始或完成今日复习。',
  })
})
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(8px);
}
.review-page :deep(button) {
  transition: transform .18s ease, box-shadow .18s ease, background-color .18s ease;
}
.review-page :deep(button:hover:not(:disabled)) {
  transform: translateY(-1px);
}
.review-page :deep(button:active:not(:disabled)) {
  transform: translateY(0) scale(.98);
}
@media (min-width: 1024px) {
  .review-page :deep(.flashcard-container) {
    min-height: 460px;
  }
}
</style>
