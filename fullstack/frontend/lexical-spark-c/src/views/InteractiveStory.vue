<template>
  <AppLayout>
    <main class="mx-auto max-w-3xl px-4 py-5 md:px-8 md:py-8">
      <header class="mb-5 flex items-center justify-between"><button class="back-button" @click="router.push('/story-center')"><span class="material-symbols-outlined">arrow_back</span><span class="hidden sm:inline">我的世界</span></button><div class="text-right"><span class="rounded-full bg-[#f0ecfb] px-3 py-1 text-[10px] font-bold text-primary">{{ themeLabel }}</span><p class="mt-1 text-[10px] text-on-surface-variant">{{ turnCount }}/5 次互动 · {{ run?.cefrLevel }}</p></div></header>
      <section v-if="!run" class="rounded-3xl border border-[#e9e3f4] bg-white p-8 text-center"><XiaojingOrb :size="100" class="mx-auto" state="thinking"/><h1 class="mt-4 text-xl font-bold">没有找到这段故事</h1><p class="mt-2 text-sm text-on-surface-variant">它可能已被清理，回到故事工坊重新开启吧。</p><button class="story-primary mt-5" @click="router.push('/story-create')">返回故事工坊</button></section>

      <template v-else>
        <section class="story-cover relative overflow-hidden rounded-[28px] border border-[#e8e1f5] bg-gradient-to-br from-[#f3efff] via-white to-[#eae4ff] p-5 md:p-8">
          <div class="relative z-10 flex items-center gap-3"><XiaojingOrb :size="72" :state="loading ? 'thinking' : completed ? 'cheer' : 'happy'"/><div><p class="text-[10px] font-bold tracking-[.15em] text-primary">我的私人故事 · {{ run.cefrLevel }}</p><h1 class="mt-1 text-xl font-bold tracking-tight text-on-surface md:text-2xl">{{ run.titleCn }}</h1><p class="mt-1 text-xs text-on-surface-variant">{{ run.title }} · {{ statusText(run.status) }}</p><p v-if="run.reviewFeedback" class="mt-2 rounded-xl bg-amber-50 px-3 py-2 text-xs text-amber-800">审核意见：{{ run.reviewFeedback }}</p><p v-if="run.status === 'pending_review'" class="mt-2 text-xs text-amber-800">故事已提交审核，当前为只读状态。</p><p v-if="run.status === 'published'" class="mt-2 text-xs text-emerald-700">故事已公开发布。</p></div></div>
          <div class="relative z-10 mt-5 rounded-2xl border border-white/90 bg-white/85 p-4 shadow-[0_8px_24px_rgba(75,57,132,.06)] md:p-5"><p class="whitespace-pre-line text-[15px] leading-7 text-[#352c49]">{{ currentEnglish }}</p><button class="mt-3 text-xs font-semibold text-primary" @click="showTranslation = !showTranslation">{{ showTranslation ? '收起中文辅助理解' : '查看中文辅助理解' }}</button><p v-if="showTranslation" class="mt-2 border-t border-[#eeeaf5] pt-3 text-sm leading-6 text-on-surface-variant">{{ currentChinese }}</p></div>
        </section>

        <section v-if="!completed && editable" class="mt-5 rounded-[26px] border border-[#e8e1f5] bg-white p-5 shadow-[0_10px_30px_rgba(50,37,94,.05)] md:p-6">
          <div v-if="latestFeedback" class="mb-4 rounded-2xl bg-[#f6f3fd] p-4"><p class="text-sm font-semibold text-[#58489e]">{{ latestFeedback.encouragement }}</p><p class="mt-2 text-xs text-on-surface-variant">可以试试这样说：<b class="ml-1 text-on-surface">{{ latestFeedback.naturalExpression }}</b></p></div>
          <div v-if="turnCount >= 5" class="rounded-2xl border border-[#dfd7f3] bg-[#f7f4ff] p-4"><p class="text-sm font-semibold text-[#58489e]">这段故事已经完成 5 轮互动。</p><p class="mt-1 text-xs leading-5 text-on-surface-variant">结束故事后可以挑选重点表达、加入生词本，并决定是否申请公开。</p></div>
          <template v-else>
            <h2 class="font-semibold text-on-surface">你来决定下一步</h2><div class="mt-3 grid gap-2 sm:grid-cols-2"><button v-for="choice in currentChoices" :key="choice" class="choice-button" :disabled="loading" @click="sendReply(choice)">{{ choice }}<span class="material-symbols-outlined text-[17px]">arrow_forward</span></button></div>
            <div class="mt-4 flex flex-col gap-2 sm:flex-row"><textarea v-model.trim="draft" rows="2" maxlength="400" class="reply-input" placeholder="也可以自己输入英语，中文表达也没关系，小镜会帮你改成自然英文…" @keydown.ctrl.enter.prevent="sendReply(draft)"/><div class="flex shrink-0 gap-2 sm:flex-col"><button type="button" class="voice-button" :disabled="loading || !speechSupported" @click="toggleVoice"><span class="material-symbols-outlined">{{ listening ? 'stop_circle' : 'mic' }}</span>{{ listening ? '停止' : '说英语' }}</button><button type="button" class="send-button" :disabled="loading || !draft" @click="sendReply(draft)">{{ loading ? '小镜在想…' : '发送' }}</button></div></div>
            <p class="mt-2 text-[10px] leading-5 text-on-surface-variant">{{ voiceHint }} · 每段最多 5 轮故事互动；语音识别能力取决于当前浏览器。</p>
          </template>
          <div v-if="error" class="mt-3 flex flex-wrap items-center justify-between gap-2 rounded-xl bg-rose-50 px-3 py-2 text-xs leading-5 text-rose-700"><span>{{ error }}</span><button v-if="failedReply" type="button" class="rounded-lg border border-rose-200 bg-white px-2.5 py-1 font-semibold" :disabled="loading" @click="sendReply(failedReply)">重试本轮</button></div>
          <div class="mt-4 flex justify-end"><button class="text-xs text-on-surface-variant underline disabled:opacity-50" :disabled="loading" @click="completeStory">{{ turnCount >= 5 ? '完成故事并生成复盘' : '先结束这段故事' }}</button></div>
        </section>

        <section v-else-if="completed" class="mt-5 rounded-[26px] border border-[#e8e1f5] bg-white p-5 md:p-7"><div class="flex items-center gap-3"><XiaojingOrb :size="76" state="cheer"/><div><p class="text-[10px] font-bold tracking-[.15em] text-primary">故事完成</p><h2 class="mt-1 text-xl font-bold text-on-surface">你让故事往前走了。</h2><p class="mt-1 text-sm text-on-surface-variant">选出想记住或还不熟悉的表达，加入生词本后就能马上复习。</p></div></div>
          <div class="mt-5 space-y-2"><label v-for="item in learningItems" :key="item.phrase" class="flex cursor-pointer items-start gap-3 rounded-2xl border p-3 transition" :class="selectedPhrases.includes(item.phrase) ? 'border-primary/40 bg-[#f7f4ff]' : 'border-[#eeeaf4] bg-white'"><input v-model="selectedPhrases" type="checkbox" :value="item.phrase" class="mt-1 accent-[#7664ca]"><span class="min-w-0 flex-1"><b class="block text-sm text-on-surface">{{ item.phrase }}</b><small class="mt-1 block text-xs leading-5 text-on-surface-variant">{{ item.meaningCn }}</small><em class="mt-1 block text-xs not-italic text-[#6253a5]">{{ item.exampleEnglish }}</em></span></label></div>
          <div v-if="recapError" class="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs text-rose-700">{{ recapError }}</div><div v-if="savedWords" class="mt-3 rounded-xl bg-emerald-50 px-3 py-2 text-xs text-emerald-700">已将 {{ savedWords }} 条表达加入生词本。</div>
          <div class="mt-5 flex flex-wrap gap-2"><button class="story-primary" :disabled="savingWords || !selectedPhrases.length" @click="saveSelectedWords">{{ savingWords ? '正在保存…' : `加入生词本并复习（${selectedPhrases.length}）` }}</button><button v-if="['private','rejected'].includes(run.status)" class="story-secondary" @click="showPublishDialog=true">申请公开</button><button class="story-secondary" @click="router.push('/my-stories')">我的故事库</button><button class="story-secondary" @click="router.push('/story-create')">创作新故事</button></div>
        </section>
        <section v-else class="mt-5 rounded-[26px] border border-[#e8e1f5] bg-white p-6 text-center"><XiaojingOrb :size="72" class="mx-auto" state="happy"/><h2 class="mt-3 text-lg font-bold">{{ run.status === 'pending_review' ? '故事正在等待管理员审核' : '这段故事已公开' }}</h2><p class="mt-2 text-sm text-on-surface-variant">{{ run.status === 'pending_review' ? '审核期间暂时不能继续编辑。审核通过或退回后，你可以在我的故事库查看状态。' : '感谢你分享故事。你仍可在故事库查看它。' }}</p><button class="story-secondary mt-4" @click="router.push('/my-stories')">返回我的故事库</button></section>
      </template>
      <div v-if="showPublishDialog" class="fixed inset-0 z-[100] grid place-items-center bg-[#211b32]/40 p-4" @click.self="showPublishDialog=false"><section class="w-full max-w-lg rounded-3xl bg-white p-6 shadow-2xl"><h2 class="text-lg font-bold text-on-surface">申请公开这段故事</h2><p class="mt-3 text-sm leading-6 text-on-surface-variant">管理员会审核故事正文。审核通过后，其他用户可以阅读；你的私人对话和个人回答不会公开。</p><label class="mt-4 flex items-start gap-3 rounded-2xl bg-[#f8f6fc] p-4 text-xs leading-5 text-on-surface-variant"><input v-model="publishConsent" type="checkbox" class="mt-1 accent-[#7664ca]"><span>我确认拥有提交内容的公开权利，并同意管理员审核及公开通过的故事。</span></label><div v-if="publishError" class="mt-3 text-xs text-rose-600">{{ publishError }}</div><div class="mt-5 flex justify-end gap-2"><button class="story-secondary" @click="showPublishDialog=false">取消</button><button class="story-primary" :disabled="!publishConsent || publishing" @click="submitForReview">{{ publishing ? '提交中…' : '提交审核' }}</button></div></section></div>
    </main>
  </AppLayout>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { notebook, userStories } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import XiaojingOrb from '@/components/xiaojing/XiaojingOrb.vue'

