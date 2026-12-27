<template>
  <AppLayout>
    <AiQuotaDialog :visible="showQuotaDialog" :message="quotaMessage" @close="showQuotaDialog = false" @upgrade="router.push('/membership')" />
    <div v-if="loading" class="flex items-center justify-center min-h-[60vh]">
      <div class="text-on-surface-variant">加载中...</div>
    </div>

    <div v-else-if="!chapter" class="p-8 text-center text-on-surface-variant">
      请先从故事中心选择一章节
    </div>

    <div v-else class="speaking-page">
      <!-- Header -->
      <header class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <button
            class="w-10 h-10 rounded-full flex items-center justify-center hover:bg-surface-container transition-colors"
            @click="goBack"
          >
            <span class="material-symbols-outlined">arrow_back</span>
          </button>
          <div>
            <h1 class="font-section-title text-section-title text-on-surface">{{ chapter.titleCn || chapter.title }}</h1>
          </div>
        </div>
        <div class="hidden md:flex items-center gap-2">
          <button
            class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant hover:bg-surface-variant hover:text-on-surface transition-colors flex items-center gap-1"
            @click="goToReading"
          >
            <span class="material-symbols-outlined text-[14px]">menu_book</span> 阅读
          </button>
          <button
            class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant hover:bg-surface-variant hover:text-on-surface transition-colors flex items-center gap-1"
            @click="goToListening"
          >
            <span class="material-symbols-outlined text-[14px]">headphones</span> 听力
          </button>
          <span class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant">{{ story?.level || 'B1' }}</span>
          <span class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant flex items-center gap-1">
            <span class="material-symbols-outlined text-[14px]">schedule</span> {{ story?.duration || 20 }}分钟
          </span>
        </div>
      </header>

      <!-- Progress Stepper -->
      <div class="flex items-center justify-center mb-6 overflow-x-auto pb-1">
        <ul class="flex items-center justify-center gap-2 md:gap-4">
          <li class="flex items-center gap-2 text-tertiary">
            <div class="w-6 h-6 rounded-full bg-tertiary text-on-tertiary flex items-center justify-center">
              <span class="material-symbols-outlined text-[14px]">check</span>
            </div>
            <span class="font-label text-label hidden md:block">阅读</span>
          </li>
          <li class="hidden md:block w-12 h-[1px] bg-outline-variant opacity-30"></li>
          <li class="flex items-center gap-2 text-tertiary">
            <div class="w-6 h-6 rounded-full bg-tertiary text-on-tertiary flex items-center justify-center">
              <span class="material-symbols-outlined text-[14px]">check</span>
            </div>
            <span class="font-label text-label hidden md:block">听力</span>
          </li>
          <li class="hidden md:block w-12 h-[1px] bg-outline-variant opacity-30"></li>
          <li class="flex items-center gap-2 text-primary font-bold">
            <div class="w-6 h-6 rounded-full bg-primary text-on-primary flex items-center justify-center font-caption text-[12px] font-semibold">3</div>
            <span class="font-label text-label font-semibold hidden md:block">口语</span>
          </li>
          <li class="hidden md:block w-12 h-[1px] bg-outline-variant opacity-30"></li>
          <li class="flex items-center gap-2 text-outline">
            <div class="w-6 h-6 rounded-full border border-outline-variant flex items-center justify-center font-caption text-[12px]">4</div>
            <span class="font-label text-label hidden md:block">写作</span>
          </li>
        </ul>
      </div>

      <!-- Chapter Nav Pills -->
      <div v-if="chapterList.length > 0" class="flex items-center gap-2 mb-6 overflow-x-auto pb-2">
        <button
          v-for="c in chapterList"
          :key="c.id"
          class="px-3 py-1.5 rounded-full text-sm whitespace-nowrap transition-colors"
          :class="c.id === chapter.id
            ? 'bg-primary text-on-primary'
            : 'bg-surface-container text-on-surface-variant hover:text-on-surface'"
          @click="goToChapter(c)"
        >
          Ch{{ c.chapterNumber }}
        </button>
      </div>

      <section class="mb-7 rounded-[24px] border border-[#e7e0f2] bg-[#faf8ff] p-4 md:p-6">
        <div class="mb-4 flex flex-wrap items-start justify-between gap-3">
          <div>
            <p class="text-xs font-bold uppercase tracking-[0.14em] text-primary">故事角色对话</p>
            <h2 class="mt-1 text-xl font-bold text-on-surface">和数字人练习真实沟通</h2>
            <p class="mt-1 text-sm text-on-surface-variant">可以先说中文，教练会告诉你英语怎么表达；评分基于 ASR 转写文本，不冒充音素发音评分。</p>
          </div>
          <span class="rounded-full bg-white px-3 py-1.5 text-xs font-semibold text-primary">{{ story?.level || story?.cefrLevel || 'B1' }} · {{ story?.titleCn || story?.title }}</span>
        </div>

        <div class="grid items-start gap-5 md:grid-cols-[250px_minmax(0,1fr)] lg:grid-cols-[290px_minmax(0,1fr)]">
          <DigitalHumanCoach
            title="数字人故事对话伙伴"
            subtitle="根据当前故事角色继续追问"
            start-label="开始故事对话"
            :narration="conversationNarration"
            :speak-key="conversationSpeakKey"
            compact
          />

          <div class="min-w-0 rounded-[20px] bg-white p-4 shadow-sm md:p-6">
            <div class="max-h-[310px] space-y-3 overflow-y-auto pr-1">
              <div class="rounded-2xl rounded-tl-sm bg-[#f3effb] px-4 py-3 text-sm leading-6 text-on-surface">
                <p class="mb-1 text-[10px] font-bold text-primary">数字人教练</p>
                <p>{{ conversationPrompt || '正在准备故事对话…' }}</p>
              </div>
              <template v-for="(turn, index) in conversationTurns" :key="index">
                <div class="ml-auto max-w-[88%] rounded-2xl rounded-tr-sm bg-primary px-4 py-3 text-sm leading-6 text-white">
                  <p class="mb-1 text-[10px] font-bold text-white/70">你</p>{{ turn.transcript }}
                </div>
                <div class="rounded-2xl rounded-tl-sm border border-[#ece6f4] px-4 py-3 text-sm leading-6">
                  <p class="text-[10px] font-bold text-primary">数字人教练 · 表达分 {{ turn.result.overallScore ?? 0 }}</p>
                  <p v-if="turn.result.englishSuggestion" class="mt-2 rounded-xl bg-[#f7f4fc] px-3 py-2 font-semibold text-on-surface">你可以这样用英语说：{{ turn.result.englishSuggestion }}</p>
                  <p v-if="turn.result.feedback" class="mt-2 text-on-surface-variant">{{ turn.result.feedback }}</p>
                  <p class="mt-2 font-semibold text-on-surface">{{ turn.result.reply }}</p>
                  <div class="mt-3 grid grid-cols-3 gap-2 text-center text-[11px]">
                    <div class="rounded-lg bg-surface-container p-2"><span class="block text-on-surface-variant">综合</span><strong>{{ turn.result.overallScore ?? 0 }}</strong></div>
                    <div class="rounded-lg bg-surface-container p-2"><span class="block text-on-surface-variant">语境</span><strong>{{ turn.result.relevanceScore ?? 0 }}</strong></div>
                    <div class="rounded-lg bg-surface-container p-2"><span class="block text-on-surface-variant">表达</span><strong>{{ turn.result.languageScore ?? 0 }}</strong></div>
                  </div>
                </div>
              </template>
            </div>

            <div class="mt-4 flex items-end gap-2 rounded-2xl border border-outline-variant bg-[#fcfbfe] p-2 focus-within:border-primary">
              <textarea v-model.trim="conversationDraft" rows="2" maxlength="600" class="min-h-[44px] min-w-0 flex-1 resize-none bg-transparent px-2 py-1 text-sm leading-6 outline-none" :placeholder="conversationListening ? '正在听你说…' : '可以用中文或英文回答故事角色…'" />
              <button type="button" class="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-white text-primary shadow-sm disabled:opacity-40" :disabled="conversationEvaluating || !isSttSupported" :aria-label="conversationListening ? '停止录音' : '语音回答'" @click="toggleConversationRecording">
                <span class="material-symbols-outlined">{{ conversationListening ? 'stop_circle' : 'mic' }}</span>
              </button>
              <button type="button" class="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-primary text-white disabled:opacity-40" :disabled="conversationEvaluating || !conversationDraft" aria-label="发送故事回答" @click="submitConversation(conversationDraft)">
                <span class="material-symbols-outlined">{{ conversationEvaluating ? 'hourglass_top' : 'arrow_upward' }}</span>
              </button>
            </div>
            <p v-if="conversationError" class="mt-2 text-xs text-error">{{ conversationError }}</p>
          </div>
        </div>
      </section>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-24">
        <!-- 左：原文 -->
        <section class="bg-surface-container-lowest rounded-[20px] p-6 md:p-8 shadow-sm border border-outline-variant/30">
          <h3 class="font-section-title text-section-title text-on-surface mb-4">跟读原文</h3>
          <div class="flex flex-col gap-2">
            <p
              v-for="(s, idx) in sentences"
              :key="idx"
              class="text-[17px] leading-[1.8] cursor-pointer transition-all duration-300 rounded-lg px-3 py-2 -ml-3"
              :class="currentIdx === idx
                ? 'bg-primary text-on-primary font-medium shadow-sm'
                : 'text-on-surface hover:bg-surface-container-high'"
              @click="playOne(idx)"
            >
              {{ s }}
            </p>
          </div>
        </section>

        <!-- 右：录音 + 评估 -->
        <section class="space-y-4">
          <!-- 主录音卡片 -->
          <div class="bg-surface-container-lowest rounded-[20px] p-6 md:p-8 shadow-sm border border-outline-variant/30">
            <div class="flex flex-col items-center gap-5">
              <!-- 动画圆环 -->
              <div class="relative w-24 h-24 flex items-center justify-center">
                <div class="absolute inset-0 rounded-full border-4 border-surface-variant"></div>
                <div
                  class="absolute inset-0 rounded-full border-4 border-primary transition-all duration-300"
                  :class="isListening ? 'animate-pulse' : ''"
                  :style="{ clipPath: isListening ? 'circle(50%)' : 'polygon(0 0, 50% 0, 50% 50%, 0 50%)' }"
                ></div>
                <div class="w-20 h-20 rounded-full bg-primary/10 flex items-center justify-center z-10">
                  <span class="material-symbols-outlined text-4xl text-primary" :class="{ 'animate-pulse': isListening }">record_voice_over</span>
                </div>
              </div>

              <button
                type="button"
                class="w-16 h-16 rounded-full flex items-center justify-center shadow-lg transition-all hover:shadow-xl"
                :class="isListening
                  ? 'bg-error text-on-error animate-pulse'
                  : 'bg-primary text-on-primary hover:opacity-90'"
                @click="toggleRecording"
              >
                <span class="material-symbols-outlined text-3xl">
                  {{ isListening ? 'stop' : 'mic' }}
                </span>
              </button>

              <div class="text-center">
                <p class="font-label text-label text-on-surface-variant">
                  {{ isListening ? '正在聆听... 请朗读上方高亮句子' : '点击麦克风开始录音' }}
                </p>
              </div>

              <p v-if="!isSttSupported" class="text-sm text-error text-center">
                ⚠️ 当前浏览器不支持语音识别，请使用 Chrome 或 Edge
              </p>
              <p v-else class="text-xs text-on-surface-variant text-center max-w-xs">
                💡 点击麦克风 → 允许权限 → 朗读 → 自动评分<br/>
                识别完成后会自动给出准确度评分
              </p>
            </div>
          </div>

          <!-- 错误提示 -->
          <div v-if="errorMsg" class="bg-surface-container-lowest rounded-[20px] p-4 border border-error/30 shadow-sm">
            <div class="flex items-start gap-3">
              <span class="material-symbols-outlined text-error">error</span>
              <div class="flex-1">
                <p class="font-label text-label text-error">识别失败</p>
                <p class="font-caption text-caption text-on-surface-variant mt-1">{{ errorMsg }}</p>
              </div>
              <button @click="errorMsg = ''" class="text-on-surface-variant hover:text-on-surface">
                <span class="material-symbols-outlined text-[18px]">close</span>
              </button>
            </div>
          </div>

          <!-- 录音内容 -->
          <div v-if="transcript" class="bg-surface-container-lowest rounded-[20px] p-6 shadow-sm border border-outline-variant/30">
            <p class="font-label text-label text-on-surface-variant mb-2">你说的话：</p>
            <p class="font-body text-body text-on-surface">{{ transcript }}</p>
          </div>

          <!-- 评测加载中 -->
          <div v-if="isEvaluating" class="bg-surface-container-lowest rounded-[20px] p-6 shadow-sm border border-outline-variant/30">
            <div class="flex flex-col items-center gap-3 py-4">
              <div class="w-8 h-8 border-2 border-primary border-t-transparent rounded-full animate-spin"></div>
              <p class="font-body text-body text-on-surface-variant">AI 评测中...</p>
            </div>
          </div>

          <!-- 评测结果 -->
          <div v-if="lastResult && !isEvaluating" class="bg-surface-container-lowest rounded-[20px] p-6 shadow-sm border border-outline-variant/30">
            <div class="flex items-center justify-between mb-4">
              <div>
                <h4 class="font-section-title text-section-title text-on-surface">本句评测</h4>
                <p class="mt-1 text-xs text-on-surface-variant">基础评测已完成</p>
              </div>
              <div class="flex items-center gap-3">
                <span class="font-h2 text-h2 text-primary font-bold">{{ lastResult.accuracy || 0 }}%</span>
                <button v-if="currentIdx < sentences.length - 1" type="button" class="h-10 w-10 rounded-full border border-primary/20 bg-primary/5 text-primary transition-all hover:bg-primary hover:text-on-primary active:scale-95" title="下一句" aria-label="下一句" @click="nextSentence">
                  <span class="material-symbols-outlined text-[20px]">arrow_forward</span>
                </button>
              </div>
            </div>
            <div class="w-full h-2 bg-surface-variant rounded-full overflow-hidden mb-4">
              <div class="h-full bg-primary rounded-full transition-all duration-500" :style="{ width: (lastResult.accuracy || 0) + '%' }"></div>
            </div>
            <p class="font-caption text-caption text-on-surface-variant mb-2">
              等级: <span class="font-bold text-primary">{{ lastResult.level || '初级' }}</span>
            </p>
            <p class="font-body text-body text-on-surface mb-3 whitespace-pre-line">{{ lastResult.recommendation || '继续练习，注意语速和发音。' }}</p>
            <div class="mb-4 grid grid-cols-2 gap-2 text-xs">
              <div class="rounded-lg bg-surface-container p-3"><span class="block text-on-surface-variant">文本完整度</span><strong class="mt-1 block text-on-surface">{{ lastResult.dimensions?.completeness ?? lastResult.accuracy ?? 0 }}%</strong></div>
              <div class="rounded-lg bg-surface-container p-3"><span class="block text-on-surface-variant">识别结果</span><strong class="mt-1 block text-on-surface">{{ transcript ? '已生成' : '待重试' }}</strong></div>
            </div>
            <div v-if="lastResult.missingWords?.length || lastResult.extraWords?.length" class="mb-4 rounded-xl bg-surface-container-low p-3 text-xs text-on-surface-variant"><p v-if="lastResult.missingWords?.length">漏读：{{ lastResult.missingWords.join('、') }}</p><p v-if="lastResult.extraWords?.length" class="mt-1">多读：{{ lastResult.extraWords.join('、') }}</p></div>
            <div class="rounded-xl border border-primary/15 bg-primary/5 p-4">
              <div class="flex items-center justify-between gap-3">
                <div class="flex items-center gap-2 text-primary"><span class="material-symbols-outlined text-[18px]">auto_awesome</span><p class="text-sm font-semibold">AI 跟读建议</p></div>
                <button v-if="!aiFeedback && !feedbackLoading" type="button" class="h-9 rounded-full bg-primary px-4 text-xs font-semibold text-on-primary shadow-sm transition-all hover:shadow-md active:scale-95" @click="requestAiFeedback">获取建议</button>
                <span v-else-if="feedbackLoading" class="inline-flex items-center gap-1 text-xs text-primary"><span class="material-symbols-outlined animate-spin text-[15px]">progress_activity</span>生成中</span>
              </div>
              <p v-if="aiFeedback" class="mt-3 whitespace-pre-line text-sm leading-6 text-on-surface">{{ aiFeedback }}</p>
              <p v-if="feedbackError" class="mt-3 text-xs text-error">{{ feedbackError }}</p>
            </div>
            <p v-if="currentIdx >= sentences.length - 1" class="text-center font-label text-label text-tertiary mt-3">🎉 已完成本章所有句子！</p>
          </div>
        </section>
      </div>

      <!-- Fixed Footer -->
      <footer class="fixed bottom-0 left-0 w-full bg-surface-container-lowest border-t border-outline-variant shadow-[0_-4px_20px_rgba(0,0,0,0.05)] py-4 px-4 md:px-8 z-50">
        <div class="max-w-content_max_width mx-auto flex flex-col sm:flex-row justify-between items-center gap-4">
          <div class="flex-grow w-full max-w-md flex flex-col gap-2">
            <div class="flex justify-between items-end">
              <span class="font-label text-label text-on-surface-variant">完成进度</span>
              <span class="font-label text-label text-primary font-bold">{{ Math.round(((currentIdx + 1) / sentences.length) * 100) }}%</span>
            </div>
            <div class="w-full h-2 bg-surface-container-highest rounded-full overflow-hidden">
              <div class="h-full bg-primary rounded-full transition-all" :style="{ width: ((currentIdx + 1) / sentences.length * 100) + '%' }"></div>
            </div>
          </div>
          <button
            @click="goToWriting"
            class="w-full sm:w-auto h-12 bg-primary text-on-primary font-label text-label px-8 rounded-xl flex items-center justify-center gap-2 hover:bg-on-primary-fixed-variant transition-colors shadow-sm"
          >
            继续前往写作
            <span class="material-symbols-outlined">arrow_forward</span>
          </button>
        </div>
      </footer>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useContent } from '@/composables/useContent'
