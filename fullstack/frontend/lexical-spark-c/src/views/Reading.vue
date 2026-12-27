<template>
  <AppLayout>
    <div v-if="loading" class="flex items-center justify-center min-h-[60vh]">
      <div class="text-on-surface-variant">加载中...</div>
    </div>

    <div v-else-if="error" class="p-8 text-center">
      <div class="text-error mb-4">{{ error }}</div>
      <button @click="loadData" class="px-4 py-2 bg-primary text-on-primary rounded-lg">重试</button>
    </div>

    <div v-else-if="!chapter" class="p-8 text-center text-on-surface-variant">
      章节不存在
    </div>

    <div v-else class="reading-canvas">
      <!-- Top bar with level/tag info -->
      <header class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <button
            class="w-10 h-10 rounded-full flex items-center justify-center hover:bg-surface-container transition-colors"
            @click="goBack"
          >
            <span class="material-symbols-outlined">arrow_back</span>
          </button>
          <div>
            <h1 class="font-h2 text-h2 text-on-surface">{{ chapter.titleCn || chapter.title }}</h1>
          </div>
        </div>
        <div class="hidden md:flex items-center gap-2">
          <span class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant">{{ story?.level || 'B1' }}</span>
          <span class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant flex items-center gap-1">
            <span class="material-symbols-outlined text-[14px]">schedule</span> {{ story?.duration || 45 }}分钟
          </span>
          <button
            class="w-10 h-10 rounded-full flex items-center justify-center hover:bg-surface-container transition-colors"
            :class="{ 'bg-primary text-on-primary': isSpeaking }"
            @click="toggleSpeak"
          >
            <span class="material-symbols-outlined">{{ isSpeaking ? 'volume_off' : 'volume_up' }}</span>
          </button>
          <button
            class="px-3 py-1 rounded-full bg-surface-container text-on-surface-variant hover:bg-surface-variant flex items-center gap-1 transition-colors"
            @click="cycleRate"
          >
            <span class="font-label text-label">{{ Math.round(rate) }}x</span>
          </button>
          <!-- 语言切换 -->
          <div class="flex items-center bg-surface-container rounded-full p-1 gap-0.5">
            <button
              v-for="lang in ['en', 'both', 'cn']"
              :key="lang"
              class="px-2.5 py-1 rounded-full font-label text-label transition-colors"
              :class="displayLang === lang
                ? 'bg-primary text-on-primary shadow-sm'
                : 'text-on-surface-variant hover:text-on-surface'"
              @click="toggleLang(lang)"
            >
              {{ lang === 'en' ? 'EN' : lang === 'cn' ? '中' : '双' }}
            </button>
          </div>
        </div>
      </header>

      <!-- Progress Stepper -->
      <div class="flex items-center justify-center mb-6 overflow-x-auto pb-1">
        <ul class="flex items-center justify-center gap-2 md:gap-4">
          <li class="flex items-center gap-2 text-primary">
            <span class="w-6 h-6 rounded-full bg-primary text-on-primary flex items-center justify-center font-label text-label text-xs">1</span>
            <span class="font-label text-label hidden md:block">阅读</span>
          </li>
          <li class="hidden md:block w-8 h-[1px] bg-outline-variant"></li>
          <li class="flex items-center gap-2 text-on-surface-variant opacity-60">
            <span class="w-6 h-6 rounded-full border border-outline-variant flex items-center justify-center font-label text-label text-xs">2</span>
            <span class="font-label text-label hidden md:block">听力</span>
          </li>
          <li class="hidden md:block w-8 h-[1px] bg-outline-variant"></li>
          <li class="flex items-center gap-2 text-on-surface-variant opacity-60">
            <span class="w-6 h-6 rounded-full border border-outline-variant flex items-center justify-center font-label text-label text-xs">3</span>
            <span class="font-label text-label hidden md:block">口语</span>
          </li>
          <li class="hidden md:block w-8 h-[1px] bg-outline-variant"></li>
          <li class="flex items-center gap-2 text-on-surface-variant opacity-60">
            <span class="w-6 h-6 rounded-full border border-outline-variant flex items-center justify-center font-label text-label text-xs">4</span>
            <span class="font-label text-label hidden md:block">写作</span>
          </li>
        </ul>
      </div>

      <!-- Main Content Grid: 70% content + 30% sidebar -->
      <main class="flex flex-col lg:flex-row gap-6">
        <!-- Left: Reading Canvas (70%) -->
        <article class="w-full lg:w-[70%] flex-shrink-0">
          <!-- 章节导航 -->
          <div v-if="chapterList.length > 0" class="flex items-center gap-2 mb-4 overflow-x-auto pb-2">
            <button
              v-for="c in chapterList"
              :key="c.id"
              class="px-3 py-1.5 rounded-full text-sm whitespace-nowrap transition-colors"
              :class="c.id === chapter.id
                ? 'bg-primary text-on-primary'
                : 'bg-surface-container text-on-surface-variant hover:text-on-surface'"
              @click="goToChapter(c)"
            >
              Ch{{ c.chapterNumber }}: {{ c.title }}
            </button>
          </div>

          <!-- Reading content card -->
          <div class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 p-6 md:p-12 lg:min-h-[calc(100vh-15rem)]">
            <div class="max-w-[640px] mx-auto">
              <h2 class="font-h2 text-h2 mb-6 text-on-surface">{{ chapter.title }}</h2>
              <div class="prose max-w-none">
                <div
                  v-for="(item, pIdx) in displayParagraphs"
                  :key="pIdx"
                  :id="`reading-paragraph-${pIdx}`"
                  class="mb-6 scroll-mt-24 rounded-xl transition-colors"
                  :class="pIdx === currentSectionIdx ? 'bg-primary/5 px-2 -mx-2' : ''"
                >
                  <!-- 英文段落（可点击查词） -->
                  <p
                    v-if="item.en"
                    class="text-[17px] leading-[2.2] text-on-surface"
                    :class="{ 'cursor-pointer': !item.isBilingual }"
                    @click="!item.isBilingual && playSentence(item.en)"
                  >
                    <span
                      v-for="(word, wIdx) in tokenize(typeof item === 'string' ? item : item.en)"
                      :key="`${pIdx}-${wIdx}`"
                      class="interactive-word"
                      :class="{ active: activeWordKey === `${pIdx}-${wIdx}` }"
                      @click.stop="onWordClick($event, word, pIdx, wIdx)"
                    >{{ word }} </span>
                  </p>
                  <!-- 中文翻译（双语模式下显示） -->
                  <p
                    v-if="item.cn"
                    class="text-[15px] leading-[2.2] text-on-surface-variant mt-1 border-l-2 border-secondary/40 pl-4"
                  >
                    {{ item.cn }}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </article>

        <!-- Right: Side Panel (30%) -->
        <aside class="w-full lg:w-[30%] flex flex-col gap-4 lg:sticky lg:top-4 lg:self-start lg:max-h-[calc(100vh-8rem)] lg:overflow-y-auto lg:pr-1">
          <!-- AI 上下文洞察 -->
          <div class="bg-secondary-container text-on-secondary-container rounded-[20px] p-6 shadow-sm relative overflow-hidden">
            <div class="absolute -top-10 -right-10 w-32 h-32 bg-on-secondary-container opacity-10 rounded-full blur-2xl"></div>
            <div class="flex items-center gap-2 mb-3 relative z-10">
              <span class="material-symbols-outlined text-[20px]">auto_awesome</span>
              <h3 class="font-section-title text-section-title">AI 洞察</h3>
            </div>
            <p class="font-body text-body opacity-90 relative z-10 leading-relaxed">
              {{ aiInsightLoading ? '正在基于本章内容生成学习洞察…' : (chapter.aiContextInsight || '可基于本章已入库内容提问，回答会附带检索依据。') }}
            </p>
            <div v-if="aiInsightError" class="relative z-10 mt-3 flex items-center justify-between gap-3 rounded-xl bg-white/60 px-3 py-2 text-xs text-on-surface">
              <span>{{ aiInsightError }}</span>
              <span class="flex shrink-0 items-center gap-3"><router-link v-if="aiInsightError.includes('额度')" to="/membership" class="font-semibold text-primary">查看权益</router-link><button class="font-semibold text-primary" :disabled="aiInsightLoading" @click="loadAiInsight">重试</button></span>
            </div>
            <div class="relative z-10 mt-4 pt-4 border-t border-on-secondary-container/15">
              <label for="reading-ai-question" class="font-caption text-caption opacity-80 block mb-2">基于本章内容提问 · 流式回复</label>
              <div class="flex gap-2">
                <input
                  id="reading-ai-question"
                  v-model="aiQuestion"
                  maxlength="500"
                  class="min-w-0 flex-1 rounded-xl px-3 py-2 bg-white/70 text-on-surface border border-transparent focus:border-primary outline-none"
                  placeholder="例如：这一段为什么使用过去完成时？"
                  @keyup.enter="askReadingQuestion"
                />
                <button
                  class="w-10 h-10 rounded-xl bg-primary text-on-primary flex items-center justify-center disabled:opacity-50"
                  :disabled="aiAsking || !aiQuestion.trim()"
                  @click="askReadingQuestion"
                >
                  <span class="material-symbols-outlined text-[18px]">{{ aiAsking ? 'progress_activity' : 'send' }}</span>
                </button>
              </div>
              <p v-if="aiError" class="mt-2 text-xs text-error">{{ aiError }}</p>
              <div v-if="aiAnswer" class="mt-3 rounded-xl bg-white/60 p-3 text-sm leading-relaxed text-on-surface">
                <p class="whitespace-pre-line">{{ aiAnswer.answer }}</p>
                <div v-if="aiAnswer.citations?.length" class="mt-2 pt-2 border-t border-outline-variant/30 text-xs text-on-surface-variant">
                  依据：{{ aiAnswer.citations.map((item, index) => `[S${index + 1}] ${item.title}`).join('；') }}
                </div>
              </div>
            </div>
          </div>

          <!-- 核心词汇（后台词汇） -->
          <div v-if="words.length > 0" class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 overflow-hidden flex flex-col">
            <div class="p-4 border-b border-outline-variant/30 bg-surface-bright">
              <h3 class="font-section-title text-section-title text-on-surface">核心词汇</h3>
            </div>
            <div class="p-2 flex flex-col gap-1 max-h-[360px] overflow-y-auto">
              <div
                v-for="w in words.slice(0, 6)"
                :key="w.id"
                class="p-3 rounded-xl transition-colors flex flex-col gap-1 cursor-pointer"
                :class="activeWord === w.word.toLowerCase()
                  ? 'bg-primary-fixed/20 border border-primary-fixed'
                  : 'hover:bg-surface-container-low border border-transparent'"
                @click="onSidebarWordClick(w)"
              >
                <div class="flex justify-between items-start">
                  <div class="flex items-center gap-2 flex-wrap">
                    <span class="font-section-title text-section-title" :class="activeWord === w.word.toLowerCase() ? 'text-primary' : 'text-on-surface'">{{ w.word }}</span>
                    <span class="font-caption text-caption text-on-surface-variant italic">{{ w.partOfSpeech || '名词' }}</span>
                  </div>
                  <button
                    class="w-8 h-8 rounded-full flex items-center justify-center transition-colors"
                    :class="activeWord === w.word.toLowerCase() ? 'text-primary hover:bg-primary-container' : 'text-on-surface-variant hover:bg-surface-container'"
                    @click.stop="speak(w.word)"
                  >
                    <span class="material-symbols-outlined text-[18px]">volume_up</span>
                  </button>
                </div>
                <p v-if="w.meaningCn" class="font-body text-body text-on-surface text-sm leading-relaxed">{{ w.meaningCn }}</p>
                <p v-if="w.meaningEn || w.definition" class="font-caption text-caption text-secondary italic leading-relaxed">🇬🇧 {{ w.meaningEn || w.definition }}</p>
                <p v-if="w.exampleSentence" class="font-caption text-caption text-on-surface-variant italic leading-relaxed mt-0.5 border-l-2 border-secondary/30 pl-2">"{{ w.exampleSentence }}"</p>
              </div>
            </div>
          </div>

          <!-- 核心词汇（自动提取） -->
          <div v-if="words.length === 0" class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 overflow-hidden flex flex-col">
            <div class="p-4 border-b border-outline-variant/30 bg-surface-bright flex justify-between items-center">
              <h3 class="font-section-title text-section-title text-on-surface">核心词汇</h3>
              <div class="flex items-center gap-2">
                <span v-if="coreVocabLoading" class="material-symbols-outlined text-primary animate-spin text-[18px]">progress_activity</span>
                <span class="material-symbols-outlined text-outline text-[20px]">auto_awesome</span>
              </div>
            </div>
            <div v-if="coreVocabLoading && coreVocabulary.length === 0" class="p-6 text-center text-on-surface-variant">
              <span class="material-symbols-outlined text-[24px] animate-spin text-primary mb-2">progress_activity</span>
              <p class="font-caption text-caption">正在提取核心词汇...</p>
            </div>
            <div v-else class="flex flex-col">
              <div
                v-for="(item, idx) in coreVocabulary"
                :key="idx"
                class="p-4 border-b border-surface-variant hover:bg-surface transition-colors group flex items-start justify-between gap-4 cursor-pointer"
                :class="{ 'border-b-0': idx === coreVocabulary.length - 1 }"
                @click="onCoreVocabClick(item)"
              >
                <div class="flex-1 min-w-0">
                  <div class="flex items-center gap-2 flex-wrap">
                    <span class="font-section-title text-section-title text-on-surface">{{ item.word }}</span>
                    <span v-if="item.phonetic" class="font-caption text-caption text-on-surface-variant italic">{{ item.phonetic }}</span>
                    <span v-if="item.pos" class="px-1.5 py-0.5 bg-surface-container rounded text-[10px] font-label text-on-surface-variant">{{ item.pos }}</span>
                  </div>
                  <p v-if="item.meaningCn" class="font-body text-body text-on-surface text-sm leading-relaxed mt-1">{{ item.meaningCn }}</p>
                  <p v-if="item.meaningEn" class="font-caption text-caption text-secondary italic leading-relaxed">🇬🇧 {{ item.meaningEn }}</p>
                  <p v-if="item.example" class="font-caption text-caption text-on-surface-variant italic leading-relaxed mt-0.5 border-l-2 border-secondary/30 pl-2">"{{ item.example }}"</p>
                </div>
                <button
                  class="text-outline group-hover:text-primary transition-colors p-2 bg-surface-container rounded-full flex-shrink-0"
                  @click.stop="speak(item.word)"
                >
                  <span class="material-symbols-outlined text-[18px]">volume_up</span>
                </button>
              </div>
              <div v-if="!coreVocabLoading && coreVocabulary.length === 0 && words.length === 0" class="p-6 text-center text-on-surface-variant">
                <p class="font-caption text-caption">暂无核心词汇</p>
              </div>
            </div>
          </div>

          <!-- 章节简介 -->
          <div v-if="story?.description" class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 p-5 flex flex-col gap-3">
            <div class="flex items-center gap-2 text-primary">
              <span class="material-symbols-outlined text-[20px]">menu_book</span>
              <h3 class="font-section-title text-section-title text-on-surface">章节简介</h3>
            </div>
            <p class="font-caption text-caption text-on-surface-variant leading-relaxed">{{ story.description }}</p>
            <div v-if="story?.cefrLevel || story?.category" class="flex items-center gap-2 flex-wrap">
              <span v-if="story.cefrLevel" class="px-2 py-0.5 bg-primary/10 text-primary rounded-full text-[11px] font-label">CEFR {{ story.cefrLevel }}</span>
              <span v-if="story.category" class="px-2 py-0.5 bg-surface-container text-on-surface-variant rounded-full text-[11px] font-label">{{ categoryLabel }}</span>
            </div>
          </div>

          <!-- 学习目标 -->
          <div class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 p-5 flex flex-col gap-3">
            <div class="flex items-center gap-2 text-primary">
              <span class="material-symbols-outlined text-[20px]">checklist</span>
              <h3 class="font-section-title text-section-title text-on-surface">学习目标</h3>
            </div>
            <div class="flex flex-col gap-2">
              <div v-for="(obj, i) in learningObjectives" :key="i" class="flex items-start gap-2">
                <span class="material-symbols-outlined text-primary text-[16px] mt-0.5">radio_button_checked</span>
                <p class="font-caption text-caption text-on-surface-variant leading-relaxed">{{ obj }}</p>
              </div>
            </div>
          </div>

          <!-- 阅读技巧 -->
          <div class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 p-5 flex flex-col gap-3">
            <div class="flex items-center gap-2 text-primary">
              <span class="material-symbols-outlined text-[20px]">auto_stories</span>
              <h3 class="font-section-title text-section-title text-on-surface">阅读技巧</h3>
            </div>
            <div class="flex flex-col gap-2">
              <div v-for="(tip, i) in readingTips" :key="i" class="flex items-start gap-2">
                <span class="material-symbols-outlined text-secondary text-[16px] mt-0.5">lightbulb</span>
                <p class="font-caption text-caption text-on-surface-variant leading-relaxed">{{ tip }}</p>
              </div>
            </div>
          </div>

          <!-- 语法重点 -->
          <div v-if="grammarFocus" class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 p-5 flex flex-col gap-3">
            <div class="flex items-center gap-2 text-primary">
              <span class="material-symbols-outlined text-[20px]">spellcheck</span>
              <h3 class="font-section-title text-section-title text-on-surface">语法重点</h3>
            </div>
            <p class="font-caption text-caption text-on-surface-variant leading-relaxed">{{ grammarFocus }}</p>
          </div>

          <!-- 文化小贴士 -->
          <div v-if="chapter.culturalTips" class="bg-surface-container-lowest rounded-[20px] shadow-sm border border-outline-variant/30 p-5 flex flex-col gap-3">
            <div class="flex items-center gap-2 text-tertiary-container">
              <span class="material-symbols-outlined text-[20px]">lightbulb</span>
              <h3 class="font-section-title text-section-title text-on-surface">文化提示</h3>
            </div>
            <p class="font-caption text-caption text-on-surface-variant leading-relaxed">{{ chapter.culturalTips }}</p>
          </div>
        </aside>
      </main>

      <!-- Fixed Footer with section navigation and next action -->
      <footer class="fixed bottom-0 left-0 w-full bg-surface-container-lowest border-t border-outline-variant shadow-[0_-4px_20px_rgba(0,0,0,0.05)] py-4 px-4 md:px-8 z-50">
        <div class="max-w-content_max_width mx-auto flex flex-col md:flex-row justify-between items-center gap-4">
          <!-- Section Navigation (翻书) -->
          <div class="flex items-center gap-3 w-full md:w-1/2">
            <button
              :disabled="!canGoPrevSection"
              class="w-9 h-9 rounded-full flex items-center justify-center transition-colors"
              :class="canGoPrevSection
                ? 'bg-surface-container text-on-surface-variant hover:bg-surface-variant hover:text-on-surface'
                : 'bg-surface-container-lowest text-outline-disabled cursor-not-allowed'"
              @click="goToPrevSection"
            >
              <span class="material-symbols-outlined text-[20px]">chevron_left</span>
            </button>

            <div class="flex-1 flex flex-col gap-1">
              <div class="flex justify-between items-center">
                <span class="font-label text-label text-on-surface-variant">段落</span>
                <span class="font-label text-label text-primary font-bold">
                  {{ paragraphs.length > 0 ? currentSectionIdx + 1 : 0 }} / {{ paragraphs.length || 0 }}
                </span>
              </div>
              <div class="w-full bg-surface-container-highest rounded-full h-1.5 overflow-hidden">
                <div
                  class="bg-primary h-full rounded-full transition-all duration-300"
                  :style="{ width: paragraphs.length > 0 ? ((currentSectionIdx + 1) / paragraphs.length * 100) + '%' : '0%' }"
                ></div>
              </div>
            </div>

            <button
              :disabled="!canGoNextSection"
              class="w-9 h-9 rounded-full flex items-center justify-center transition-colors"
              :class="canGoNextSection
                ? 'bg-surface-container text-on-surface-variant hover:bg-surface-variant hover:text-on-surface'
                : 'bg-surface-container-lowest text-outline-disabled cursor-not-allowed'"
              @click="goToNextSection"
            >
              <span class="material-symbols-outlined text-[20px]">chevron_right</span>
            </button>
          </div>

          <!-- Next Action: 永远去听力 -->
          <button
            @click="goToListening"
            class="w-full md:w-auto h-12 bg-primary hover:bg-on-primary-fixed-variant text-on-primary font-label text-label px-8 rounded-xl transition-colors flex items-center justify-center gap-2 shadow-sm"
          >
            <span>下一步：听力训练</span>
            <span class="material-symbols-outlined text-[18px]">arrow_forward</span>
          </button>
        </div>
      </footer>

      <!-- Bottom padding for fixed footer -->
      <div class="h-24"></div>
    </div>

    <!-- Word Popup -->
    <WordPopup
      :visible="showWordPopup"
      :word="popupWord"
      :phonetic="popupPhonetic"
      :pos="popupPos"
      :meaning-cn="popupMeaningCn"
      :meaning-en="popupMeaningEn"
      :example="popupExample"
      :level="popupLevel"
      :position="popupPosition"
      :source-type="'reading'"
      :source-story-id="storyId"
      :source-chapter-id="chapterIdNum"
      @close="closeWordPopup"
      @added="onWordAdded"
    />
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useContent } from '@/composables/useContent'
import { useTts } from '@/composables/useSpeech'
import { ai as aiApi, dictionary as dictionaryApi, vocabulary as vocabularyApi, learning as learningApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import WordPopup from '@/components/WordPopup.vue'
import { publishAssistantContext } from '@/utils/assistantContext'

const route = useRoute()
const router = useRouter()
let learningStartedAt = Date.now()
const { chapter, story, chapterList, loading, error, fetchChapter, fetchStory } = useContent()
const { isSpeaking, rate, speak, stop } = useTts()

const words = ref([])
const progress = ref(0)
const activeWord = ref(null)
const activeWordKey = ref(null) // unique key: "pIdx-wIdx"
const showWordPopup = ref(false)
const popupWord = ref('')
const popupPhonetic = ref('')
const popupPos = ref('')
const popupMeaningCn = ref('')
const popupMeaningEn = ref('')
const popupExample = ref('')
const popupLevel = ref('')
const popupPosition = ref({ x: 0, y: 0 })
const aiQuestion = ref('')
const aiAsking = ref(false)
const aiAnswer = ref(null)
const aiError = ref('')
const aiInsightLoading = ref(false)
const aiInsightError = ref('')

// 核心词汇（自动提取）
const coreVocabulary = ref([])
const coreVocabLoading = ref(false)

// 双语显示模式：'en' | 'cn' | 'both'
const displayLang = ref('en')

const cnParagraphs = computed(() => {
  if (!chapter.value?.readingContentCn) return []
  return chapter.value.readingContentCn.split(/\n\n+/).filter(p => p.trim())
})

// 当前显示的段落内容（根据语言模式）
// 返回结构：{ en: string, cn: string, isBilingual: boolean }
const displayParagraphs = computed(() => {
  if (displayLang.value === 'cn') {
    return cnParagraphs.value.map(cn => ({ en: '', cn, isBilingual: false }))
  }
  if (displayLang.value === 'both') {
    // 中英双语并排：每段英文配对其中文
    return paragraphs.value.map((en, i) => ({
      en,
      cn: cnParagraphs.value[i] || '',
      isBilingual: true
    }))
  }
  // 英文模式
  return paragraphs.value.map(en => ({ en, cn: '', isBilingual: false }))
})

const toggleLang = (lang) => {
  displayLang.value = lang
}

// 分类标签中文映射
const categoryLabel = computed(() => {
  const map = { business: '商务', campus: '校园', travel: '旅行', classic: '经典', sci: '科幻', daily: '日常', academic: '学术' }
  return map[story.value?.category] || story.value?.category || ''
})

// 学习目标（根据章节内容动态生成）
const learningObjectives = computed(() => {
  const content = chapter.value?.readingContentEn || ''
  const objectives = []
  if (content.length > 100) objectives.push('理解文章大意，把握主旨信息')
  if (content.includes('.')) objectives.push('识别并理解不同句型结构')
  if (content.includes(',')) objectives.push('掌握描述性词汇和表达')
  if (content.length > 200) objectives.push('提升阅读理解与推断能力')
  objectives.push('积累实用表达，应用于口语和写作')
  objectives.push('通过上下文推断生词含义')
  return objectives.slice(0, 4)
})

// 阅读技巧（根据内容类型动态展示）
const readingTips = computed(() => {
  const content = (chapter.value?.readingContentEn || '').toLowerCase()
  const tips = []
  if (content.includes('?')) tips.push('注意对话中的问句表达，可用于口语练习')
  if (content.includes('i think') || content.includes('i believe')) tips.push('学习表达观点的常用句型：I think / I believe / In my opinion')
  if (content.includes('however') || content.includes('therefore')) tips.push('注意逻辑连接词：however, therefore, moreover, in addition')
  if (content.includes('\"') || content.includes("'")) tips.push('关注引号内的直接引语，体会真实口语表达')
  if (content.includes('would') || content.includes('could')) tips.push('学习礼貌请求和建议的委婉表达')
  if (tips.length === 0) {
    tips.push('先通读全文了解大意，再精读理解细节')
    tips.push('遇到生词根据上下文推断含义')
    tips.push('注意句子之间的逻辑关系')
  }
  return tips.slice(0, 3)
})

// 语法重点（从内容中提取）
const grammarFocus = computed(() => {
  const content = (chapter.value?.readingContentEn || '').toLowerCase()
  if (content.includes('would you')) return 'would 用于礼貌请求：Would you like... / Would you mind...'
  if (content.includes("i'm going to") || content.includes('i\'m going to')) return 'be going to 表示计划或意图'
  if (content.includes('have to') || content.includes('has to')) return 'have to / has to 表示必要性'
  if (content.includes('could you') || content.includes('can i')) return 'could / can 用于礼貌询问和请求'
  if (content.includes('i\'ve') || content.includes('i have')) return '现在完成时：have/has + 过去分词'
  if (content.includes('was ') || content.includes('were ')) return '一般过去时：描述过去发生的事件'
  if (content.includes('if ') || content.includes('if you')) return '条件句：if 引导的条件状语从句'
  return ''
})

// 停用词列表（常见词不作为核心词汇）
const STOP_WORDS = new Set([
  'the', 'a', 'an', 'and', 'or', 'but', 'in', 'on', 'at', 'to', 'for', 'of', 'with', 'by',
  'from', 'up', 'about', 'into', 'through', 'during', 'before', 'after', 'above', 'below',
  'between', 'under', 'again', 'further', 'then', 'once', 'here', 'there', 'when', 'where',
  'why', 'how', 'all', 'each', 'few', 'more', 'most', 'other', 'some', 'such', 'no', 'nor',
  'not', 'only', 'own', 'same', 'so', 'than', 'too', 'very', 's', 't', 'can', 'will', 'just',
  'don', 'should', 'now', 'i', 'me', 'my', 'myself', 'we', 'our', 'ours', 'ourselves', 'you',
  'your', 'yours', 'yourself', 'yourselves', 'he', 'him', 'his', 'himself', 'she', 'her',
  'hers', 'herself', 'it', 'its', 'itself', 'they', 'them', 'their', 'theirs', 'themselves',
  'what', 'which', 'who', 'whom', 'this', 'that', 'these', 'those', 'am', 'is', 'are', 'was',
  'were', 'be', 'been', 'being', 'have', 'has', 'had', 'having', 'do', 'does', 'did', 'doing',
  'would', 'could', 'ought', 'i\'m', 'you\'re', 'he\'s', 'she\'s', 'it\'s', 'we\'re',
  'they\'re', 'i\'ve', 'you\'ve', 'we\'ve', 'they\'ve', 'i\'d', 'you\'d', 'he\'d', 'she\'d',
  'we\'d', 'they\'d', 'i\'ll', 'you\'ll', 'he\'ll', 'she\'ll', 'we\'ll', 'they\'ll', 'isn',
  'aren', 'wasn', 'weren', 'hasn', 'haven', 'hadn', 'doesn', 'don', 'didn', 'won', 'wouldn',
  'shan', 'shouldn', 'couldn', 'mustn', 'needn', 'mightn', 'must', 'shall', 'may', 'might',
  'also', 'get', 'got', 'getting', 'make', 'made', 'making', 'go', 'went', 'going', 'gone',
  'come', 'came', 'coming', 'take', 'took', 'taking', 'see', 'saw', 'seeing', 'seen',
  'know', 'knew', 'knowing', 'known', 'think', 'thought', 'thinking', 'say', 'said', 'saying',
  'tell', 'told', 'telling', 'ask', 'asked', 'asking', 'use', 'used', 'using', 'find',
  'found', 'finding', 'give', 'gave', 'giving', 'given', 'tell', 'told', 'like', 'look',
  'looked', 'looking', 'want', 'wanted', 'wanting', 'show', 'showed', 'showing', 'shown',
  'put', 'putting', 'keep', 'kept', 'keeping', 'let', 'begin', 'began', 'begun', 'seem',
  'seemed', 'seeming', 'help', 'helped', 'helping', 'talk', 'talked', 'talking', 'turn',
  'turned', 'turning', 'start', 'started', 'starting', 'work', 'worked', 'working', 'run',
  'ran', 'running', 'move', 'moved', 'moving', 'live', 'lived', 'living', 'believe',
  'believed', 'believing', 'hold', 'held', 'holding', 'bring', 'brought', 'bringing',
  'happen', 'happened', 'happening', 'write', 'wrote', 'writing', 'written', 'sit', 'sat',
  'sitting', 'stand', 'stood', 'standing', 'lose', 'lost', 'losing', 'pay', 'paid', 'paying',
  'meet', 'met', 'meeting', 'include', 'included', 'including', 'continue', 'continued',
  'continue', 'set', 'setting', 'learn', 'learned', 'learning', 'change', 'changed', 'changing',
  'lead', 'led', 'leading', 'understand', 'understood', 'understanding', 'watch', 'watched',
  'watching', 'follow', 'followed', 'following', 'stop', 'stopped', 'stopping', 'create',
  'created', 'creating', 'speak', 'spoke', 'speaking', 'spoken', 'read', 'reading', 'allow',
  'allowed', 'allowing', 'add', 'added', 'adding', 'spend', 'spent', 'spending', 'grow',
  'grew', 'growing', 'grown', 'open', 'opened', 'opening', 'walk', 'walked', 'walking',
  'win', 'won', 'winning', 'offer', 'offered', 'offering', 'remember', 'remembered',
  'remembering', 'love', 'loved', 'loving', 'consider', 'considered', 'considering',
  'appear', 'appeared', 'appearing', 'buy', 'bought', 'buying', 'wait', 'waited', 'waiting',
  'serve', 'served', 'serving', 'die', 'died', 'dying', 'send', 'sent', 'sending',
  'expect', 'expected', 'expecting', 'build', 'built', 'building', 'stay', 'stayed',
  'staying', 'fall', 'fell', 'falling', 'fallen', 'cut', 'cutting', 'reach', 'reached',
  'reaching', 'kill', 'killed', 'killing', 'remain', 'remained', 'remaining', 'suggest',
  'suggested', 'suggesting', 'raise', 'raised', 'raising', 'pass', 'passed', 'passing',
  'sell', 'sold', 'selling', 'require', 'required', 'requiring', 'report', 'reported',
  'reporting', 'decide', 'decided', 'deciding', 'pull', 'pulled', 'pulling',
])

// 从文本中提取核心词汇
const extractWordsFromText = (text) => {
  if (!text) return []
  const words = text.toLowerCase().match(/[a-z]+/g) || []
  const freq = {}
  words.forEach(w => {
    if (w.length > 3 && !STOP_WORDS.has(w) && !/^\d+$/.test(w)) {
      freq[w] = (freq[w] || 0) + 1
    }
  })
  return Object.entries(freq)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 12)
    .map(([word]) => word)
}

