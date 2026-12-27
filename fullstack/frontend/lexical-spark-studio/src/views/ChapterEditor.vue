<template>
  <StudioLayout>
    <main class="pt-8 max-w-page_max_width mx-auto px-6 lg:px-10 pb-10">

      <!-- Breadcrumb -->
      <nav class="flex items-center gap-2 text-[13px] text-on-surface-variant mb-6">
        <router-link to="/dashboard" class="hover:text-primary transition-colors">控制面板</router-link>
        <span class="material-symbols-outlined text-[16px]">chevron_right</span>
        <router-link to="/content" class="hover:text-primary transition-colors">故事工坊</router-link>
        <span class="material-symbols-outlined text-[16px]">chevron_right</span>
        <span class="text-on-surface font-medium">章节编辑</span>
      </nav>

      <!-- Header -->
      <header class="flex items-center justify-between gap-4 mb-6">
        <div>
          <h1 class="text-[24px] font-bold text-on-surface">{{ chapterTitle }}</h1>
          <p class="text-[13px] text-on-surface-variant mt-1">{{ storyTitle }}</p>
        </div>
        <div class="flex gap-3">
          <button
            @click="saveChapter"
            :disabled="saving"
            class="h-11 px-5 bg-white border border-outline-variant text-on-surface rounded-[12px] font-medium flex items-center gap-2 hover:bg-surface-container-low transition-all"
          >
            <span class="material-symbols-outlined text-[18px]">save</span>
            保存
          </button>
          <button
            @click="publishChapter"
            :disabled="saving"
            class="h-11 px-5 bg-primary text-white rounded-[12px] font-medium flex items-center gap-2 hover:shadow-[0_8px_30px_rgba(38,80,207,0.3)] transition-all"
          >
            <span class="material-symbols-outlined text-[18px]">publish</span>
            发布
          </button>
        </div>
      </header>

      <label class="mb-6 flex items-start gap-3 rounded-[14px] border border-amber-200 bg-amber-50 px-4 py-3 text-[13px] text-amber-900">
        <input v-model="rightsConfirmed" type="checkbox" class="mt-0.5 rounded border-amber-400 text-primary focus:ring-primary" />
        <span>我确认正文为原创或已合法授权，并允许平台用于学习展示和 AI/RAG 处理。</span>
      </label>

      <!-- Tabs -->
      <div class="bg-white rounded-[20px] border border-outline-variant/30 shadow-[0_8px_30px_rgba(0,0,0,0.04)] overflow-hidden">
        <div class="flex border-b border-outline-variant/30 bg-surface-container-low/40">
          <button
            v-for="tab in tabs"
            :key="tab.id"
            @click="activeTab = tab.id"
            :class="[
              'px-6 py-4 text-[13px] font-medium transition-all flex items-center gap-2',
              activeTab === tab.id
                ? 'text-primary border-b-2 border-primary bg-white'
                : 'text-on-surface-variant hover:text-on-surface',
            ]"
          >
            <span class="material-symbols-outlined text-[18px]">{{ tab.icon }}</span>
            {{ tab.label }}
          </button>
        </div>

        <div class="p-6">
          <!-- Reading Tab -->
          <div v-show="activeTab === 'reading'" class="space-y-5">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-5">
              <div>
                <label class="text-[11px] font-bold text-on-surface-variant uppercase tracking-wider block mb-2">英文正文</label>
                <div
                  contenteditable="true"
                  @blur="content.enText = $event.target.innerText"
                  class="min-h-[280px] p-4 bg-surface-container-low border border-outline-variant rounded-[14px] text-[14px] leading-[2] focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all outline-none"
                >{{ content.enText }}</div>
              </div>
              <div>
                <label class="text-[11px] font-bold text-on-surface-variant uppercase tracking-wider block mb-2">中文翻译</label>
                <textarea
                  v-model="content.cnText"
                  rows="14"
                  placeholder="对应的中文翻译..."
                  class="w-full p-4 bg-surface-container-low border border-outline-variant rounded-[14px] text-[14px] leading-[2] focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all resize-none"
                ></textarea>
              </div>
            </div>
          </div>

          <!-- Listening Tab -->
          <div v-show="activeTab === 'listening'" class="space-y-5">
            <!-- 已生成/上传音频 -->
            <div v-if="content.audioFile" class="flex items-center gap-4 p-5 bg-surface-container-low rounded-[14px] border border-outline-variant">
              <div class="w-14 h-14 rounded-full bg-primary/10 flex items-center justify-center shrink-0">
                <span class="material-symbols-outlined text-[28px] text-primary">{{ content.audioFile.type === 'tts' ? 'text_to_speech' : 'audio_file' }}</span>
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-[13px] font-bold text-on-surface">{{ content.audioFile.name }}</p>
                <p class="text-[11px] text-on-surface-variant mt-0.5">
                  <span v-if="content.audioFile.type === 'tts'" class="text-secondary">🤖 AI 自动生成</span>
                  <span v-else>{{ content.audioFile.size }}</span>
                </p>
              </div>
              <button @click="previewTTS" class="h-9 px-4 bg-primary/10 text-primary rounded-[10px] text-[12px] font-medium flex items-center gap-1.5 hover:bg-primary/20 transition-all">
                <span class="material-symbols-outlined text-[16px]">play_arrow</span> 试听
              </button>
              <button @click="content.audioFile = null" class="text-error text-[12px] hover:underline">移除</button>
            </div>

            <!-- TTS 生成区 -->
            <div class="p-5 bg-gradient-to-r from-secondary/5 to-primary/5 rounded-[14px] border border-secondary/20">
              <div class="flex items-center gap-3 mb-3">
                <div class="w-10 h-10 rounded-xl bg-secondary/10 flex items-center justify-center">
                  <span class="material-symbols-outlined text-[22px] text-secondary">auto_awesome</span>
                </div>
                <div>
                  <p class="text-[13px] font-bold text-on-surface">🤖 AI 朗读生成</p>
                  <p class="text-[11px] text-on-surface-variant">使用已配置的 AI TTS 生成并保存章节音频</p>
                </div>
              </div>
              <div class="flex flex-wrap gap-3">
                <button @click="generateTTS" :disabled="ttsGenerating || !content.enText" class="h-10 px-5 bg-secondary text-white rounded-[10px] text-[13px] font-medium flex items-center gap-2 hover:opacity-90 transition-all disabled:opacity-40">
                  <span v-if="ttsGenerating" class="material-symbols-outlined text-[16px] animate-spin">progress_activity</span>
                  <span v-else class="material-symbols-outlined text-[16px]">text_to_speech</span>
                  {{ ttsGenerating ? '生成中...' : '生成朗读音频' }}
                </button>
                <select v-model="ttsVoice" class="h-10 px-3 bg-white border border-outline-variant rounded-[10px] text-[12px]">
                  <option value="longanyang">龙安阳</option>
                  <option value="longanhuan">龙安欢</option>
                  <option value="longanwen">龙安雯</option>
                </select>
                <select v-model="ttsRate" class="h-10 px-3 bg-white border border-outline-variant rounded-[10px] text-[12px]">
                  <option value="0.7">0.7x 慢速</option>
                  <option value="0.85">0.85x 较慢</option>
                  <option value="1.0">1.0x 常速</option>
                </select>
              </div>
            </div>

            <!-- 上传分隔 -->
            <div class="flex items-center gap-3">
              <div class="flex-1 h-px bg-outline-variant/50"></div>
              <span class="text-[11px] text-on-surface-variant">或手动上传 MP3</span>
              <div class="flex-1 h-px bg-outline-variant/50"></div>
            </div>
            <div @click="triggerUpload" class="flex flex-col items-center justify-center gap-3 p-8 border-2 border-dashed border-outline-variant rounded-[14px] cursor-pointer hover:border-primary/50 hover:bg-primary/5 transition-all">
              <span class="material-symbols-outlined text-[36px] text-on-surface-variant">cloud_upload</span>
              <div class="text-center">
                <p class="text-[13px] font-medium text-on-surface">点击上传 MP3 / WAV 音频</p>
                <p class="text-[11px] text-on-surface-variant mt-1">手动上传以替代 AI 生成</p>
              </div>
              <input ref="audioRef" type="file" accept=".mp3,.wav,audio/*" class="hidden" @change="handleUpload" />
            </div>
            <div v-if="uploading" class="flex items-center gap-3 text-[13px] text-primary">
              <span class="material-symbols-outlined text-[18px] animate-spin">progress_activity</span>
              上传中... {{ uploadProgress }}%
            </div>
          </div>

          <!-- Vocabulary Tab -->
          <div v-show="activeTab === 'vocabulary'" class="space-y-4">
            <!-- AI 提取 -->
            <div class="p-4 bg-gradient-to-r from-primary/5 to-secondary/5 rounded-[14px] border border-primary/20">
              <div class="flex items-center justify-between">
                <div class="flex items-center gap-3">
                  <div class="w-9 h-9 rounded-lg bg-primary/10 flex items-center justify-center">
                    <span class="material-symbols-outlined text-[20px] text-primary">auto_awesome</span>
                  </div>
                  <div>
                    <p class="text-[13px] font-bold text-on-surface">✨ 智能词汇提取</p>
                    <p class="text-[11px] text-on-surface-variant">从正文中自动识别高价值单词</p>
                  </div>
                </div>
                <button @click="extractVocabulary" :disabled="extractingVocab || !content.enText" class="h-9 px-4 bg-primary text-white rounded-[10px] text-[12px] font-medium flex items-center gap-1.5 hover:opacity-90 transition-all disabled:opacity-40">
                  <span v-if="extractingVocab" class="material-symbols-outlined text-[14px] animate-spin">progress_activity</span>
                  <span v-else class="material-symbols-outlined text-[14px]">bolt</span>
                  {{ extractingVocab ? '识别中...' : '自动提取' }}
                </button>
              </div>
            </div>

            <div class="overflow-x-auto">
              <table class="w-full text-left">
                <thead>
                  <tr class="border-b border-outline-variant/40">
                    <th class="py-3 px-3 text-[11px] font-bold text-on-surface-variant uppercase">单词</th>
                    <th class="py-3 px-3 text-[11px] font-bold text-on-surface-variant uppercase">音标</th>
                    <th class="py-3 px-3 text-[11px] font-bold text-on-surface-variant uppercase">释义</th>
                    <th class="py-3 px-3 text-[11px] font-bold text-on-surface-variant uppercase">CEFR</th>
                    <th class="py-3 px-3 text-[11px] font-bold text-on-surface-variant uppercase">难度</th>
                    <th class="py-3 px-3"></th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(w, idx) in vocabulary" :key="idx" class="border-b border-outline-variant/20 hover:bg-surface-container-low transition-colors">
                    <td class="py-3 px-3 text-[13px] font-bold text-primary">{{ w.word }}</td>
                    <td class="py-3 px-3 text-[12px] text-on-surface-variant">{{ w.phonetic }}</td>
                    <td class="py-3 px-3 text-[12px]">{{ w.meaning }}</td>
                    <td class="py-3 px-3"><span :class="['px-2 py-0.5 text-[10px] font-bold rounded-full', cefrClass(w.cefr)]">{{ w.cefr }}</span></td>
                    <td class="py-3 px-3"><span :class="['px-2 py-0.5 text-[10px] font-bold rounded-full', difficultyColor(w.difficulty)]">{{ w.difficulty }}</span></td>
                    <td class="py-3 px-3 text-right"><button @click="removeWord(idx)" class="text-error"><span class="material-symbols-outlined text-[16px]">delete</span></button></td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div v-if="vocabulary.length === 0" class="text-center py-8 text-[13px] text-on-surface-variant">暂无词汇，点击上方「自动提取」或手动添加</div>

            <div class="flex flex-wrap gap-3 p-4 bg-surface-container-low rounded-[14px]">
              <input v-model="newWord.word" type="text" placeholder="单词" class="w-28 h-10 px-3 bg-white border border-outline-variant rounded-[10px] text-[13px] focus:border-primary" />
              <input v-model="newWord.phonetic" type="text" placeholder="音标" class="w-32 h-10 px-3 bg-white border border-outline-variant rounded-[10px] text-[13px] focus:border-primary" />
              <input v-model="newWord.meaning" type="text" placeholder="释义" class="flex-1 h-10 px-3 bg-white border border-outline-variant rounded-[10px] text-[13px] focus:border-primary" />
              <select v-model="newWord.cefr" class="w-20 h-10 px-2 bg-white border border-outline-variant rounded-[10px] text-[12px] focus:border-primary">
                <option>A1</option><option>A2</option><option>B1</option><option>B2</option><option>C1</option><option>C2</option>
              </select>
              <select v-model="newWord.difficulty" class="w-20 h-10 px-2 bg-white border border-outline-variant rounded-[10px] text-[12px] focus:border-primary">
                <option>易</option><option>中</option><option>难</option>
              </select>
              <button @click="addWord" class="h-10 px-5 bg-primary text-white rounded-[10px] text-[13px] font-medium hover:shadow-[0_4px_12px_rgba(38,80,207,0.3)] transition-all">添加</button>
            </div>
          </div>
        </div>
      </div>
    </main>
  </StudioLayout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import StudioLayout from '@/components/layout/StudioLayout.vue'