import { speech as speechApi, learning as learningApi } from '@/api'
import { useTts } from '@/composables/useSpeech'
import AppLayout from '@/components/layout/AppLayout.vue'
import AiQuotaDialog from '@/components/AiQuotaDialog.vue'
import DigitalHumanCoach from '@/components/DigitalHumanCoach.vue'
import { publishAssistantContext } from '@/utils/assistantContext'
import { buildStoryConversationOpening, hasHanCharacters } from '@/integrations/digital-human/learningNarration.js'

const route = useRoute()
const router = useRouter()
let learningStartedAt = Date.now()
const { chapter, story, chapterList, loading, fetchChapter, fetchStory } = useContent()
const browserTts = useTts()

const isListening = ref(false)
const transcript = ref('')
const lastResult = ref(null)
const currentIdx = ref(0)
const errorMsg = ref('')
const isPlaying = ref(false)
const isEvaluating = ref(false)
const feedbackLoading = ref(false)
const aiFeedback = ref('')
const feedbackError = ref('')
const showQuotaDialog = ref(false)
const quotaMessage = ref('')
const conversationPrompt = ref('')
const conversationNarration = ref('')
const conversationSpeakKey = ref(0)
const conversationDraft = ref('')
const conversationTurns = ref([])
const conversationListening = ref(false)
const conversationEvaluating = ref(false)
const conversationError = ref('')