const fetchWordMeaning = async (word) => {
  try {
    const data = await dictionaryApi.lookup(word)
    return {
      phonetic: data?.phoneticUs || data?.phoneticUk || '',
      pos: data?.partOfSpeech || '',
      meaningCn: data?.meaningCn || '',
      meaningEn: data?.meaningEn || '',
      example: data?.examples?.[0] || '',
    }
  } catch {}
  return null
}

// 提取并获取核心词汇的中文释义
const extractCoreVocabulary = async () => {
  const content = chapter.value?.readingContentEn
  if (!content) return

  coreVocabLoading.value = true
  coreVocabulary.value = []

  const wordList = extractWordsFromText(content)

  // 最多并行获取6个单词的释义
  const promises = wordList.slice(0, 8).map(async (word) => {
    const info = await fetchWordMeaning(word)
    return {
      word,
      phonetic: info?.phonetic || '',
      pos: info?.pos || '',
      meaningCn: info?.meaningCn || '',
      meaningEn: info?.meaningEn || '',
      example: info?.example || '',
    }
  })

  const results = await Promise.all(promises)
  coreVocabulary.value = results.filter(r => r.meaningCn || r.meaningEn)
  coreVocabLoading.value = false
}

// 点击自动提取的核心词汇
const onCoreVocabClick = (item) => {
  activeWord.value = item.word.toLowerCase()
  activeWordKey.value = null

  popupWord.value = item.word
  popupPhonetic.value = item.phonetic || ''
  popupPos.value = item.pos || ''
  popupMeaningCn.value = item.meaningCn || ''
  popupMeaningEn.value = item.meaningEn || ''
  popupExample.value = item.example || ''
  popupLevel.value = ''

  popupPosition.value = { x: window.innerWidth / 2, y: window.innerHeight / 2 }
  showWordPopup.value = true
}