const route = useRoute()
const router = useRouter()
const run = ref(null)
const draft = ref('')
const loading = ref(false)
const error = ref('')
const showTranslation = ref(false)
const latestFeedback = ref(null)
const listening = ref(false)
const voiceHint = ref('可先输入英语或中文；服务会给出自然表达建议')
const selectedPhrases = ref([])
const savingWords = ref(false)
const savedWords = ref(0)
const recapError = ref('')
const showPublishDialog = ref(false)
const publishConsent = ref(false)
const publishing = ref(false)
const publishError = ref('')
const failedReply = ref('')
let recognition = null
const themeNames = { campus: '校园日常', interview: '求职面试', workplace: '职场协作', travel: '旅行应急', social: '日常社交', world: '世界观察' }
const themeLabel = computed(() => themeNames[run.value?.theme] || '小镜原创故事')
const completed = computed(() => Boolean(run.value?.completed))
const editable = computed(() => ['private', 'rejected'].includes(run.value?.status))
const turnCount = computed(() => (run.value?.turns || []).length)
const currentTurn = computed(() => run.value?.turns?.at(-1)?.assistant || null)
const currentEnglish = computed(() => currentTurn.value?.narrativeEnglish || run.value?.openingEnglish || '')
const currentChinese = computed(() => currentTurn.value?.narrativeChinese || run.value?.openingChinese || '')
const currentChoices = computed(() => currentTurn.value?.choices || run.value?.openingChoices || [])
const learningItems = computed(() => {
  const all = [...(run.value?.learningItems || []), ...(run.value?.turns || []).flatMap(turn => turn.assistant?.learningItems || [])]
  const seen = new Set()
  return all.filter(item => item?.phrase && !seen.has(item.phrase.toLowerCase()) && seen.add(item.phrase.toLowerCase())).slice(0, 12)
})
const speechSupported = computed(() => typeof window !== 'undefined' && ('SpeechRecognition' in window || 'webkitSpeechRecognition' in window))
const statusText = status => ({ private: '仅自己可见', pending_review: '等待审核', rejected: '审核退回', published: '已公开' }[status] || '私人故事')
let pendingTurnRequest = null

