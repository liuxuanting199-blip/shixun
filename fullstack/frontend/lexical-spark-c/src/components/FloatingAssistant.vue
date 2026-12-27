<template>
  <aside v-if="isLoggedIn" class="mirror-assistant" :class="{ 'is-left': isLeft, 'open-up': openUp }" :style="assistantPosition" aria-label="小镜 AI 学习助手">
    <button
      v-if="hidden"
      class="restore-tab"
      type="button"
      title="显示小镜"
      @click="setHidden(false)"
    >
      <span class="material-symbols-outlined">auto_awesome</span>
      <span>小镜</span>
    </button>

    <template v-else>
      <Transition name="assistant-panel">
        <section v-if="open" class="assistant-panel" aria-live="polite">
          <header class="assistant-header">
            <div class="assistant-title">
              <span class="spark-mark"><XiaojingOrb :size="34" state="happy" :track-pointer="false" /></span>
              <div><strong>小镜 <small>· Spark</small></strong><p>{{ contextLabel }}</p></div>
            </div>
            <div class="header-actions">
              <button type="button" title="收起" @click="open = false"><span class="material-symbols-outlined">minimize</span></button>
              <button type="button" title="隐藏小镜" @click="setHidden(true)"><span class="material-symbols-outlined">visibility_off</span></button>
            </div>
          </header>

          <div ref="messagesEl" class="assistant-messages">
            <div class="assistant-message bot intro">
              <span>✦</span><p>{{ introText }}</p>
            </div>
            <div v-for="(message, index) in messages" :key="index" class="assistant-message" :class="message.role">
              <p>{{ message.text || message.status }}</p>
              <div v-if="message.citations?.length" class="citation-list">
                <span v-for="(citation, citationIndex) in message.citations.slice(0, 3)" :key="citation.chunkId || citationIndex">
                  [S{{ citationIndex + 1 }}] {{ citation.title || '本章内容' }}
                </span>
              </div>
            </div>
            <div v-if="loading" class="assistant-message bot loading"><i></i><i></i><i></i></div>
          </div>

          <div v-if="quickPrompts.length" class="quick-prompts">
            <button v-for="prompt in quickPrompts" :key="prompt" type="button" :disabled="loading" @click="ask(prompt)">{{ prompt }}</button>
          </div>

          <form class="assistant-input" @submit.prevent="ask()">
            <input v-model="draft" :disabled="loading" maxlength="1000" :placeholder="isReading ? '问问这一章…' : '问问学习、规则或故事…'" />
            <button type="submit" :disabled="loading || !draft.trim()" aria-label="发送问题">
              <span class="material-symbols-outlined">arrow_upward</span>
            </button>
          </form>
          <p class="assistant-note">{{ isReading ? '本章问题将附带来源引用；无依据时不会编造。' : '实时额度与固定规则优先直答，不消耗 AI 次数。' }}</p>
        </section>
      </Transition>

      <button class="assistant-orb" type="button" :aria-expanded="open" aria-label="拖动小镜，点击开始对话" @pointerdown="startDrag" @pointermove="moveDrag" @pointerup="endDrag" @pointercancel="endDrag" @click="toggleAssistant">
        <XiaojingOrb :size="52" :state="loading ? 'thinking' : open ? 'curious' : 'happy'" :speaking="loading" />
        <span v-if="isReading && !open" class="assistant-hint">问本章</span>
      </button>
    </template>
  </aside>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ai } from '@/api'
import { ASSISTANT_CONTEXT_EVENT, readAssistantContext } from '@/utils/assistantContext'
import XiaojingOrb from '@/components/xiaojing/XiaojingOrb.vue'

const route = useRoute()
const props = defineProps({ storyChapter: Object })
const router = useRouter()
const open = ref(false)
const hidden = ref(localStorage.getItem('lexical-assistant-hidden') === 'true')
const draft = ref('')
const messages = ref([])
const loading = ref(false)
const messagesEl = ref(null)
const learningContext = ref(null)
const position = ref(readSavedPosition())
const isLeft = ref(false)
const openUp = ref(true)
let dragStart = null
let dragged = false
let dragResetTimer = null
const isLoggedIn = computed(() => Boolean(localStorage.getItem('lexical_token')))
const assistantPosition = computed(() => position.value
  ? {
      left: `${position.value.x}px`, top: `${position.value.y}px`, right: 'auto', bottom: 'auto',
      '--assistant-panel-height': `${Math.max(180, Math.min(560, openUp.value ? position.value.y - 78 : window.innerHeight - position.value.y - 112))}px`,
    }
  : { '--assistant-panel-height': 'min(560px, calc(100vh - 120px))' })
