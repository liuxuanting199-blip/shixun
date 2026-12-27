<template>
  <Teleport to="body">
    <div
      v-if="visible"
      class="fixed inset-0 z-[9999] flex items-start justify-center p-4 pt-[15vh]"
      @click.self="close"
    >
      <!-- Backdrop -->
      <div class="absolute inset-0 bg-black/30 backdrop-blur-[3px]" @click="close"></div>

      <!-- Card -->
      <div class="relative bg-white rounded-3xl shadow-2xl overflow-hidden w-full max-w-[380px]"
           style="animation: popupSlideIn 0.22s cubic-bezier(0.34, 1.56, 0.64, 1);">

        <!-- ===== TOP: 单词区 ===== -->
        <div class="px-6 pt-6 pb-5"
             style="background: linear-gradient(160deg, #f0f4ff 0%, #ffffff 60%);">

          <!-- 第一行: 单词 + CEFR 徽章 -->
          <div class="flex items-start justify-between mb-2">
            <h2 class="font-h2 text-[28px] text-[#1a1a2e] leading-none tracking-tight">
              {{ word || 'Unknown' }}
            </h2>
            <span v-if="level"
                  class="flex-shrink-0 ml-3 mt-1 px-2 py-0.5 rounded-lg text-[11px] font-bold uppercase tracking-wider"
                  :class="levelColorClass"
                  style="background: var(--level-bg, #f0edff); color: var(--level-color, #6859cd);">
              {{ level }}
            </span>
          </div>

          <!-- 第二行: 音标 + 词性 -->
          <div class="flex items-center gap-3">
            <span v-if="displayPhonetic" class="text-[14px] text-[#5b6ad0] font-medium tracking-wide">
              {{ displayPhonetic }}
            </span>
            <span v-if="displayPos"
                  class="px-2.5 py-0.5 bg-[#6859cd]/10 text-[#6859cd] text-[12px] font-semibold rounded-full">
              {{ displayPos }}
            </span>
          </div>
        </div>

        <!-- ===== 分割线 ===== -->
        <div class="h-px bg-gradient-to-r from-transparent via-[#6859cd]/20 to-transparent mx-6"></div>

        <!-- ===== 释义区 ===== -->
        <div class="px-6 py-4">
          <!-- 中文释义 -->
          <div v-if="displayMeaning" class="mb-3">
            <span class="text-[11px] font-bold uppercase tracking-widest text-[#a0a8cc] mb-1.5 block">
              释义
            </span>
            <p class="text-[15px] text-[#1a1a2e] leading-relaxed font-medium">
              {{ displayMeaning }}
            </p>
          </div>

          <!-- 英文释义 (如果有) -->
          <div v-if="displayMeaningEn" class="mb-3">
            <span class="text-[11px] font-bold uppercase tracking-widest text-[#a0a8cc] mb-1 block">
              English
            </span>
            <p class="text-[13px] text-[#5b6ad0] leading-relaxed italic">
              {{ displayMeaningEn }}
            </p>
          </div>

          <div v-if="displaySynonyms.length" class="mb-3">
            <span class="text-[11px] font-bold uppercase tracking-widest text-[#a0a8cc] mb-1.5 block">近义词</span>
            <div class="flex flex-wrap gap-1.5">
              <span v-for="item in displaySynonyms" :key="item" class="px-2 py-1 bg-[#f3f0ff] text-[#5c4daf] rounded-lg text-[12px]">{{ item }}</span>
            </div>
          </div>

          <!-- 例句 -->
          <div v-if="displayExample" class="mt-4 pt-4 border-t border-[#f0f0f8]">
            <span class="text-[11px] font-bold uppercase tracking-widest text-[#a0a8cc] mb-2 block">
              例句
            </span>
            <p class="text-[13px] text-[#444466] leading-relaxed italic">
              {{ displayExample }}
            </p>
          </div>

          <!-- 查找中 -->
          <div v-if="lookingUp" class="flex items-center gap-2 text-[#a0a8cc] text-[13px] py-2">
            <span class="material-symbols-outlined text-[16px] animate-spin">progress_activity</span>
            正在查找释义…
          </div>

          <div v-if="lookupError && !lookingUp" class="text-[12px] text-error py-2" role="alert">
            {{ lookupError }}
          </div>

          <!-- 暂无释义 -->
          <div v-if="!displayMeaning && !lookingUp && !displayMeaningEn" class="text-center py-4 text-[#c0c4d8] text-[13px]">
            暂无释义
          </div>
        </div>

        <!-- ===== 操作栏 ===== -->
        <div class="flex items-center gap-2.5 px-4 pb-4 pt-1">

          <!-- 发音按钮 -->
          <button
            class="w-11 h-11 rounded-2xl flex items-center justify-center flex-shrink-0 transition-all active:scale-90"
            style="background: linear-gradient(135deg, #f5f2ff, #ece8ff); color: #6859cd;"
            @click="playWord"
            title="朗读发音"
          >
            <span class="material-symbols-outlined text-[20px]">
              {{ playing ? 'pause' : 'volume_up' }}
            </span>
          </button>

          <!-- 加入生词本 -->
          <button
            class="flex-1 h-11 rounded-2xl font-semibold text-[14px] flex items-center justify-center gap-2 transition-all active:scale-[0.97]"
            :class="added ? 'text-white' : 'text-white shadow-md'"
            :style="added
              ? 'background: #22c55e;'
              : 'background: linear-gradient(135deg, #6859cd, #8879e1); box-shadow: 0 4px 14px rgba(104,89,205,0.32);'"
            @click="handleAddToNotebook"
            :disabled="adding || lookingUp"
          >
            <span class="material-symbols-outlined text-[18px]">
              {{ added ? 'check_circle' : (adding ? 'hourglass_empty' : 'bookmark_add') }}
            </span>
            {{ added ? '已加入生词本' : (adding ? '添加中…' : '加入生词本') }}
          </button>

          <!-- 关闭 -->
          <button
            class="w-11 h-11 rounded-2xl flex items-center justify-center flex-shrink-0 text-[#8890b8] hover:bg-[#f5f5fc] transition-all active:scale-90"
            @click="close"
          >
            <span class="material-symbols-outlined text-[18px]">close</span>
          </button>
        </div>

        <!-- 错误提示 -->
        <div v-if="addError"
             class="mx-4 mb-3 px-3 py-2 rounded-xl text-[12px] flex items-center gap-2"
             style="background: #fef2f2; color: #dc2626;">
          <span class="material-symbols-outlined text-[14px] flex-shrink-0">error</span>
          {{ addError }}
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { dictionary, notebook } from '@/api'