const storyId = computed(() => Number(route.params.storyId))
const chapterIdNum = computed(() => Number(route.params.chapterId))

const paragraphs = computed(() => {
  if (!chapter.value?.readingContentEn) return []
  return chapter.value.readingContentEn.split(/\n\n+/).filter(p => p.trim())
})

const currentSectionIdx = ref(0)

const prevChapter = computed(() => {
  if (!chapter.value || chapterList.value.length === 0) return null
  const idx = chapterList.value.findIndex(c => c.id === chapter.value.id)
  return idx > 0 ? chapterList.value[idx - 1] : null
})

const nextChapter = computed(() => {
  if (!chapter.value || chapterList.value.length === 0) return null
  const idx = chapterList.value.findIndex(c => c.id === chapter.value.id)
  return idx >= 0 && idx < chapterList.value.length - 1 ? chapterList.value[idx + 1] : null
})

const canGoPrevSection = computed(() => currentSectionIdx.value > 0)
const canGoNextSection = computed(() => currentSectionIdx.value < paragraphs.value.length - 1)
const currentParagraph = computed(() => paragraphs.value[currentSectionIdx.value] || '')

const scrollToCurrentSection = () => {
  requestAnimationFrame(() => {
    document.getElementById(`reading-paragraph-${currentSectionIdx.value}`)
      ?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  })
}