const isReading = computed(() => route.name === 'reading' && route.params.storyId && route.params.chapterId)
const contextLabel = computed(() => {
  if (route.name === 'story-detail') return '当前故事 · 依据已发布首章'
  const labels = { reading: '正在阅读 · 可问本章', listening: '正在听力 · 可问当前内容', speaking: '正在口语 · 可问当前句子', writing: '正在写作 · 可问写作任务', notebook: '正在生词本 · 可问当前单词', review: '正在复习 · 可问当前单词' }
  return labels[route.name] || '你的学习陪伴助手'
})
const introText = computed(() => isReading.value
  ? '我是小镜。你可以问这一章的情节、表达或词义；我会尽量附上来源。'
  : '我是小镜。可以问我学习规则、CEFR、复习建议、会员额度，或打开故事后问章节内容。')
const quickPrompts = computed(() => isReading.value
  ? ['这一章讲了什么？', '解释一个重点表达', '出一道本章小练习']
  : ['我的 AI 额度还有多少？', 'CEFR 等级怎么理解？', '口语评分是怎么来的？'])

function readSavedPosition() {
  try {
    const value = JSON.parse(localStorage.getItem('lexical-assistant-position') || 'null')
    return value && Number.isFinite(value.x) && Number.isFinite(value.y) ? value : null
  } catch { return null }
}

const startDrag = (event) => {
  if (event.button !== undefined && event.button !== 0) return
  dragStart = { pointerX: event.clientX, pointerY: event.clientY, x: position.value?.x ?? window.innerWidth - 80, y: position.value?.y ?? window.innerHeight - 154 }
  dragged = false
  event.currentTarget.setPointerCapture?.(event.pointerId)
}

const moveDrag = (event) => {
  if (!dragStart) return
  const dx = event.clientX - dragStart.pointerX
  const dy = event.clientY - dragStart.pointerY
  if (Math.abs(dx) + Math.abs(dy) > 6) dragged = true
  if (!dragged) return
  const size = 58
  const x = Math.max(8, Math.min(window.innerWidth - size - 8, dragStart.x + dx))
  const y = Math.max(72, Math.min(window.innerHeight - size - 12, dragStart.y + dy))
  position.value = { x, y }
}

const endDrag = () => {
  if (!dragStart) return
  if (dragged && position.value) {
    isLeft.value = position.value.x + 58 / 2 < window.innerWidth / 2
    openUp.value = position.value.y > window.innerHeight / 2
    const snappedX = isLeft.value ? 12 : window.innerWidth - 70
    position.value = { ...position.value, x: snappedX }
    localStorage.setItem('lexical-assistant-position', JSON.stringify(position.value))
    clearTimeout(dragResetTimer)
    dragResetTimer = setTimeout(() => { dragged = false }, 0)
  }
  dragStart = null
}

const toggleAssistant = (event) => {
  if (dragged) { event.preventDefault(); return }
  open.value = !open.value
}

const setHidden = (value) => {
  hidden.value = value
  localStorage.setItem('lexical-assistant-hidden', String(value))
  if (value) open.value = false
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesEl.value) messagesEl.value.scrollTop = messagesEl.value.scrollHeight
}

const navigateForSuggestion = (text) => {
  if (text.includes('会员中心')) return router.push('/membership')
  if (text.includes('生词复习')) return router.push('/review')
  if (text.includes('故事中心')) return router.push('/story-center')
  return false
}

// Reading routes use a chapter *number* (/reading/:storyId/:chapterNumber),
// while the secure assistant endpoint requires the database chapter id. The
// reading page publishes the already loaded canonical id so this component does
// not issue a duplicate request or mistake the chapter number for a primary key.
const contextMatchesRoute = (value) => value && value.mode === route.name
  && (!value.storyId || String(value.storyId) === String(route.params.storyId))
  && (!value.chapterNumber || String(value.chapterNumber) === String(route.params.chapterId))

const restoreLearningContext = () => {
  const value = readAssistantContext()
  if (contextMatchesRoute(value)) learningContext.value = value
}

const receiveLearningContext = (event) => {
  if (contextMatchesRoute(event.detail)) learningContext.value = event.detail
}

const currentStoryContext = async () => {
  if (route.name === 'story-detail') {
    const chapter = props.storyChapter
    const storyId = Number(route.params.storyId)
    if (!chapter?.id || Number(chapter.storyId) !== storyId) {
      throw new Error('当前故事暂无可用章节，或章节仍在加载。')
    }
    return { storyId, chapterId: Number(chapter.id) }
  }
  const contextualRoute = ['reading', 'listening', 'speaking', 'writing'].includes(route.name)
  if (!contextualRoute) return { storyId: null, chapterId: null }
  if (!contextMatchesRoute(learningContext.value)) restoreLearningContext()
  if (!contextMatchesRoute(learningContext.value) || !learningContext.value.chapterId) {
    throw new Error('章节正在加载，请稍后再试。')
  }
  return {
    storyId: Number(learningContext.value.storyId),
    chapterId: Number(learningContext.value.chapterId),
  }
}

