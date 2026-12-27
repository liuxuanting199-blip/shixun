<template>
  <AppLayout>
    <main class="mx-auto max-w-[1200px] px-4 py-6 sm:px-6 md:py-8 lg:px-8">
      <header class="mb-7 flex items-center justify-between">
        <div><p class="text-[11px] font-bold tracking-[.16em] text-primary">小镜故事工坊</p><h1 class="mt-2 text-2xl font-bold tracking-tight text-on-surface md:text-3xl">让小镜陪你开一段新故事</h1><p class="mt-2 text-sm text-on-surface-variant">选择安全主题，说出你想要的情节；小镜会准备 3 个英语故事开局。</p></div>
        <XiaojingOrb :size="72" state="curious" class="hidden sm:block" />
      </header>

      <div class="grid gap-6 lg:grid-cols-[minmax(0,1fr)_300px]">
        <section class="rounded-[26px] border border-[#e8e1f5] bg-white p-5 shadow-[0_14px_40px_rgba(50,37,94,.06)] md:p-7">
          <div class="flex items-center gap-2"><span class="grid h-7 w-7 place-items-center rounded-full bg-[#eee9fb] text-xs font-bold text-primary">1</span><h2 class="font-semibold text-on-surface">先选一个故事世界</h2></div>
          <div class="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-3">
            <button v-for="theme in themes" :key="theme.id" type="button" class="theme-card" :class="{ 'theme-card-active': form.theme === theme.id }" @click="form.theme = theme.id"><span class="material-symbols-outlined">{{ theme.icon }}</span><b>{{ theme.title }}</b><small>{{ theme.sub }}</small></button>
          </div>

          <div class="mt-7 flex items-center justify-between gap-4"><div><h2 class="font-semibold text-on-surface">2. 你想遇到什么情节？</h2><p class="mt-1 text-xs text-on-surface-variant">可留空让小镜发挥，也可以用文字或语音描述。</p></div><button type="button" class="flex h-9 shrink-0 items-center gap-1 rounded-xl border border-[#e2dcf0] px-3 text-xs font-semibold text-primary hover:bg-[#f6f3fd]" @click="toggleVoice" :disabled="!speechSupported"><span class="material-symbols-outlined text-[17px]">{{ listening ? 'stop_circle' : 'mic' }}</span>{{ listening ? '停止录音' : '语音说想法' }}</button></div>
          <textarea v-model.trim="form.prompt" maxlength="240" class="story-prompt mt-3" placeholder="例如：第一次参加英语社团，想和新朋友一起策划一次周末活动……"></textarea>
          <div class="mt-2 flex justify-between text-[11px] text-on-surface-variant"><span>{{ voiceNote }}</span><span>{{ form.prompt.length }}/240</span></div>

          <div class="mt-6 flex flex-wrap items-end justify-between gap-4 rounded-2xl bg-[#f8f6fc] p-4">
            <div><h2 class="font-semibold text-on-surface">小镜会根据你的表达调整难度</h2><p class="mt-1 text-xs text-on-surface-variant">你可以更改起始等级，之后还会随剧情表现微调。</p></div>
            <label class="text-xs font-medium text-on-surface-variant">起始等级<select v-model="form.cefrLevel" class="level-select ml-2"><option v-for="level in levels" :key="level">{{ level }}</option></select></label>
          </div>
          <div v-if="error" class="mt-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm leading-6 text-rose-700">{{ error }}</div>
          <button type="button" class="mt-5 flex h-12 w-full items-center justify-center gap-2 rounded-2xl bg-[#7664ca] px-5 font-semibold text-white shadow-[0_10px_22px_rgba(103,83,190,.2)] transition hover:-translate-y-0.5 hover:bg-[#6653b7] disabled:cursor-wait disabled:opacity-60" :disabled="loading || !form.theme" @click="generate"><span class="material-symbols-outlined">auto_awesome</span>{{ loading ? '小镜正在构思故事…' : '生成 3 个故事开局' }}</button>
          <p class="mt-3 text-center text-[11px] leading-5 text-on-surface-variant">
            <span v-if="storyQuota">今日还可生成 <strong class="text-primary">{{ storyQuota.remaining }}</strong> 次（{{ storyQuota.plan === 'premium' ? '会员' : '普通用户' }}上限 {{ storyQuota.limit }} 次）</span>
            <span v-else>普通用户每天 10 次，会员 30 次，每次可选 3 个开局。</span>
          </p>
        </section>

        <aside class="flex flex-col gap-4">
          <article class="rounded-[24px] border border-[#e8e1f5] bg-gradient-to-br from-[#f5f1ff] via-white to-[#fbf9ff] p-5">
            <div class="flex items-center gap-3"><XiaojingOrb :size="70" state="happy" /><div><p class="font-bold text-on-surface">小镜的小约定</p><p class="mt-1 text-xs leading-5 text-on-surface-variant">“说错也没关系，我会先听懂你想表达什么。”</p></div></div>
          </article>
          <article class="rounded-[24px] border border-[#e8e1f5] bg-white p-5"><h3 class="font-semibold text-on-surface">故事安全边界</h3><ul class="mt-3 space-y-2 text-xs leading-5 text-on-surface-variant"><li>校园角色均为成年人，情感内容轻松健康。</li><li>不生成色情、暴恐、违法、仇恨、现实政治或真实人物情节。</li><li>模糊或审核失败时，小镜会停止生成并请你换个主题。</li></ul></article>
          <router-link to="/story-center" class="flex items-center justify-between rounded-2xl border border-[#e8e1f5] bg-white px-4 py-3 text-sm font-semibold text-primary"><span>先逛逛已审核的故事</span><span class="material-symbols-outlined">arrow_forward</span></router-link>
        </aside>
      </div>

      <section v-if="options.length" class="mt-9"><div class="mb-4 flex items-end justify-between gap-3"><div><p class="text-[10px] font-bold tracking-[.14em] text-primary">三个故事开场</p><h2 class="mt-1 text-xl font-bold text-on-surface">挑一个你最想继续的开场</h2></div><button class="text-xs text-on-surface-variant underline" @click="options = []">重新创作</button></div>
        <div class="grid gap-4 lg:grid-cols-3"><article v-for="(option,index) in options" :key="option.title" class="flex min-w-0 flex-col rounded-[22px] border border-[#e8e1f5] bg-white p-5 shadow-[0_10px_26px_rgba(50,37,94,.05)]"><div class="flex items-center justify-between"><span class="rounded-full bg-[#f0ecfb] px-2.5 py-1 text-[10px] font-bold text-primary">开场 0{{ index + 1 }}</span><span class="text-[10px] text-on-surface-variant">{{ form.cefrLevel }} · 5–8 分钟</span></div><h3 class="mt-4 text-lg font-bold text-on-surface">{{ option.titleCn }}</h3><p class="mt-0.5 text-xs text-on-surface-variant">{{ option.title }}</p><p class="mt-3 text-sm leading-6 text-on-surface-variant">{{ option.premise }}</p><div class="mt-4 rounded-xl bg-[#faf9fd] p-3"><p class="text-xs leading-6 text-on-surface">{{ option.openingEnglish }}</p><p class="mt-2 border-t border-[#eeeaf5] pt-2 text-[11px] leading-5 text-on-surface-variant">{{ option.openingChinese }}</p></div><div class="mt-4 flex flex-wrap gap-1.5"><span v-for="phrase in option.targetPhrases" :key="phrase" class="rounded-full bg-[#f0ecfb] px-2 py-1 text-[10px] text-[#5e4aa8]">{{ phrase }}</span></div><button type="button" class="mt-5 h-10 rounded-xl bg-[#7664ca] text-sm font-semibold text-white hover:bg-[#6653b7] disabled:opacity-50" :disabled="savingStory" @click="start(option)">{{ savingStory ? '正在保存…' : '保存到我的故事并开始' }} <span class="material-symbols-outlined ml-1 align-middle text-[17px]">arrow_forward</span></button></article></div>
      </section>

      <section v-if="savedRuns.length" class="mt-10"><div class="mb-4 flex flex-wrap items-end justify-between gap-3"><div><p class="text-[10px] font-bold tracking-[.14em] text-primary">我的私人故事</p><h2 class="mt-1 text-xl font-bold text-on-surface">故事库</h2><p class="mt-1 text-xs text-on-surface-variant">仅你可见。申请公开后才会进入管理员审核。</p></div><router-link to="/my-stories" class="text-xs font-semibold text-primary underline">打开完整故事库</router-link></div><div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-3"><article v-for="run in savedRuns.slice(0, 6)" :key="run.id" class="flex items-center gap-3 rounded-2xl border border-[#e8e1f5] bg-white p-4"><XiaojingOrb :size="44" :state="run.status === 'published' ? 'cheer' : 'happy'"/><button class="min-w-0 flex-1 text-left" @click="router.push(`/ai-story/${run.id}`)"><b class="block truncate text-sm text-on-surface">{{ run.titleCn }}</b><small class="mt-1 block text-[10px] text-on-surface-variant">{{ statusText(run.status) }} · {{ run.cefrLevel }}</small></button><button v-if="['private','rejected'].includes(run.status)" class="grid h-8 w-8 place-items-center rounded-lg text-rose-500 hover:bg-rose-50" title="删除故事" aria-label="删除故事" @click="removeRun(run)"><span class="material-symbols-outlined text-[18px]">delete</span></button></article></div></section>
    </main>
  </AppLayout>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ai, userStories } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import XiaojingOrb from '@/components/xiaojing/XiaojingOrb.vue'

