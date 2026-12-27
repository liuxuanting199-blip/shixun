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
      请先选择一章节
    </div>

    <div v-else class="listening-page">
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
          <span class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant">{{ story?.level || 'B1' }}</span>
          <span class="px-3 py-1 bg-surface-container rounded-full font-label text-label text-on-surface-variant flex items-center gap-1">
            <span class="material-symbols-outlined text-[14px]">schedule</span> {{ story?.duration || 30 }}分钟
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
          <li class="flex items-center gap-2 text-primary font-bold">
            <div class="w-6 h-6 rounded-full bg-primary text-on-primary flex items-center justify-center font-caption text-[12px] font-semibold">2</div>
            <span class="font-label text-label font-semibold hidden md:block">听力</span>
          </li>
          <li class="hidden md:block w-12 h-[1px] bg-outline-variant opacity-30"></li>
          <li class="flex items-center gap-2 text-outline">
            <div class="w-6 h-6 rounded-full border border-outline-variant flex items-center justify-center font-caption text-[12px]">3</div>
            <span class="font-label text-label hidden md:block">口语</span>
          </li>
          <li class="hidden md:block w-12 h-[1px] bg-outline-variant opacity-30"></li>
          <li class="flex items-center gap-2 text-outline">
            <div class="w-6 h-6 rounded-full border border-outline-variant flex items-center justify-center font-caption text-[12px]">4</div>
            <span class="font-label text-label hidden md:block">写作</span>
          </li>
        </ul>
      </div>

      <!-- Main Grid: 8 cols content + 4 cols sidebar -->
      <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 mb-6">
        <div class="lg:col-span-8 flex flex-col gap-4">
          <!-- Listening modes: compact segmented control rather than edge-aligned tabs. -->
          <div class="flex justify-center">
            <div class="inline-flex max-w-full overflow-x-auto rounded-xl border border-outline-variant bg-surface-container-low p-1">
              <button v-for="tab in listeningTabs" :key="tab.id" class="whitespace-nowrap rounded-lg px-3 py-2 text-[12px] font-medium transition-colors sm:px-4" :class="activeTab === tab.id ? 'bg-surface-container-lowest text-primary shadow-sm' : 'text-on-surface-variant hover:text-on-surface'" @click="setTab(tab.id)">{{ tab.label }}</button>
            </div>
          </div>

          <!-- Chapter Nav Pills -->
          <div v-if="chapterList.length > 0" class="flex items-center gap-2 overflow-x-auto pb-1">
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

          <!-- Player Card -->
          <div class="bg-surface-container-lowest border border-outline-variant rounded-[20px] p-6 md:p-8 shadow-sm relative overflow-hidden">
            <div class="flex justify-between items-start mb-4">
              <div>
                <span class="font-label text-label text-primary uppercase tracking-widest mb-1 block">场景 {{ chapter.chapterNumber || '01' }}</span>
                <h2 class="font-h2 text-h2 text-on-surface">{{ chapter.titleCn || chapter.title }}</h2>
              </div>
            </div>

            <!-- Waveform -->
            <div class="flex items-end justify-center gap-[3px] h-20 w-full px-4" id="waveform-container">
              <div
                v-for="i in 60"
                :key="i"
                class="waveform-bar transition-all duration-150"
                :class="waveformActiveIndex >= i ? 'bg-primary' : 'bg-outline-variant'"
                :style="{ height: getWaveformHeight(i) + 'px' }"
              ></div>
            </div>

            <!-- Time + Controls -->
            <div class="flex items-center justify-between mt-3">
              <span class="font-caption text-caption text-on-surface-variant">{{ formatTime(currentTime) }}</span>
              <div class="flex items-center gap-3">
                <button class="text-on-surface-variant hover:text-primary transition-colors" @click="skip(-10)">
                  <span class="material-symbols-outlined text-[28px]" style="font-variation-settings: 'wght' 300;">replay_10</span>
                </button>
                <button
                  class="w-14 h-14 rounded-full flex items-center justify-center shadow-md transition-all hover:shadow-lg"
                  :class="isPlaying ? 'bg-primary text-on-primary' : 'bg-surface-container text-on-surface-variant'"
                  @click="togglePlay"
                >
                  <span class="material-symbols-outlined text-[32px]">
                    {{ isPlaying ? (isPaused ? 'play_arrow' : 'pause') : 'play_arrow' }}
                  </span>
                </button>
                <button class="text-on-surface-variant hover:text-primary transition-colors" @click="skip(10)">
                  <span class="material-symbols-outlined text-[28px]" style="font-variation-settings: 'wght' 300;">forward_10</span>
                </button>
              </div>
              <button
                class="font-label text-label border border-outline-variant rounded-full px-3 py-1 hover:border-primary hover:text-primary transition-colors flex items-center gap-1 bg-surface-container-lowest"
                @click="cycleRate"
              >
                {{ Math.round(rate) }}x
              </button>
            </div>

          </div>

          <section class="bg-surface-container-lowest border border-outline-variant rounded-[20px] p-6 md:p-8 shadow-sm">
            <template v-if="activeTab === 'blind'">
              <div class="mx-auto max-w-lg py-4 text-center"><span class="material-symbols-outlined text-[34px] text-primary">headphones</span><h3 class="mt-3 font-section-title text-section-title text-on-surface">先听，再验证理解</h3><p class="mx-auto mt-2 max-w-sm text-[13px] leading-6 text-on-surface-variant">播放本章音频，尝试捕捉场景、人物与关键词；完成后再按需揭示原文。</p><div class="mt-6 rounded-2xl bg-surface-container-low p-5 text-left"><p class="text-[11px] font-semibold tracking-[.12em] text-primary">BLIND LISTENING</p><p class="mt-2 text-[13px] text-on-surface-variant">{{ blindRevealed ? '已显示提示，可继续切到原文核对细节。' : '原文暂时隐藏，专注聆听。' }}</p><button class="mt-4 rounded-lg border border-primary/25 px-3 py-2 text-[12px] font-medium text-primary hover:bg-primary/5" @click="blindRevealed = !blindRevealed">{{ blindRevealed ? '再次隐藏提示' : '揭示第一句提示' }}</button><p v-if="blindRevealed" class="mt-4 rounded-xl bg-white px-4 py-3 text-[14px] leading-7 text-on-surface">{{ sentences[0] || '本章暂无可播放的英文内容。' }}</p></div></div>
            </template>
            <template v-else-if="activeTab === 'intensive'">
              <div class="flex items-start justify-between gap-4"><div><h3 class="font-section-title text-section-title text-on-surface">逐句精听</h3><p class="mt-1 text-[13px] text-on-surface-variant">点击任意句子循环播放；当前句会同步高亮。</p></div><span class="rounded-full bg-primary-fixed px-2.5 py-1 text-[11px] font-medium text-primary">{{ sentences.length }} 句</span></div><div class="mt-5 space-y-2"><button v-for="(sentence,idx) in sentences" :key="idx" class="flex w-full items-start gap-3 rounded-xl p-3 text-left transition-colors" :class="currentSentenceIdx === idx ? 'bg-primary text-on-primary shadow-sm' : 'bg-surface-container-low hover:bg-surface-container'" @click="playOne(idx)"><span class="mt-0.5 text-[11px] opacity-70">{{ String(idx + 1).padStart(2, '0') }}</span><span class="flex-1 text-[13px] leading-6">{{ sentence }}</span><span class="material-symbols-outlined text-[18px]">replay</span></button></div>
            </template>
            <template v-else-if="activeTab === 'shadowing'">
              <div class="mx-auto max-w-xl text-center"><span class="material-symbols-outlined text-[34px] text-primary">record_voice_over</span><h3 class="mt-3 font-section-title text-section-title text-on-surface">跟读准备</h3><p class="mt-2 text-[13px] leading-6 text-on-surface-variant">先播放当前句，模仿重音和停顿；准备好后进入口语工作室录音并获得 AI 反馈。</p><p class="mt-5 rounded-xl bg-surface-container-low px-4 py-4 text-left text-[14px] leading-7 text-on-surface">{{ shadowSentence }}</p><div class="mt-5 flex flex-wrap justify-center gap-2"><button class="rounded-lg border border-outline-variant px-4 py-2 text-[12px] font-medium hover:bg-surface-container-low" @click="playOne(shadowIndex)">播放本句</button><button class="rounded-lg bg-primary px-4 py-2 text-[12px] font-medium text-on-primary hover:bg-primary-fixed-variant" @click="goToSpeaking">开始录音跟读</button></div></div>
            </template>
            <template v-else>
              <h3 class="font-section-title text-section-title text-on-surface mb-4">听力原文</h3><div class="flex max-h-[360px] flex-col gap-3 overflow-y-auto text-on-surface font-body text-body leading-relaxed"><p v-for="(sentence, idx) in sentences" :key="idx" class="cursor-pointer rounded px-1 transition-colors duration-300" :class="currentSentenceIdx === idx ? 'bg-primary text-on-primary rounded-[4px] px-3 py-2 font-medium shadow-sm' : 'text-on-surface-variant hover:bg-surface-container-high'" @click="playOne(idx)">{{ sentence }}</p></div>
            </template>
          </section>
        </div>

        <!-- Right Sidebar (4 cols) -->
        <div class="lg:col-span-4 flex flex-col gap-4">
          <!-- AI 听力教练 -->
          <div class="bg-secondary text-on-secondary rounded-[20px] p-6 shadow-sm relative overflow-hidden">
            <div class="absolute inset-0 opacity-10 bg-[radial-gradient(circle_at_top_right,_var(--tw-gradient-stops))] from-white via-transparent to-transparent"></div>
            <div class="flex items-center gap-3 mb-4 relative z-10">
              <span class="material-symbols-outlined text-[20px]">psychology</span>
              <h3 class="font-section-title text-section-title">AI 听力教练</h3>
            </div>
            <p class="font-body text-[15px] leading-relaxed relative z-10 opacity-90">
              请注意 <strong class="font-semibold text-white bg-white/20 px-1 rounded">连读</strong> 和 <strong class="font-semibold text-white bg-white/20 px-1 rounded">弱读</strong> 现象。在快速英语口语中，助动词和介词常常被弱化甚至省略。注意句子的重音模式可以帮助你更好地区分词边界。
            </p>
            <button class="mt-5 w-full bg-white/10 hover:bg-white/20 border border-white/20 transition-colors py-2 rounded-xl font-label text-label flex items-center justify-center gap-2 relative z-10" @click="goToSpeaking">
              <span class="material-symbols-outlined text-[16px]">record_voice_over</span> 发音练习
            </button>
          </div>

          <!-- 常用表达 -->
          <div class="bg-surface-container-lowest border border-outline-variant rounded-[20px] shadow-sm flex flex-col overflow-hidden">
            <div class="p-5 border-b border-surface-variant bg-surface-container-lowest flex justify-between items-center">
              <h3 class="font-section-title text-section-title text-on-surface">常用表达</h3>
              <span class="material-symbols-outlined text-outline text-[20px]">translate</span>
            </div>
            <div class="flex flex-col">
              <div
                v-for="(expr, idx) in commonExpressions"
                :key="idx"
                class="p-4 border-b border-surface-variant hover:bg-surface transition-colors group flex items-start justify-between gap-4 cursor-pointer"
                :class="{ 'border-b-0': idx === commonExpressions.length - 1 }"
              >
                <div>
                  <p class="font-body text-[15px] font-medium text-on-surface">{{ expr.en }}</p>
                  <p class="font-caption text-caption text-on-surface-variant mt-1">{{ expr.cn }}</p>
                </div>
                <button
                  class="text-outline group-hover:text-primary transition-colors p-2 bg-surface-container rounded-full flex-shrink-0"
                  @click.stop="speak(expr.en)"
                >
                  <span class="material-symbols-outlined text-[18px]">volume_up</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Fixed Footer -->
      <footer class="fixed bottom-0 left-0 w-full bg-surface-container-lowest border-t border-outline-variant shadow-[0_-4px_20px_rgba(0,0,0,0.05)] py-4 px-4 md:px-8 z-50">
        <div class="max-w-content_max_width mx-auto flex flex-col sm:flex-row justify-between items-center gap-4">
          <div class="flex items-center gap-3">
            <span class="font-label text-label text-on-surface-variant">进度</span>
            <span class="font-h3 text-h3 text-primary">{{ Math.round(progress) }}%</span>
          </div>
          <button
            @click="goToSpeaking"
            class="w-full sm:w-auto h-12 bg-primary text-on-primary font-label text-label px-8 rounded-xl flex items-center justify-center gap-2 hover:bg-on-primary-fixed-variant transition-colors shadow-sm"
          >
            继续前往口语
            <span class="material-symbols-outlined">arrow_forward</span>
          </button>
        </div>
      </footer>

      <div class="h-24"></div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useContent } from '@/composables/useContent'