const props = defineProps({
  visible:      { type: Boolean, default: false },
  word:         { type: String,  default: '' },
  phonetic:      { type: String,  default: '' },
  pos:           { type: String,  default: '' },     // 词性，如 n. / v.
  meaningCn:     { type: String,  default: '' },     // 中文释义
  meaningEn:     { type: String,  default: '' },     // 英文释义
  example:       { type: String,  default: '' },     // 例句
  level:         { type: String,  default: '' },     // CEFR 等级
  vocabularyId:  { type: Number,  default: null },
  synonyms:      { type: Array, default: () => [] },
  audioUrl:      { type: String, default: '' },
  position:       { type: Object,  default: () => ({ x: 0, y: 0 }) },
  sourceType:    { type: String,  default: 'reading' },
  sourceStoryId:  { type: Number,  default: null },
  sourceChapterId: { type: Number,  default: null },
})

const emit = defineEmits(['close', 'added'])

const adding    = ref(false)
const added    = ref(false)
const addError = ref('')
const playing  = ref(false)
const lookingUp = ref(false)
const lookupError = ref('')

// 后端词典聚合层返回的释义
const localMeaningCn = ref('')
const localPos     = ref('')
const localMeaningEn = ref('')
const localPhonetic = ref('')
const localExample = ref('')
const localSynonyms = ref([])
const localAudioUrl = ref('')
const localVocabularyId = ref(null)

const displayMeaning = computed(() =>
  props.meaningCn || localMeaningCn.value || ''
)
const displayMeaningEn = computed(() => props.meaningEn || localMeaningEn.value || '')
const displayPhonetic = computed(() => props.phonetic || localPhonetic.value || '')
const displayPos = computed(() => props.pos || localPos.value || '')
const displayExample = computed(() => props.example || localExample.value || '')
const displaySynonyms = computed(() => props.synonyms.length ? props.synonyms : localSynonyms.value)

/** CEFR 徽章配色 */
const levelColorClass = computed(() => {
  const map = {
    'A1': { color: '#16a34a', bg: '#dcfce7' },
    'A2': { color: '#0891b2', bg: '#e0f2fe' },
    'B1': { color: '#6859cd', bg: '#f0edff' },
    'B2': { color: '#7c3aed', bg: '#ede9fe' },
    'C1': { color: '#d97706', bg: '#fef3c7' },
    'C2': { color: '#dc2626', bg: '#fee2e2' },
  }
  return map[props.level?.toUpperCase()] || { color: '#6859cd', bg: '#f0edff' }
})