const themes = [
  { id: 'campus', title: '校园日常', sub: '成年校园生活', icon: 'school' },
  { id: 'interview', title: '求职面试', sub: '自信表达优势', icon: 'badge' },
  { id: 'workplace', title: '职场协作', sub: '沟通与解决问题', icon: 'groups' },
  { id: 'travel', title: '旅行应急', sub: '出行沟通场景', icon: 'luggage' },
  { id: 'social', title: '日常社交', sub: '自然认识新朋友', icon: 'waving_hand' },
  { id: 'world', title: '世界观察', sub: '科技文化等主题', icon: 'public' },
]
const router = useRouter()
const levels = ['A1', 'A2', 'B1', 'B2', 'C1']
const form = reactive({ theme: 'campus', prompt: '', cefrLevel: 'B1' })
const options = ref([])
const savedRuns = ref([])
const savingStory = ref(false)
const loading = ref(false)
const error = ref('')
const storyQuota = ref(null)

const loadStoryQuota = async () => {
  try {
    const data = await ai.quota()
    storyQuota.value = data?.story || null
  } catch (e) {
    storyQuota.value = null
  }
}
const listening = ref(false)
const voiceNote = ref('内容只会提交到本项目后端用于生成故事。')
let recognition = null
const speechSupported = computed(() => typeof window !== 'undefined' && ('SpeechRecognition' in window || 'webkitSpeechRecognition' in window))