function requestId() {
  if (globalThis.crypto?.randomUUID) return globalThis.crypto.randomUUID()
  return 'story-' + Date.now() + '-' + Math.random().toString(16).slice(2)
}

function errorText(e, fallback) {
  const message = e?.message || fallback
  return e?.requestId ? message + '（请求编号：' + e.requestId + '）' : message
}

async function loadRun() {
  try { run.value = await userStories.detail(route.params.storyRunId) }
  catch { run.value = null }
}

async function sendReply(value) {
  const reply = (value || '').trim()
  if (!reply || loading.value || completed.value || !editable.value || turnCount.value >= 5) return
  error.value = ''
  loading.value = true
  try {
    if (!pendingTurnRequest || pendingTurnRequest.reply !== reply) {
      pendingTurnRequest = { reply, id: requestId() }
    }
    const result = await userStories.continue(run.value.id, reply, pendingTurnRequest.id)
    run.value = result.story
    latestFeedback.value = result.turn
    pendingTurnRequest = null
    failedReply.value = ''
    draft.value = ''
    showTranslation.value = false
  } catch (e) {
    failedReply.value = reply
    error.value = errorText(e, '小镜暂时无法继续这段故事，请稍后再试。')
  }
  finally { loading.value = false }
}

function toggleVoice() {
  if (!speechSupported.value) return
  if (listening.value && recognition) { recognition.stop(); return }
  const Recognition = window.SpeechRecognition || window.webkitSpeechRecognition
  recognition = new Recognition()
  recognition.lang = 'en-US'
  recognition.interimResults = false
  recognition.maxAlternatives = 1
  recognition.onstart = () => { listening.value = true; voiceHint.value = '正在听你用英语表达…' }
  recognition.onresult = event => { draft.value = `${draft.value}${draft.value ? ' ' : ''}${event.results?.[0]?.[0]?.transcript || ''}`.slice(0, 400); voiceHint.value = '已转为文字，检查后点发送即可。' }
  recognition.onerror = () => { voiceHint.value = '没有识别成功，请再试或改用文字输入。' }
  recognition.onend = () => { listening.value = false; recognition = null }
  recognition.start()
}