import { useTts } from '@/composables/useSpeech'
import { learning as learningApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import { publishAssistantContext } from '@/utils/assistantContext'

const route = useRoute()
const router = useRouter()
const { chapter, story, chapterList, loading, error, fetchChapter, fetchStory } = useContent()
const browserTts = useTts()

const isPlaying = ref(false)
const isPaused = ref(false)
const isUsingNativeTts = ref(false) // 是否使用浏览器原生TTS（不支持暂停）
const currentTime = ref(0)
const pausedAt = ref(0)  // 暂停时记录的时间点
const duration = ref(0)
const rate = ref(1.0)
const currentSentenceIdx = ref(-1)
const waveformActiveIndex = ref(0)
const activeTab = ref('original') // 'blind' | 'intensive' | 'original' | 'shadowing'
const blindRevealed = ref(false)
const listeningTabs = [
  { id: 'blind', label: '盲听' },
  { id: 'intensive', label: '精听' },
  { id: 'original', label: '听力原文' },
  { id: 'shadowing', label: '跟读' },
]

let tickInterval = null
let startedAt = 0
let waveformInterval = null
let playbackRecorded = false

const sentences = computed(() => {
  const text = chapter.value?.readingContentEn || ''
  return text.split(/(?<=[.!?])\s+/).filter(s => s.trim())
})

const shadowIndex = computed(() => currentSentenceIdx.value >= 0 ? currentSentenceIdx.value : 0)
const shadowSentence = computed(() => sentences.value[shadowIndex.value] || '请先播放本章音频，再开始跟读。')

const progress = computed(() => {
  if (!duration.value) return 0
  return Math.round(Math.min(100, (currentTime.value / duration.value) * 100))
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

// 常用表达只展示当前章节的真实内容；中文句子按顺序尽力对齐。
const commonExpressions = computed(() => {
  const chineseSentences = (chapter.value?.readingContentCn || '')
    .split(/(?<=[。！？!?])\s*/)
    .filter(s => s.trim())
  return sentences.value.slice(0, 3).map((sentence, index) => ({
    en: sentence.slice(0, 80) + (sentence.length > 80 ? '...' : ''),
    cn: chineseSentences[index] || '当前章节暂无对应中文释义',
  }))
})

// 由固定公式生成装饰波形，保证每次渲染一致。
const waveformBaseHeights = Array.from({ length: 60 }, (_, i) => {
  const envelope = Math.sin((i / 60) * Math.PI)
  const deterministic = ((i * 37 + 17) % 43) / 42
  return deterministic * 40 * envelope + 5
})

const getWaveformHeight = (i) => {
  const base = waveformBaseHeights[i - 1] || 10
  if (waveformActiveIndex.value >= i && isPlaying.value) {
    return base + Math.sin(Date.now() / 150 + i) * 5
  }
  return base
}

const loadData = async () => {
  const storyId = Number(route.params.storyId)
  const chapterId = Number(route.params.chapterId)
  if (!storyId || !chapterId) {
    error.value = '请先从故事中心选择章节'
    return
  }
  await fetchStory(storyId)
  await fetchChapter(storyId, chapterId)
  if (chapter.value?.id) publishAssistantContext({
    mode: 'listening', storyId, chapterId: Number(chapter.value.id), chapterNumber: String(route.params.chapterId),
    activityHint: '用户正在听力训练，可解释当前音频原文、句子、盲听和跟读方法。',
  })
  // 重置波形
  waveformActiveIndex.value = 0
  blindRevealed.value = false
  stopWaveform()
}

const goBack = () => router.push('/story-center')
const goToChapter = (ch) => router.push(`/listening/${route.params.storyId}/${ch.chapterNumber}`)
const goToSpeaking = () => router.push(`/speaking/${route.params.storyId}/${route.params.chapterId}`)

const setTab = (tab) => {
  activeTab.value = tab
}

const formatTime = (sec) => {
  const m = Math.floor(sec / 60)
  const s = Math.floor(sec % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}

const recordListeningCompletion = (idx, text) => {
  const isWholeChapter = idx === -1 && text === (chapter.value?.readingContentEn || '')
  if (!isWholeChapter || playbackRecorded || !story.value?.id || !chapter.value?.id) return
  playbackRecorded = true
  learningApi.recordActivity({
    storyId: story.value.id,
    chapterId: chapter.value.id,
    activityType: 'listening',
    durationMinutes: Math.max(1, Math.ceil((duration.value || currentTime.value || 1) / 60)),
    completed: true,
  }).catch(error => console.warn('[Learning] 听力进度保存失败', error))
}

const stopWaveform = () => {
  if (waveformInterval) {
    clearInterval(waveformInterval)
    waveformInterval = null
  }
  waveformActiveIndex.value = 0
}

let audioPlayer = null

/**
 * 管理端已为章节配置音频时优先播放原始资源；资源不可用才降级到浏览器朗读。
 */
const playUploadedAudio = () => {
  const url = chapter.value?.audioUrl
  if (!url) return false
  try {
    if (!audioPlayer || audioPlayer.src !== new URL(url, window.location.origin).href) {
      if (audioPlayer) audioPlayer.pause()
      audioPlayer = new Audio(url)
      audioPlayer.addEventListener('loadedmetadata', () => { duration.value = Number.isFinite(audioPlayer.duration) ? audioPlayer.duration : 0 })
      audioPlayer.addEventListener('timeupdate', () => {
        currentTime.value = audioPlayer.currentTime || 0
        waveformActiveIndex.value = duration.value ? Math.min(60, Math.ceil((currentTime.value / duration.value) * 60)) : 0
      })
      audioPlayer.addEventListener('ended', () => { recordListeningCompletion(-1, chapter.value?.readingContentEn || ''); stopPlay() })
      audioPlayer.addEventListener('error', () => { audioPlayer = null; speakText(chapter.value?.readingContentEn || '') }, { once: true })
    }
    audioPlayer.playbackRate = rate.value
    audioPlayer.play()
    isPlaying.value = true; isPaused.value = false; isUsingNativeTts.value = false; currentSentenceIdx.value = -1
    return true
  } catch (_) { audioPlayer = null; return false }
}

/**
 * 浏览器原生朗读：无需等待模型，也不在页面展示实现细节。
 */
const speakText = async (text, idx = -1) => {
  if (!text) return
  if (audioPlayer) {
    audioPlayer.pause()
    audioPlayer = null
  }
  currentSentenceIdx.value = idx
  isPlaying.value = true
  isPaused.value = false
  isUsingNativeTts.value = false
  playbackRecorded = false
  waveformActiveIndex.value = 1
  stopWaveform()
  stopTimers()

  if (browserTts.isSupported) {
      isUsingNativeTts.value = true
      browserTts.speak(text, { rate: rate.value })
      // 模拟播放时长用于波形动画
      duration.value = Math.max(3, text.split(/\s+/).length / 2.5)
      startedAt = Date.now()
      currentTime.value = 0

      waveformInterval = setInterval(() => {
        if (waveformActiveIndex.value < 60) waveformActiveIndex.value++
      }, (duration.value * 1000) / 60)

      tickInterval = setInterval(() => {
        currentTime.value = (Date.now() - startedAt) / 1000
        if (currentTime.value >= duration.value) {
          recordListeningCompletion(idx, text)
          stopPlay()
        }
      }, 200)
      return
  }
  stopPlay()
}

const togglePlay = () => {
  if (isPlaying.value) {
    if (isPaused.value) {
      // 继续播放：从当前句子重新开始该句（而不是整篇）
      resumePlay()
    } else {
      // 暂停
      pausePlay()
    }
  } else {
    if (!playUploadedAudio()) speakText(chapter.value?.readingContentEn || '')
  }
}

const pausePlay = () => {
  isPaused.value = true
  // 浏览器原生 TTS：立即停止朗读
  if (browserTts.isSpeaking.value) {
    browserTts.stop()
  }
  // 后端 TTS 音频：暂停 audioPlayer
  if (audioPlayer) {
    audioPlayer.pause()
  }
  // 停止计时器和波形动画
  if (tickInterval) {
    clearInterval(tickInterval)
    tickInterval = null
  }
  if (waveformInterval) {
    clearInterval(waveformInterval)
    waveformInterval = null
  }
  // 记录暂停时的时间点
  pausedAt.value = currentTime.value
}

const resumePlay = () => {
  isPaused.value = false
  if (audioPlayer) {
    audioPlayer.playbackRate = rate.value
    audioPlayer.play()
    return
  }
  // 继续播放策略：从当前句子重新播放该句（而不是从头读整篇，也不是切片剩余文本）
  const startIdx = currentSentenceIdx.value >= 0 ? currentSentenceIdx.value : 0
  const sentences = (chapter.value?.readingContentEn || '').split(/(?<=[.!?])\s+/).filter(s => s.trim())
  const currentSentence = sentences[startIdx] || (chapter.value?.readingContentEn || '')

  // 估算已播放时间（之前所有句子 + 当前句子已播部分）
  const elapsedBeforeCurrent = sentences.slice(0, startIdx).reduce(
    (sum, s) => sum + Math.max(3, s.split(/\s+/).length / 2.5), 0
  )
  // 从当前句子的开头重播
  duration.value = elapsedBeforeCurrent + Math.max(3, currentSentence.split(/\s+/).length / 2.5)
  startedAt = Date.now() - elapsedBeforeCurrent * 1000
  currentTime.value = elapsedBeforeCurrent

  if (browserTts.isSupported) {
    isUsingNativeTts.value = true
    browserTts.speak(currentSentence, { rate: rate.value })

    // 波形动画从当前进度继续
    const startWave = Math.floor((currentTime.value / duration.value) * 60)
    waveformActiveIndex.value = startWave
    waveformInterval = setInterval(() => {
      if (waveformActiveIndex.value < 60) waveformActiveIndex.value++
    }, (duration.value * 1000) / 60)

    tickInterval = setInterval(() => {
      currentTime.value = (Date.now() - startedAt) / 1000
      if (currentTime.value >= duration.value) stopPlay()
    }, 200)
  }
}

const playOne = (idx) => {
  speakText(sentences.value[idx], idx)
}

const stopPlay = () => {
  if (audioPlayer) {
    audioPlayer.pause()
    audioPlayer = null
  }
  // 如果浏览器原生 TTS 正在播放，也停止它
  if (browserTts.isSpeaking.value) {
    browserTts.stop()
  }
  isPlaying.value = false
  isPaused.value = false
  isUsingNativeTts.value = false
  currentTime.value = 0
  pausedAt.value = 0
  currentSentenceIdx.value = -1
  if (tickInterval) {
    clearInterval(tickInterval)
    tickInterval = null
  }
  stopWaveform()
}

/**
 * 仅停止计时器和波形动画，不重置 isPlaying/isPaused 状态
 */
const stopTimers = () => {
  if (tickInterval) {
    clearInterval(tickInterval)
    tickInterval = null
  }
  if (waveformInterval) {
    clearInterval(waveformInterval)
    waveformInterval = null
  }
}

const skip = (secs) => {
  if (audioPlayer && Number.isFinite(audioPlayer.duration)) {
    audioPlayer.currentTime = Math.max(0, Math.min(audioPlayer.duration, audioPlayer.currentTime + secs))
    currentTime.value = audioPlayer.currentTime
    return
  }
  // 浏览器原生朗读没有可定位的音频时间轴，跳转操作保持无副作用。
}

const cycleRate = () => {
  const rates = [0.75, 1, 1.25, 1.5]
  const current = rates.indexOf(rate.value)
  rate.value = rates[(current + 1) % rates.length]
  if (isPlaying.value) {
    if (audioPlayer) audioPlayer.playbackRate = rate.value
    else {
      stopPlay()
      setTimeout(() => speakText(chapter.value?.readingContentEn || ''), 100)
    }
  }
}

/**
 * 快速 TTS - 用于常用表达等短文本
 */
const speak = async (text) => {
  if (!text) return
  await speakText(text)
}

onMounted(loadData)
onBeforeUnmount(() => {
  stopPlay()
  stopWaveform()
})
watch(() => route.params.chapterId, loadData)
watch(() => route.params.storyId, loadData)
</script>

<style scoped>
.listening-page {
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
.waveform-bar {
  min-width: 3px;
  border-radius: 2px;
}
</style>