function toggleVoice() {
  if (!speechSupported.value) { voiceNote.value = '当前浏览器不支持语音识别，请改用文字输入。'; return }
  if (listening.value && recognition) { recognition.stop(); return }
  const Recognition = window.SpeechRecognition || window.webkitSpeechRecognition
  recognition = new Recognition()
  recognition.lang = 'zh-CN'
  recognition.interimResults = false
  recognition.maxAlternatives = 1
  recognition.onstart = () => { listening.value = true; voiceNote.value = '正在听你描述故事想法…' }
  recognition.onresult = (event) => {
    const transcript = event.results?.[0]?.[0]?.transcript || ''
    form.prompt = `${form.prompt}${form.prompt ? ' ' : ''}${transcript}`.slice(0, 240)
    voiceNote.value = '语音已转成文字，你可以先检查再生成。'
  }
  recognition.onerror = () => { voiceNote.value = '这次没有听清，请再试一次或直接输入文字。' }
  recognition.onend = () => { listening.value = false; recognition = null }
  recognition.start()
}

async function generate() {
  if (!form.theme || loading.value) return
  loading.value = true
  error.value = ''
  options.value = []
  const progressTimer = window.setTimeout(() => {
    if (loading.value) error.value = '小镜还在构思，请稍候；不要重复点击，完成后结果会自动显示。'
  }, 18000)
  try {
    const result = await ai.generateStoryOptions({ ...form })
    options.value = result.options || []
    error.value = ''
    if (!options.value.length) error.value = '小镜没有生成可用的故事开局，请换个描述再试。'
    loadStoryQuota()
  } catch (e) {
    error.value = e.code === 'ECONNABORTED'
      ? '这次生成等待超时了。可以稍后重试；如果反复发生，请检查后端日志中的 Qwen 请求状态。'
      : (e.message || '故事暂时生成失败，请稍后重试。')
  } finally {
    window.clearTimeout(progressTimer)
    loading.value = false
  }
}

function statusText(status) { return ({ private: '仅自己可见', pending_review: '审核中', rejected: '已退回，可修改', published: '已公开' })[status] || '私人故事' }
async function start(option) {
  if (savingStory.value) return
  savingStory.value = true
  try {
    const saved = await userStories.create(form.theme, form.cefrLevel, option)
    savedRuns.value = [saved, ...savedRuns.value.filter(item => item.id !== saved.id)]
    await router.push(`/ai-story/${saved.id}`)
  } catch (e) { error.value = e.message || '保存私人故事失败，请重试。' }
  finally { savingStory.value = false }
}

async function removeRun(run) {
  try { await userStories.remove(run.id); savedRuns.value = savedRuns.value.filter(item => item.id !== run.id) }
  catch (e) { error.value = e.message || '删除失败，请稍后重试。' }
}

onMounted(async () => { loadStoryQuota(); try { const data = await userStories.list(); savedRuns.value = data?.list || [] } catch (e) { error.value = e.message || '私人故事库加载失败。' } })
onBeforeUnmount(() => { if (recognition) recognition.stop() })
</script>

<style scoped>
.theme-card{display:flex;min-height:105px;flex-direction:column;align-items:flex-start;justify-content:center;gap:6px;border:1px solid #ebe6f4;border-radius:17px;background:#fff;padding:14px;text-align:left;transition:.18s}.theme-card .material-symbols-outlined{font-size:22px;color:#7664ca}.theme-card b{font-size:13px;color:#342b49}.theme-card small{font-size:10px;color:#898198}.theme-card:hover{border-color:#b8a9ea;background:#fbf9ff}.theme-card-active{border-color:#8c7ada;background:#f4f0ff;box-shadow:0 0 0 3px #8c7ada15}.story-prompt{width:100%;min-height:114px;resize:vertical;border:1px solid #e3ddec;border-radius:15px;background:#fff;padding:13px 14px;font-size:14px;line-height:1.7;color:#342b49;outline:none}.story-prompt:focus{border-color:#9887df;box-shadow:0 0 0 4px #8f7ce21c}.level-select{height:35px;border:1px solid #e3ddec;border-radius:10px;background:white;padding:0 10px;color:#5d4aa5;font-size:12px;font-weight:700;outline:none}
</style>