const goToPrevSection = () => {
  if (canGoPrevSection.value) {
    currentSectionIdx.value--
    progress.value = Math.round(((currentSectionIdx.value + 1) / paragraphs.value.length) * 100)
    scrollToCurrentSection()
  }
}

const goToNextSection = () => {
  if (canGoNextSection.value) {
    currentSectionIdx.value++
    progress.value = Math.round(((currentSectionIdx.value + 1) / paragraphs.value.length) * 100)
    scrollToCurrentSection()
  }
}

const loadData = async () => {
  const sId = storyId.value
  const cId = chapterIdNum.value
  await fetchStory(sId)
  await fetchChapter(sId, cId)
  // The URL carries chapterNumber, but assistant APIs need the real database id.
  // Publish the same resolved chapter that this page is rendering; the global
  // floating assistant can then safely scope each question to this chapter.
  if (chapter.value?.id) {
    publishAssistantContext({
      mode: 'reading',
      storyId: sId,
      chapterId: Number(chapter.value.id),
      chapterNumber: String(route.params.chapterId),
      activityHint: '用户正在阅读当前章节，可解释情节、表达、词义和阅读理解。',
    })
  }
  currentSectionIdx.value = 0
  try {
    const data = await vocabularyApi.list({ storyId: sId, chapterId: cId, pageSize: 20 })
    words.value = data?.list || []
  } catch (e) {
    words.value = []
  }
  if (words.value.length === 0) extractCoreVocabulary()
  // The published chapter already carries its reviewed insight. Do not make a
  // background RAG request on every page load: an unindexed chapter would turn
  // that optional enhancement into a visible 404 in browser developer tools.
}