let mediaRecorder = null
let mediaStream = null
let recordedChunks = []
let audioPlayer = null
let activitySaving = false
let lastActivityKey = ''
let conversationRecorder = null
let conversationStream = null
let conversationChunks = []
let conversationTimer = 0
const isSttSupported = typeof window !== 'undefined' &&
  Boolean(window.MediaRecorder && navigator.mediaDevices?.getUserMedia)

const sentences = computed(() => {
  const text = chapter.value?.readingContentEn || ''
  return text.split(/(?<=[.!?])\s+/).filter(s => s.trim())
})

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

const loadData = async () => {
  const storyId = Number(route.params.storyId)
  const chapterId = Number(route.params.chapterId)
  if (!storyId || !chapterId) return
  await fetchStory(storyId)
  await fetchChapter(storyId, chapterId)
  conversationTurns.value = []
  conversationPrompt.value = buildStoryConversationOpening({
    storyTitle: story.value?.titleEn || story.value?.title || story.value?.titleCn,
    chapterTitle: chapter.value?.titleEn || chapter.value?.title || chapter.value?.titleCn,
    storyContext: chapter.value?.readingContentEn || chapter.value?.summary || '',
  })
  conversationNarration.value = conversationPrompt.value
  conversationSpeakKey.value += 1
  if (chapter.value?.id) publishAssistantContext({
    mode: 'speaking', storyId, chapterId: Number(chapter.value.id), chapterNumber: String(route.params.chapterId),
    activityHint: '用户正在口语朗读训练，可解释当前练习句子，并提醒评分基于 ASR 转写匹配而非音素评测。',
  })
}