import { stories as storiesApi, chapters as chaptersApi, chapterVocabulary as vocabularyApi, upload, ai as aiApi, dictionary as dictionaryApi } from '@/api'

const route = useRoute()
const storyId = computed(() => route.params.storyId)
const chapterId = computed(() => route.params.chapterId)

const activeTab = ref('reading')
const saving = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const audioRef = ref(null)
const rightsConfirmed = ref(false)
const chapterRecord = ref(null)

const storyTitle = ref('故事编辑器')
const chapterTitle = computed(() => chapterRecord.value?.titleCn || chapterRecord.value?.title || `章节 ${chapterId.value || '?'}`)

const tabs = [
  { id: 'reading', label: '阅读', icon: 'menu_book' },
  { id: 'listening', label: '听力', icon: 'headset' },
  { id: 'vocabulary', label: '词汇', icon: 'translate' },
]

const content = reactive({
  enText: '',
  cnText: '',
  audioFile: null,
})

const vocabulary = ref([])

const newWord = reactive({ word: '', phonetic: '', meaning: '', cefr: 'B1', difficulty: '中' })

const difficultyColor = (d) => ({ '易': 'bg-emerald-100 text-emerald-600', '中': 'bg-amber-100 text-amber-600', '难': 'bg-red-100 text-red-500' }[d] || '')
const cefrClass = (c) => { const l = (c || '').toUpperCase(); if (l === 'A1' || l === 'A2') return 'bg-tertiary-fixed text-tertiary'; if (l === 'B1' || l === 'B2') return 'bg-primary-fixed text-primary'; return 'bg-rose-container text-rose' }