/** TTS 发音 */
const playWord = async () => {
  if (playing.value) {
    speechSynthesis.cancel()
    playing.value = false
    return
  }
  if (!props.word) return
  const audioUrl = props.audioUrl || localAudioUrl.value
  if (audioUrl) {
    playing.value = true
    const audio = new Audio(audioUrl)
    audio.onended = () => { playing.value = false }
    audio.onerror = () => { playing.value = false }
    try {
      await audio.play()
      return
    } catch {
      playing.value = false
    }
  }
  const utter = new SpeechSynthesisUtterance(props.word)
  utter.lang = 'en-US'
  utter.rate  = 0.9
  utter.onstart  = () => { playing.value = true }
  utter.onend    = () => { playing.value = false }
  utter.onerror  = () => { playing.value = false }
  speechSynthesis.cancel()
  speechSynthesis.speak(utter)
}

/** 通过后端词典聚合层查词，浏览器不直接访问第三方服务。 */
const lookupWord = async (w) => {
  if (!w || lookingUp.value) return

  lookingUp.value = true
  lookupError.value = ''
  try {
    const data = await dictionary.lookup(w)
    localVocabularyId.value = data?.vocabularyId || null
    localPhonetic.value = data?.phoneticUs || data?.phoneticUk || ''
    localPos.value = data?.partOfSpeech || ''
    localMeaningCn.value = data?.meaningCn || ''
    localMeaningEn.value = data?.meaningEn || ''
    localExample.value = data?.examples?.[0] || ''
    localSynonyms.value = data?.synonyms || []
    localAudioUrl.value = data?.audioUsUrl || data?.audioUkUrl || ''
  } catch (e) {
    localMeaningEn.value = props.meaningEn || ''
    lookupError.value = e.message || '词典服务暂时不可用'
  } finally {
    lookingUp.value = false
  }
}

/** 加入生词本 */
const handleAddToNotebook = async () => {
  if (!props.word || adding.value) return
  adding.value = true
  addError.value = ''

  const payload = {
    word: props.word,
    sourceType: props.sourceType,
  }
  const vocabularyId = props.vocabularyId || localVocabularyId.value
  if (vocabularyId) payload.vocabularyId = vocabularyId
  if (displayPhonetic.value) payload.phonetic = displayPhonetic.value
  if (displayPos.value) payload.wordType = displayPos.value
  if (props.meaningCn || localMeaningCn.value) payload.meaningCn = props.meaningCn || localMeaningCn.value
  if (displayMeaningEn.value) payload.meaningEn = displayMeaningEn.value
  if (displayExample.value) payload.exampleSentence = displayExample.value
  if (props.level)         payload.cefrLevel     = props.level
  if (props.sourceStoryId)  payload.sourceStoryId  = props.sourceStoryId
  if (props.sourceChapterId) payload.sourceChapterId = props.sourceChapterId

  try {
    await notebook.add(payload)
    added.value = true
    emit('added', payload)
    setTimeout(() => { added.value = false }, 3000)
  } catch (apiError) {
    addError.value = apiError.message || '加入生词本失败，请稍后重试'
  } finally {
    adding.value = false
  }
}

const close = () => {
  speechSynthesis.cancel()
  playing.value = false
  emit('close')
}

/** 弹窗关闭时重置状态 */
watch(() => props.visible, (v) => {
  if (!v) {
    adding.value = false; added.value = false
    addError.value = ''; lookupError.value = ''; playing.value = false
    localMeaningCn.value = ''; localPos.value = ''; localMeaningEn.value = ''
    localPhonetic.value = ''; localExample.value = ''; localSynonyms.value = []
    localAudioUrl.value = ''; localVocabularyId.value = null
  }
})

/** 单词变化时自动查词典 */
watch(() => props.word, (w) => {
  if (w && props.visible) lookupWord(w)
}, { immediate: true })
</script>

<style scoped>
@keyframes popupSlideIn {
  from { opacity: 0; transform: scale(0.88) translateY(-16px); }
  to   { opacity: 1; transform: scale(1)    translateY(0);    }
}

[style*="animation"] {
  animation: popupSlideIn 0.22s cubic-bezier(0.34, 1.56, 0.64, 1);
}
</style>