onMounted(() => {
  loadData()
})

onBeforeUnmount(() => {
  if (mediaRecorder?.state === 'recording') {
    try { mediaRecorder.stop() } catch {}
  }
  if (mediaStream) {
    mediaStream.getTracks().forEach(track => track.stop())
    mediaStream = null
  }
  if (audioPlayer) {
    audioPlayer.pause()
    audioPlayer = null
  }
  if (browserTts.isSpeaking.value) {
    browserTts.stop()
  }
  clearTimeout(conversationTimer)
  if (conversationRecorder?.state === 'recording') {
    try { conversationRecorder.stop() } catch {}
  }
  conversationStream?.getTracks().forEach(track => track.stop())
  conversationStream = null
})

watch(() => route.params.chapterId, loadData)
watch(() => route.params.storyId, loadData)

const goBack = () => router.push('/story-center')
const goToChapter = (ch) => router.push(`/speaking/${route.params.storyId}/${ch.chapterNumber}`)
const goToReading = () => router.push(`/reading/${route.params.storyId}/${route.params.chapterId}`)
const goToListening = () => router.push(`/listening/${route.params.storyId}/${route.params.chapterId}`)
const goToWriting = () => router.push(`/writing/${route.params.storyId}/${route.params.chapterId}`)

/** Browser-native reading is immediate, free, and never consumes AI quota. */
const playOne = (idx) => {
  if (idx < 0 || idx >= sentences.value.length) return
  currentIdx.value = idx
  if (audioPlayer) {
    audioPlayer.pause()
    audioPlayer = null
  }
  isPlaying.value = true
  errorMsg.value = ''
  const text = sentences.value[idx]
  if (!browserTts.isSupported) {
    errorMsg.value = '当前浏览器不支持朗读，请使用最新版 Chrome、Edge 或 Safari。'
    isPlaying.value = false
    return
  }
  browserTts.speak(text, { rate: 1.0 })
  isPlaying.value = false
}