const ttsGenerating = ref(false)
const ttsVoice = ref('longanyang')
const ttsRate = ref('0.85')
const extractingVocab = ref(false)

const previewTTS = () => {
  if (content.audioFile?.url) {
    new Audio(content.audioFile.url).play()
    return
  }
  if (!window.speechSynthesis) { alert('浏览器不支持语音合成'); return }
  alert('尚无已保存音频，本次仅使用浏览器基础朗读预览。')
  window.speechSynthesis.cancel()
  const utt = new SpeechSynthesisUtterance(content.enText)
  utt.lang = 'en-US'; utt.rate = parseFloat(ttsRate.value)
  window.speechSynthesis.speak(utt)
}

const generateTTS = async () => {
  if (!content.enText) { alert('请先在「阅读」tab 输入英文正文'); return }
  ttsGenerating.value = true
  try {
    const blob = await aiApi.tts(content.enText, ttsVoice.value, Number(ttsRate.value))
    const name = `tts_${Date.now()}.mp3`
    const uploaded = await upload.listening(new File([blob], name, { type: 'audio/mpeg' }))
    content.audioFile = { name, url: uploaded?.url || '', size: `${(blob.size / 1024 / 1024).toFixed(1)} MB`, type: 'tts' }
  } catch (error) {
    alert(error.message || 'AI 朗读生成失败')
  } finally {
    ttsGenerating.value = false
  }
}