async function completeStory() {
  if (!run.value || completed.value) return
  loading.value = true
  try { run.value = await userStories.complete(run.value.id) }
  catch (e) { error.value = errorText(e, '暂时无法结束故事，请稍后重试。') }
  finally { loading.value = false }
}

async function saveSelectedWords() {
  if (!selectedPhrases.value.length || savingWords.value) return
  savingWords.value = true
  recapError.value = ''
  let saved = 0
  try {
    for (const phrase of selectedPhrases.value) {
      const item = learningItems.value.find(entry => entry.phrase === phrase)
      if (!item) continue
      const result = await notebook.add({ word: item.phrase, wordType: 'phrase', meaningCn: item.meaningCn, meaningEn: item.phrase, exampleSentence: item.exampleEnglish, sourceType: 'ai_story' })
      const vocabularyId = result?.vocabularyId || result?.id || result?.vocabulary?.id
      if (vocabularyId) await notebook.addToReview(vocabularyId)
      saved += 1
    }
    savedWords.value = saved
    selectedPhrases.value = []
  } catch (e) { recapError.value = errorText(e, '部分表达未能保存，请检查生词本后重试。') }
  finally { savingWords.value = false }
}

async function submitForReview() {
  publishing.value = true
  publishError.value = ''
  try {
    run.value = await userStories.submit(run.value.id, publishConsent.value)
    showPublishDialog.value = false
  } catch (e) { publishError.value = errorText(e, '提交失败，请稍后重试。') }
  finally { publishing.value = false }
}

onMounted(loadRun)
onBeforeUnmount(() => { if (recognition) recognition.stop() })
</script>


<style scoped>
.back-button{display:flex;height:38px;align-items:center;gap:5px;border-radius:12px;padding:0 10px;color:#6253a5;font-size:12px;font-weight:650}.back-button:hover{background:#f1edfb}.back-button .material-symbols-outlined{font-size:19px}.story-cover{isolation:isolate}.story-cover:after{position:absolute;right:-7%;top:-42%;z-index:-1;width:55%;aspect-ratio:1;border-radius:50%;background:radial-gradient(circle,#d8ceff 0,transparent 68%);content:''}.story-primary,.story-secondary{display:inline-flex;min-height:42px;align-items:center;justify-content:center;border-radius:13px;padding:0 15px;font-size:12px;font-weight:700}.story-primary{background:#7664ca;color:white}.story-secondary{border:1px solid #e5def1;background:white;color:#5c4ba6}.choice-button{display:flex;min-height:42px;align-items:center;justify-content:space-between;gap:8px;border:1px solid #e7e1f1;border-radius:13px;background:#fff;padding:0 12px;text-align:left;font-size:12px;font-weight:600;color:#514480;transition:.15s}.choice-button:hover:not(:disabled){border-color:#9887df;background:#faf8ff}.choice-button:disabled{opacity:.5}.reply-input{min-height:72px;flex:1;resize:vertical;border:1px solid #e5deef;border-radius:14px;padding:11px 12px;font-size:13px;line-height:1.6;outline:none}.reply-input:focus{border-color:#9887df;box-shadow:0 0 0 3px #8f7ce21a}.voice-button,.send-button{display:flex;min-height:34px;align-items:center;justify-content:center;gap:4px;border-radius:11px;padding:0 11px;font-size:11px;font-weight:700}.voice-button{border:1px solid #e5deef;color:#5d4aa8}.voice-button .material-symbols-outlined{font-size:16px}.send-button{background:#7664ca;color:white}.voice-button:disabled,.send-button:disabled{opacity:.45}
</style>