const stopRecording = () => {
  if (mediaRecorder?.state === 'recording') mediaRecorder.stop()
}

const stopConversationRecording = () => {
  clearTimeout(conversationTimer)
  conversationTimer = 0
  if (conversationRecorder?.state === 'recording') conversationRecorder.stop()
}

const toggleConversationRecording = async () => {
  if (!isSttSupported) {
    conversationError.value = '当前浏览器不支持录音，请使用最新版 Chrome、Edge 或 Safari。'
    return
  }
  if (conversationListening.value) {
    stopConversationRecording()
    return
  }
  conversationError.value = ''
  try {
    conversationStream = await navigator.mediaDevices.getUserMedia({ audio: true })
    conversationChunks = []
    const preferredType = MediaRecorder.isTypeSupported('audio/webm;codecs=opus') ? 'audio/webm;codecs=opus' : ''
    conversationRecorder = preferredType
      ? new MediaRecorder(conversationStream, { mimeType: preferredType })
      : new MediaRecorder(conversationStream)
    conversationRecorder.ondataavailable = event => { if (event.data?.size) conversationChunks.push(event.data) }
    conversationRecorder.onerror = () => { conversationError.value = '故事对话录音失败，请重试。' }
    conversationRecorder.onstop = async () => {
      conversationListening.value = false
      conversationStream?.getTracks().forEach(track => track.stop())
      conversationStream = null
      if (!conversationChunks.length) {
        conversationError.value = '没有录到有效语音，请再试一次。'
        return
      }
      conversationEvaluating.value = true
      try {
        const audio = new Blob(conversationChunks, { type: conversationRecorder?.mimeType || 'audio/webm' })
        const recognized = await speechApi.sttRecognize(audio, '', 'auto')
        const spoken = String(recognized?.transcript || '').trim()
        if (!spoken) throw new Error('没有识别到有效内容')
        conversationDraft.value = spoken
        conversationEvaluating.value = false
        await submitConversation(spoken)
      } catch (error) {
        conversationError.value = error.message || '语音识别暂时不可用，请输入文字回答。'
      } finally {
        conversationEvaluating.value = false
      }
    }
    conversationRecorder.start()
    conversationListening.value = true
    conversationTimer = window.setTimeout(stopConversationRecording, 45000)
  } catch (error) {
    conversationListening.value = false
    conversationError.value = error.name === 'NotAllowedError'
      ? '麦克风权限被拒绝，请在浏览器地址栏允许麦克风。'
      : `无法开始录音：${error.message}`
  }
}