const loadAiInsight = async () => {
  const storyId = Number(route.params.storyId)
  if (!localStorage.getItem('lexical_token') || !chapter.value?.id || aiInsightLoading.value) return
  aiInsightLoading.value = true
  aiInsightError.value = ''
  try {
    const insight = await aiApi.readingInsight(storyId, chapter.value.id)
    if (!insight?.insight) throw new Error('AI 未返回可展示的洞察')
    chapter.value.aiContextInsight = insight.insight
  } catch (e) {
    const message = e.message || 'AI 洞察暂时不可用'
    aiInsightError.value = message.includes('额度')
      ? '本次 AI 洞察额度已用完；仍可继续阅读，或升级后获得更多深度分析。'
      : `AI 洞察暂时不可用：${message}`
    console.warn('[Reading] AI insight unavailable:', message)
  } finally {
    aiInsightLoading.value = false
  }
}

onMounted(loadData)
onBeforeUnmount(() => stop())
watch(() => route.params.storyId, loadData)
watch(() => route.params.chapterId, loadData)

const goBack = () => router.push('/story-center')
const goToChapter = (ch) => router.push(`/reading/${route.params.storyId}/${ch.chapterNumber}`)
const goToListening = async () => {
  if (story.value?.id && chapter.value?.id) {
    const durationMinutes = Math.max(1, Math.round((Date.now() - learningStartedAt) / 60000))
    await learningApi.recordActivity({
      storyId: story.value.id,
      chapterId: chapter.value.id,
      activityType: 'reading',
      durationMinutes,
      completed: true,
    }).catch(error => console.warn('[Learning] 阅读进度保存失败', error))
  }
  router.push(`/listening/${route.params.storyId}/${route.params.chapterId}`)
}