const extractVocabulary = async () => {
  if (!content.enText) { alert('请先在「阅读」tab 输入英文正文'); return }
  extractingVocab.value = true
  try {
    const words = await extractWordsFromText(content.enText)
    const existing = new Set(vocabulary.value.map(v => v.word.toLowerCase()))
    for (const w of words) {
      if (!existing.has(w.word.toLowerCase())) {
        vocabulary.value.push(w)
        existing.add(w.word.toLowerCase())
      }
    }
  } catch (e) { console.warn('[VocabExtract]', e) }
  finally { extractingVocab.value = false }
}

async function extractWordsFromText(text) {
  const commonWords = new Set(['the','a','an','is','are','was','were','be','been','have','has','do','does','did','will','would','could','should','may','might','must','to','of','in','for','on','with','at','by','from','up','and','but','or','if','as','that','this','it','its','he','she','they','them','his','her','their','not','no','so','what','which','who','how','said','says','ask','know','think','see','come','went','take','made','find','look','told','asked','know','found','get','give','give','feel','felt'])
  const freq = {}
  for (const w of (text.match(/[a-zA-Z]+/g) || [])) {
    const l = w.toLowerCase()
    if (l.length > 3 && !commonWords.has(l)) freq[l] = (freq[l] || 0) + 1
  }
  const candidates = Object.entries(freq).sort((a, b) => b[1] - a[1]).slice(0, 15).map(([w]) => w)
  const results = []
  for (const word of candidates) {
    try {
      const entry = await dictionaryApi.lookup(word)
      if (!entry) continue
      const cefr = entry.cefrLevel || estimateCEFR(word)
      results.push({
        word,
        phonetic: entry.phoneticUs || entry.phoneticUk || '',
        meaning: entry.meaningCn || entry.meaningEn || '',
        cefr,
        difficulty: cefrToDifficulty(cefr),
      })
    } catch {}
  }
  return results
}