const submitConversation = async (rawTranscript) => {
  const spoken = String(rawTranscript || '').trim()
  if (!spoken || conversationEvaluating.value) return
  conversationEvaluating.value = true
  conversationError.value = ''
  try {
    const result = await speechApi.conversationEvaluate({
      storyId: Number(story.value?.id || route.params.storyId),
      chapterId: Number(chapter.value?.id || route.params.chapterId),
      storyTitle: story.value?.titleEn || story.value?.title || story.value?.titleCn || '',
      chapterTitle: chapter.value?.titleEn || chapter.value?.title || chapter.value?.titleCn || '',
      storyContext: chapter.value?.readingContentEn || chapter.value?.summary || '',
      prompt: conversationPrompt.value,
      transcript: spoken,
      cefrLevel: story.value?.level || story.value?.cefrLevel || 'B1',
    })
    conversationTurns.value.push({ transcript: spoken, result })
    conversationDraft.value = ''
    conversationPrompt.value = result?.reply || conversationPrompt.value
    const coaching = []
    if ((hasHanCharacters(spoken) || result?.detectedLanguage === 'zh' || result?.detectedLanguage === 'mixed') && result?.englishSuggestion) {
      coaching.push(`你可以这样用英语说：${result.englishSuggestion}`)
    }
    if (result?.feedback) coaching.push(result.feedback)
    if (result?.reply) coaching.push(result.reply)
    conversationNarration.value = coaching.join(' ')
    conversationSpeakKey.value += 1
  } catch (error) {
    if (error.status === 429 || String(error.message || '').includes('试用已用完') || String(error.message || '').includes('额度已用完')) {
      quotaMessage.value = '故事口语对话的 AI 评测次数已用完。你仍可以继续使用基础跟读，升级会员可增加对话次数。'
      showQuotaDialog.value = true
    } else {
      conversationError.value = error.message || '故事对话评测暂时不可用，请稍后重试。'
    }
  } finally {
    conversationEvaluating.value = false
  }
}