const askReadingQuestion = async () => {
  const question = aiQuestion.value.trim()
  if (!question || aiAsking.value) return
  aiAsking.value = true
  aiError.value = ''
  aiAnswer.value = { answer: '', citations: [] }
  try {
    const result = await aiApi.askAssistantStream(
      question,
      storyId.value,
      chapter.value?.id || chapterIdNum.value,
      (delta) => { aiAnswer.value.answer += delta },
    )
    aiAnswer.value = { ...result, answer: aiAnswer.value.answer || result.answer || '' }
  } catch (e) {
    aiError.value = e.message || 'AI 问答暂时不可用'
  } finally {
    aiAsking.value = false
  }
}

const toggleSpeak = () => {
  if (isSpeaking.value) {
    stop()
    return
  }
  const text = chapter.value?.readingContentEn
  if (!text) return
  const utter = new SpeechSynthesisUtterance(text)
  utter.lang = 'en-US'
  utter.rate = rate.value
  utter.onstart = () => { isSpeaking.value = true }
  utter.onend = () => { isSpeaking.value = false }
  utter.onerror = () => { isSpeaking.value = false }
  speechSynthesis.cancel()
  speechSynthesis.speak(utter)
}

const playSentence = (sentence) => {
  speak(sentence, { rate: rate.value })
}