const currentUiContext = () => {
  if (!contextMatchesRoute(learningContext.value)) restoreLearningContext()
  const page = learningContext.value || {}
  return {
    mode: route.name || 'general',
    selectedWord: page.selectedWord || null,
    wordMeaning: page.wordMeaning || null,
    activityHint: page.activityHint || null,
  }
}

const ask = async (prompt = '') => {
  const question = (prompt || draft.value).trim()
  if (!question || loading.value) return
  if (navigateForSuggestion(question)) return
  messages.value.push({ role: 'user', text: question })
  draft.value = ''
  loading.value = true
  // Keep the local reference reactive too; mutating the raw object after pushing
  // it into a ref array does not notify Vue, which made SSE appear all at once.
  const botMessage = reactive({ role: 'bot', text: '', status: '正在准备…', citations: [] })
  messages.value.push(botMessage)
  await scrollToBottom()
  try {
    const context = await currentStoryContext()
    const result = await ai.askAssistantStream(question,
      context.storyId,
      context.chapterId,
      (delta) => { botMessage.text += delta; botMessage.status = ''; scrollToBottom() },
      currentUiContext(),
      (status) => { botMessage.status = status; scrollToBottom() })
    botMessage.text = botMessage.text || result.answer || '暂时没有生成回答。'
    botMessage.citations = result.citations || []
    botMessage.mode = result.mode
  } catch (error) {
    botMessage.text = error.message || '小镜暂时无法回答，请稍后再试。'
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

watch(() => route.fullPath, () => {
  // Keep the assistant available across pages, but prevent a previous chapter's
  // citations from being mistaken for the newly opened chapter.
  messages.value = []
  draft.value = ''
  learningContext.value = null
  restoreLearningContext()
})

onMounted(() => {
  if (!position.value) position.value = { x: window.innerWidth - 82, y: window.innerHeight - 156 }
  if (position.value) isLeft.value = position.value.x + 29 < window.innerWidth / 2
  if (position.value) openUp.value = position.value.y > window.innerHeight / 2
  window.addEventListener(ASSISTANT_CONTEXT_EVENT, receiveLearningContext)
  restoreLearningContext()
})

onBeforeUnmount(() => {
  window.removeEventListener(ASSISTANT_CONTEXT_EVENT, receiveLearningContext)
  clearTimeout(dragResetTimer)
})
</script>

<style scoped>
.mirror-assistant{position:fixed;right:24px;bottom:92px;z-index:80;font-family:inherit}.assistant-orb{position:relative;display:grid;place-items:center;width:52px;height:52px;border:0;border-radius:18px;background:linear-gradient(145deg,#7b6fe0,#5856d6);color:#fff;box-shadow:0 14px 28px rgba(88,86,214,.3);cursor:pointer;transition:transform .2s ease,box-shadow .2s ease}.assistant-orb:hover{transform:translateY(-3px);box-shadow:0 18px 34px rgba(88,86,214,.38)}.assistant-orb>.material-symbols-outlined{position:relative;font-size:25px}.orb-ring{position:absolute;inset:-4px;border:2px solid rgba(232,227,255,.9);border-radius:21px;opacity:.8}.assistant-hint{position:absolute;right:61px;white-space:nowrap;padding:7px 10px;border:1px solid #e6e1fb;border-radius:11px;background:#fff;color:#5856d6;font-size:12px;font-weight:700;box-shadow:0 8px 22px rgba(47,36,104,.11)}.assistant-panel{position:absolute;right:0;bottom:66px;width:min(390px,calc(100vw - 32px));height:min(560px,calc(100vh - 120px));display:flex;flex-direction:column;overflow:hidden;border:1px solid #e5e0fb;border-radius:22px;background:rgba(255,255,255,.98);box-shadow:0 22px 60px rgba(47,36,104,.22);backdrop-filter:blur(14px)}.assistant-header{display:flex;justify-content:space-between;align-items:center;padding:15px 15px 13px;border-bottom:1px solid #f0eef8;background:linear-gradient(110deg,#f6f4ff,#fff)}.assistant-title{display:flex;align-items:center;gap:10px}.spark-mark{display:grid;place-items:center;width:34px;height:34px;border-radius:12px;background:#eeeaff;color:#5856d6}.spark-mark span{font-size:19px}.spark-mark :deep(.xiaojing){width:30px;height:30px}.assistant-title strong{display:block;color:#292440;font-size:14px}.assistant-title small,.assistant-title p{color:#7a748d;font-size:11px;font-weight:500}.assistant-title p{margin:2px 0 0}.header-actions{display:flex;gap:2px}.header-actions button{display:grid;place-items:center;width:31px;height:31px;border:0;border-radius:9px;background:transparent;color:#736d85;cursor:pointer}.header-actions button:hover{background:#eeeaff;color:#5856d6}.header-actions span{font-size:18px}.assistant-messages{flex:1;display:flex;flex-direction:column;gap:10px;overflow:auto;padding:15px;background:#fcfbff}.assistant-message{max-width:88%;padding:10px 12px;border-radius:14px;font-size:13px;line-height:1.65;white-space:pre-wrap}.assistant-message p{margin:0}.assistant-message.bot{align-self:flex-start;border:1px solid #e9e5fa;background:#fff;color:#3f394d}.assistant-message.user{align-self:flex-end;background:#5856d6;color:#fff;border-bottom-right-radius:4px}.assistant-message.intro{display:flex;gap:8px;background:#f3f0ff;color:#514894}.intro>span{font-size:14px}.citation-list{display:flex;flex-direction:column;gap:3px;margin-top:7px;padding-top:7px;border-top:1px solid #ebe8f7;color:#686181;font-size:10px}.loading{display:flex;gap:4px;align-items:center;min-height:19px}.loading i{width:5px;height:5px;border-radius:50%;background:#7b6fe0;animation:dot 1s infinite}.loading i:nth-child(2){animation-delay:.15s}.loading i:nth-child(3){animation-delay:.3s}.quick-prompts{display:flex;gap:7px;overflow:auto;padding:9px 12px 8px;border-top:1px solid #f1eff7}.quick-prompts button{flex:0 0 auto;border:1px solid #ddd7f6;border-radius:999px;background:#fff;color:#5d52b7;padding:6px 9px;font-size:11px;cursor:pointer}.quick-prompts button:hover{background:#f3f0ff}.assistant-input{display:flex;gap:8px;padding:9px 12px 6px}.assistant-input input{min-width:0;flex:1;height:39px;border:1px solid #ded9ef;border-radius:12px;outline:none;padding:0 12px;background:#fdfcff;color:#292440;font-size:13px}.assistant-input input:focus{border-color:#7769d7;box-shadow:0 0 0 3px #eeeaff}.assistant-input button{display:grid;place-items:center;width:39px;height:39px;border:0;border-radius:12px;background:#5856d6;color:#fff;cursor:pointer}.assistant-input button:disabled{opacity:.45;cursor:not-allowed}.assistant-input span{font-size:19px}.assistant-note{margin:0;padding:0 14px 11px;color:#9892a8;font-size:10px;line-height:1.4}.restore-tab{display:flex;align-items:center;gap:5px;border:1px solid #dfdaf3;border-radius:11px;background:#fff;color:#6254aa;padding:7px 9px;font-size:11px;box-shadow:0 7px 20px rgba(47,36,104,.1);cursor:pointer}.restore-tab span:first-child{font-size:15px}.assistant-panel-enter-active,.assistant-panel-leave-active{transition:opacity .18s ease,transform .18s ease}.assistant-panel-enter-from,.assistant-panel-leave-to{opacity:0;transform:translateY(8px) scale(.98)}@keyframes dot{50%{transform:translateY(-3px);opacity:.5}}@media(max-width:640px){.mirror-assistant{right:16px;bottom:80px}.assistant-panel{position:fixed;right:16px;bottom:76px;height:min(560px,calc(100vh - 96px));border-radius:20px}.assistant-orb{width:52px;height:52px}.assistant-hint{display:none}}@media(prefers-reduced-motion:reduce){.assistant-orb,.assistant-panel-enter-active,.assistant-panel-leave-active,.loading i{transition:none;animation:none}}
/* Minimal companion control: the character itself is the handle. */
.assistant-orb{width:58px;height:58px;padding:0;overflow:visible;border:0;border-radius:50%;background:transparent;box-shadow:none;touch-action:none;cursor:grab}
.assistant-orb:active{cursor:grabbing;transform:scale(.96)}
.assistant-orb:hover{transform:translateY(-2px);box-shadow:none}
.assistant-orb :deep(.xiaojing){pointer-events:none;filter:drop-shadow(0 8px 13px rgba(79,65,132,.2))}
.assistant-orb .orb-ring{display:none}
.assistant-panel{top:68px;bottom:auto;height:var(--assistant-panel-height);max-height:var(--assistant-panel-height)}
.open-up .assistant-panel{top:auto;bottom:68px}
.is-left .assistant-panel{right:auto;left:0}
@media(max-width:640px){.mirror-assistant{right:auto;bottom:auto}.assistant-panel{position:absolute;left:auto;right:0;bottom:auto;top:68px;width:min(390px,calc(100vw - 24px));height:var(--assistant-panel-height);max-height:var(--assistant-panel-height)}.open-up .assistant-panel{top:auto;bottom:68px}.is-left .assistant-panel{left:0;right:auto}}
</style>