const toggleRecording = async () => {
  if (!isSttSupported) {
    errorMsg.value = '当前浏览器不支持录音，请使用最新版 Chrome、Edge 或 Safari'
    return
  }
  if (isListening.value) {
    stopRecording()
    return
  }
  errorMsg.value = ''
  transcript.value = ''
  lastResult.value = null
  aiFeedback.value = ''
  feedbackLoading.value = false
  feedbackError.value = ''

  try {
    mediaStream = await navigator.mediaDevices.getUserMedia({ audio: true })
    recordedChunks = []
    const preferredType = MediaRecorder.isTypeSupported('audio/webm;codecs=opus')
      ? 'audio/webm;codecs=opus'
      : ''
    mediaRecorder = preferredType
      ? new MediaRecorder(mediaStream, { mimeType: preferredType })
      : new MediaRecorder(mediaStream)
    mediaRecorder.ondataavailable = event => {
      if (event.data.size > 0) recordedChunks.push(event.data)
    }
    mediaRecorder.onerror = event => {
      errorMsg.value = `录音失败：${event.error?.message || '未知错误'}`
      isListening.value = false
    }
    mediaRecorder.onstop = async () => {
      isListening.value = false
      mediaStream?.getTracks().forEach(track => track.stop())
      mediaStream = null
      if (recordedChunks.length === 0) {
        errorMsg.value = '未录制到有效语音，请重试'
        return
      }
      isEvaluating.value = true
      try {
        const mimeType = mediaRecorder.mimeType || 'audio/webm'
        const audio = new Blob(recordedChunks, { type: mimeType })
        const reference = sentences.value[currentIdx.value] || sentences.value[0] || ''
        const data = await speechApi.sttRecognize(audio, reference, 'en')
        transcript.value = data.transcript || ''
        lastResult.value = data
        const score = Number(data.accuracy)
        const activityKey = `${chapter.value?.id || ''}:${currentIdx.value}`
        if (story.value?.id && chapter.value?.id && Number.isFinite(score)
          && !activitySaving && activityKey !== lastActivityKey) {
          activitySaving = true
          const durationMinutes = Math.max(1, Math.round((Date.now() - learningStartedAt) / 60000))
          try {
            await learningApi.recordActivity({
              storyId: story.value.id,
              chapterId: chapter.value.id,
              activityType: 'speaking',
              durationMinutes,
              score: Math.round(score),
              completed: currentIdx.value >= sentences.value.length - 1,
            })
            lastActivityKey = activityKey
            learningStartedAt = Date.now()
          } catch (error) {
            console.warn('[Learning] 口语进度保存失败', error.message)
          } finally {
            activitySaving = false
          }
        }
      } catch (error) {
        errorMsg.value = `AI 语音评测失败：${error.message}`
      } finally {
        isEvaluating.value = false
      }
    }
    mediaRecorder.start()
    isListening.value = true
  } catch (err) {
    console.error('[Speaking] 无法启动录音:', err)
    isListening.value = false
    errorMsg.value = err.name === 'NotAllowedError'
      ? '麦克风权限被拒绝，请在浏览器地址栏的网站权限中允许麦克风'
      : `无法启动录音：${err.message}`
  }
}