const cycleRate = () => {
  // 整数倍速切换: 1 → 2 → 3 → 1
  rate.value = rate.value >= 3 ? 1 : rate.value + 1
}

const tokenize = (text) => text.split(/(\s+)/)

// Click on a word in the reading content
const onWordClick = (e, word, pIdx, wIdx) => {
  const cleanWord = word.toLowerCase().replace(/[^a-z']/g, '')
  if (!cleanWord) return

  // Toggle: if same word instance clicked, close popup
  const key = `${pIdx}-${wIdx}`
  if (activeWordKey.value === key) {
    closeWordPopup()
    return
  }

  activeWord.value = cleanWord
  activeWordKey.value = key

  // Find vocabulary info from sidebar words list
  const vocabInfo = words.value.find(w => w.word.toLowerCase() === cleanWord)

  popupWord.value = cleanWord
  popupPhonetic.value = vocabInfo?.phonetic || ''
  popupPos.value = vocabInfo?.partOfSpeech || ''
  popupMeaningCn.value = vocabInfo?.meaningCn || ''
  popupMeaningEn.value = vocabInfo?.meaningEn || vocabInfo?.definition || ''
  popupExample.value = vocabInfo?.exampleSentence || ''
  popupLevel.value = vocabInfo?.cefrLevel || ''

  // Always center the popup for stable UX
  popupPosition.value = { x: window.innerWidth / 2, y: window.innerHeight / 2 }
  showWordPopup.value = true
  speak(word)
}

// Click on a word in the sidebar vocabulary list
const onSidebarWordClick = (w) => {
  activeWord.value = w.word.toLowerCase()
  activeWordKey.value = null

  popupWord.value = w.word
  popupPhonetic.value = w.phonetic || ''
  popupPos.value = w.partOfSpeech || ''
  popupMeaningCn.value = w.meaningCn || ''
  popupMeaningEn.value = w.meaningEn || w.definition || ''
  popupExample.value = w.exampleSentence || ''
  popupLevel.value = w.cefrLevel || ''

  // Center popup for sidebar click
  popupPosition.value = { x: window.innerWidth / 2, y: window.innerHeight / 2 }
  showWordPopup.value = true
}

const closeWordPopup = () => {
  showWordPopup.value = false
  activeWordKey.value = null
  activeWord.value = null
}

// Word added to notebook -> keep the learner in the reading flow.
const onWordAdded = (payload) => {
  console.log('[Reading] 单词已加入生词本:', payload?.word)
}
</script>

<style scoped>
.interactive-word {
  cursor: pointer;
  border-radius: 4px;
  padding: 2px 4px;
  margin: -2px -4px;
  transition: all 0.2s ease;
}
.interactive-word:hover {
  background-color: #dce1ff;
  color: #292440;
}
.interactive-word.active {
  background-color: #7d70e6;
  color: #fffbff;
}
.reading-canvas :deep(p) {
  line-height: 2.2;
  margin-bottom: 1.5rem;
}
.reading-canvas {
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
