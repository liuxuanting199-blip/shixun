<template>
  <StudioLayout>
    <main class="mx-auto max-w-[1280px] px-4 py-6 sm:px-7 lg:px-10 lg:py-9">
      <header class="mb-7 flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div><p class="text-[10px] font-bold tracking-[.16em] text-[#7765c6]">用户故事</p><h1 class="mt-2 text-2xl font-bold tracking-tight text-[#302846] sm:text-3xl">用户故事投稿审核</h1><p class="mt-2 max-w-2xl text-sm leading-6 text-[#777187]">这里只显示用户主动申请公开的故事。私人故事和对话草稿不会进入审核队列。</p></div>
        <select v-model="status" class="h-10 rounded-xl border border-[#e6e0ef] bg-white px-3 text-sm text-[#514870]"><option value="pending_review">待审核</option><option value="rejected">已退回</option><option value="published">已通过</option></select>
      </header>
      <div v-if="error" class="mb-4 rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700">{{ error }}</div>
      <div class="grid gap-5 lg:grid-cols-[minmax(260px,.7fr)_minmax(0,1.3fr)]">
        <section class="overflow-hidden rounded-2xl border border-[#e8e1f5] bg-white">
          <div class="flex items-center justify-between border-b border-[#eeeaf4] px-4 py-3"><h2 class="text-sm font-semibold text-[#342b49]">投稿列表</h2><span class="text-xs text-[#8b8499]">{{ submissions.length }} 条</span></div>
          <div v-if="loading" class="p-8 text-center text-sm text-[#8b8499]">正在加载…</div>
          <div v-else-if="!submissions.length" class="p-8 text-center"><span class="material-symbols-outlined text-4xl text-[#b4abc9]">inbox</span><p class="mt-2 text-sm text-[#777187]">当前没有投稿</p></div>
          <button v-for="item in submissions" :key="item.id" class="block w-full border-b border-[#f0edf5] px-4 py-4 text-left transition hover:bg-[#faf9fd]" :class="selected?.id === item.id ? 'bg-[#f4f0ff]' : ''" @click="selected=item"><span class="flex items-center justify-between gap-2"><b class="truncate text-sm text-[#342b49]">{{ item.titleCn }}</b><span class="shrink-0 rounded-full bg-[#f1edfc] px-2 py-1 text-[10px] text-[#6653b7]">{{ item.cefrLevel }}</span></span><span class="mt-1 block truncate text-xs text-[#80798f]">{{ item.title }}</span><span class="mt-2 block text-[10px] text-[#a19aae]">{{ item.theme }} · 用户 {{ item.userId }} · {{ date(item.submittedAt) }}</span></button>
        </section>
        <section v-if="selected" class="min-w-0 rounded-2xl border border-[#e8e1f5] bg-white p-4 sm:p-6">
          <div class="flex flex-wrap items-start justify-between gap-3"><div><span class="rounded-full px-2.5 py-1 text-[10px] font-bold" :class="selected.status === 'pending_review' ? 'bg-amber-50 text-amber-700' : selected.status === 'published' ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'">{{ statusLabel(selected.status) }}</span><h2 class="mt-3 text-xl font-bold text-[#302846]">{{ selected.titleCn }}</h2><p class="mt-1 text-sm text-[#777187]">{{ selected.title }} · {{ selected.cefrLevel }} · {{ themeLabel(selected.theme) }}</p></div><a v-if="selected.publishedStoryId" :href="userStoryUrl(selected.publishedStoryId)" target="_blank" rel="noopener" class="rounded-xl border border-[#e5def1] px-3 py-2 text-xs font-semibold text-[#5d4aa5]">查看公开故事 ↗</a></div>
          <div class="mt-5 rounded-xl bg-[#faf9fd] p-4"><h3 class="text-xs font-bold text-[#6756b5]">故事简介</h3><p class="mt-2 text-sm leading-6 text-[#514b60]">{{ selected.premise }}</p></div>
          <div class="mt-4 rounded-xl border border-[#eeeaf4] p-4"><h3 class="text-xs font-bold text-[#6756b5]">英文正文</h3><p class="mt-2 whitespace-pre-line text-sm leading-7 text-[#342b49]">{{ fullStory('en') }}</p></div>
          <details class="mt-3 rounded-xl border border-[#eeeaf4] p-4"><summary class="cursor-pointer text-xs font-bold text-[#6756b5]">查看中文辅助理解</summary><p class="mt-2 whitespace-pre-line text-sm leading-7 text-[#514b60]">{{ fullStory('zh') }}</p></details>
          <div v-if="selected.reviewFeedback" class="mt-4 rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700">退回原因：{{ selected.reviewFeedback }}</div>
          <div v-if="selected.status === 'pending_review'" class="mt-5 border-t border-[#eeeaf4] pt-4"><label class="block text-xs font-semibold text-[#514b60]">退回原因<textarea v-model.trim="feedback" rows="3" maxlength="1000" class="mt-2 w-full rounded-xl border border-[#e6e0ef] p-3 text-sm outline-none focus:border-[#9382d8]" placeholder="说明需要修改的内容，便于作者调整后重新提交"></textarea></label><div class="mt-3 flex flex-col-reverse gap-2 sm:flex-row sm:justify-end"><button class="h-10 rounded-xl border border-rose-200 px-4 text-sm font-semibold text-rose-700 disabled:opacity-40" :disabled="busy || !feedback" @click="reject">退回修改</button><button class="h-10 rounded-xl bg-[#7664ca] px-4 text-sm font-semibold text-white disabled:opacity-50" :disabled="busy" @click="approve">{{ busy ? '处理中…' : '审核通过并发布' }}</button></div><p class="mt-3 text-[11px] leading-5 text-[#918a9f]">通过后会创建公开故事和第一章，用户生成的私人对话不会作为公开内容展示。</p></div>
        </section>
        <section v-else class="grid min-h-72 place-items-center rounded-2xl border border-dashed border-[#ddd6eb] bg-white text-sm text-[#8b8499]">选择一条投稿查看详情</section>
      </div>
    </main>
  </StudioLayout>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import StudioLayout from '@/components/layout/StudioLayout.vue'
import { userStorySubmissions } from '@/api'

const submissions = ref([]); const selected = ref(null); const loading = ref(false); const busy = ref(false); const error = ref(''); const feedback = ref(''); const status = ref('pending_review')
const themeLabels = { campus: '校园日常', interview: '求职面试', workplace: '职场协作', travel: '旅行应急', social: '日常社交', world: '世界观察' }
const themeLabel = value => themeLabels[value] || value
const statusLabel = value => ({ pending_review: '待审核', rejected: '已退回', published: '已公开', private: '私人草稿' })[value] || value
const date = value => value ? new Date(value).toLocaleString('zh-CN') : '—'
const userStoryUrl = id => `${import.meta.env.VITE_USER_APP_URL || window.location.origin}/story/${id}`
function fullStory(language) {
  const key = language === 'en' ? 'narrativeEnglish' : 'narrativeChinese'
  const opening = language === 'en' ? selected.value.openingEnglish : selected.value.openingChinese
  return [opening, ...(selected.value.turns || []).map(turn => turn.assistant?.[key]).filter(Boolean)].join('\n\n')
}
async function load() {
  loading.value = true; error.value = ''
  try { const data = await userStorySubmissions.list(status.value); submissions.value = data.list || []; selected.value = submissions.value[0] || null }
  catch (e) { error.value = e.message || '投稿读取失败' }
  finally { loading.value = false }
}
async function approve() {
  if (!selected.value || busy.value) return
  busy.value = true; error.value = ''
  try { const result = await userStorySubmissions.approve(selected.value.id); selected.value = result; await load() }
  catch (e) { error.value = e.message || '发布失败' }
  finally { busy.value = false }
}
async function reject() {
  if (!selected.value || !feedback.value || busy.value) return
  busy.value = true; error.value = ''
  try { await userStorySubmissions.reject(selected.value.id, feedback.value); feedback.value = ''; await load() }
  catch (e) { error.value = e.message || '退回失败' }
  finally { busy.value = false }
}
watch(status, load)
onMounted(load)
</script>