const requestAiFeedback = async () => {
  if (!lastResult.value || feedbackLoading.value) return
  const reference = sentences.value[currentIdx.value] || sentences.value[0] || ''
  feedbackLoading.value = true
  feedbackError.value = ''
  aiFeedback.value = ''
  try {
    const result = await speechApi.feedbackStream({
      reference,
      transcript: transcript.value || '',
      transcriptMatch: lastResult.value.accuracy || 0,
      missingWords: lastResult.value.missingWords || [],
      extraWords: lastResult.value.extraWords || [],
    }, (chunk) => { aiFeedback.value += chunk })
    if (result?.summary && !aiFeedback.value) aiFeedback.value = result.summary
  } catch (error) {
    if (error.status === 429 || String(error.message || '').includes('试用已用完') || String(error.message || '').includes('额度已用完')) {
      quotaMessage.value = '口语 AI 跟读建议的试用次数已用完。你仍可以继续使用基础评测，升级会员可获得更多深度反馈。'
      showQuotaDialog.value = true
    } else {
      feedbackError.value = error.message || '暂时无法生成建议，请稍后重试'
    }
  } finally {
    feedbackLoading.value = false
  }
}

const nextSentence = () => {
  if (currentIdx.value < sentences.value.length - 1) {
    currentIdx.value++
    transcript.value = ''
    lastResult.value = null
    aiFeedback.value = ''
    feedbackError.value = ''
  } else {
    errorMsg.value = '已读完所有句子！'
  }
}
</script>

<style scoped>
.speaking-page {
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