function estimateCEFR(word) {
  const b2plus = new Set(['furthermore','significant','implement','facilitate','substantial','hypothesis','phenomenon','paradigm','synthesis','explicit','implicit','coherent','ambiguous','derive','constitute','perceive','conceive','endeavor','empirical','philosophical','aesthetic','metaphorical','allegory','narrative','prose','semantic','syntactic','pragmatic'])
  const c1plus = new Set(['ubiquitous','ephemeral','resonance','cognitive','metacognitive','interpersonal','multilingual','comprehension','acquisition','proficiency','fluency','lexical','grammatical','sociolinguistic','discourse','pedagogical','methodological','quantitative','qualitative','analytical','comprehensive','substantiate','hypothesize','generalize','predominantly','paradigmatic','compelling','cohesive','succinct'])
  const l = word.toLowerCase()
  if (c1plus.has(l) || word.length > 11) return 'C1'
  if (b2plus.has(l) || word.length > 7) return 'B2'
  if (word.length > 5) return 'B1'
  return 'A2'
}

function cefrToDifficulty(cefr) {
  return { 'A1': '易', 'A2': '易', 'B1': '中', 'B2': '中', 'C1': '难', 'C2': '难' }[cefr] || '中'
}

const triggerUpload = () => audioRef.value?.click()

const handleUpload = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  uploading.value = true
  uploadProgress.value = 0
  try {
    const res = await upload.listening(file, (p) => { uploadProgress.value = Math.round(p.loaded / p.total * 100) })
    content.audioFile = { name: file.name, url: res?.url || '', size: `${(file.size / 1024 / 1024).toFixed(1)} MB` }
  } catch (e) {
    alert('上传失败: ' + e.message)
  } finally {
    uploading.value = false
  }
}

const addWord = () => {
  if (!newWord.word || !newWord.meaning) return
  vocabulary.value.push({ ...newWord })
  newWord.word = ''
  newWord.phonetic = ''
  newWord.meaning = ''
}

const removeWord = (idx) => vocabulary.value.splice(idx, 1)

const saveChapter = async () => {
  if (!content.enText.trim() || !rightsConfirmed.value) {
    alert('请填写英文正文并确认内容权利与 AI 处理授权')
    return
  }
  saving.value = true
  try {
    await chaptersApi.upsert(storyId.value, chapterId.value, {
      chapterNumber: chapterRecord.value?.chapterNumber,
      title: chapterRecord.value?.title,
      titleCn: chapterRecord.value?.titleCn,
      readingContentEn: content.enText,
      readingContentCn: content.cnText,
      audioUrl: content.audioFile?.url || '',
      estimatedMinutes: 15,
      status: chapterRecord.value?.status ?? 0,
      rightsConfirmed: rightsConfirmed.value,
    })
    await vocabularyApi.replace(chapterId.value, vocabulary.value)
  } catch (e) {
    console.warn('[ChapterEditor] save failed', e)
  } finally {
    saving.value = false
  }
}

const publishChapter = async () => {
  if (!content.enText.trim() || !rightsConfirmed.value) {
    alert('请填写英文正文并确认内容权利与 AI 处理授权')
    return
  }
  saving.value = true
  try {
    await chaptersApi.upsert(storyId.value, chapterId.value, {
      chapterNumber: chapterRecord.value?.chapterNumber,
      title: chapterRecord.value?.title,
      titleCn: chapterRecord.value?.titleCn,
      readingContentEn: content.enText,
      readingContentCn: content.cnText,
      audioUrl: content.audioFile?.url || '',
      estimatedMinutes: 15,
      status: 2,
      rightsConfirmed: rightsConfirmed.value,
    })
    await vocabularyApi.replace(chapterId.value, vocabulary.value)
  } catch (e) {
    console.warn('[ChapterEditor] publish failed', e)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  try {
    const [story, chapterList, words] = await Promise.all([
      storiesApi.detail(storyId.value),
      chaptersApi.list(storyId.value),
      vocabularyApi.list(chapterId.value),
    ])
    storyTitle.value = story?.titleCn || story?.title || '故事编辑器'
    const list = Array.isArray(chapterList) ? chapterList : (chapterList?.list || [])
    const chapter = list.find(item => String(item.id) === String(chapterId.value))
    if (!chapter) throw new Error('章节不存在')
    chapterRecord.value = chapter
    content.enText = chapter.readingContentEn || ''
    content.cnText = chapter.readingContentCn || ''
    content.audioFile = chapter.audioUrl ? { name: '已保存音频', url: chapter.audioUrl } : null
    vocabulary.value = (words || []).map(word => ({
      word: word.word,
      phonetic: word.phonetic || '',
      meaning: word.meaningCn || word.meaningEn || '',
      cefr: word.cefrLevel || 'B1',
      difficulty: cefrToDifficulty(word.cefrLevel || 'B1'),
    }))
  } catch (error) {
    alert(error.message || '章节加载失败')
  }
})
</script>
