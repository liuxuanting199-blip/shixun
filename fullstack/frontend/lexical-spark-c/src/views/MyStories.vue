<template>
  <AppLayout>
    <main class="mx-auto min-h-[70vh] max-w-[1200px] px-4 py-6 sm:px-6 md:py-9 lg:px-8">
      <header class="mb-7 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between"><div><p class="text-[10px] font-bold tracking-[.15em] text-primary">你的创作空间</p><h1 class="mt-2 text-2xl font-bold tracking-tight text-on-surface sm:text-3xl">我的故事库</h1><p class="mt-2 text-sm leading-6 text-on-surface-variant">新故事默认仅自己可见。你可以继续创作、删除，或申请公开并交由管理员审核。</p></div><router-link to="/story-create" class="inline-flex h-11 items-center justify-center gap-2 rounded-xl bg-primary px-4 text-sm font-semibold text-white"><span class="material-symbols-outlined text-lg">auto_awesome</span>创作新故事</router-link></header>
      <div v-if="error" class="mb-4 rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700">{{ error }}</div>
      <div v-if="loading" class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3"><div v-for="n in 3" :key="n" class="h-52 animate-pulse rounded-2xl bg-[#f2eff8]" /></div>
      <section v-else-if="!stories.length" class="grid min-h-[340px] place-items-center rounded-3xl border border-dashed border-[#ddd6eb] bg-white px-5 text-center"><div><XiaojingOrb :size="94" state="curious" class="mx-auto"/><h2 class="mt-4 text-lg font-bold text-on-surface">故事库还空着</h2><p class="mt-2 text-sm text-on-surface-variant">和小镜一起创作的故事会保存在这里，只有你能看到。</p><router-link to="/story-create" class="mt-5 inline-flex h-10 items-center rounded-xl bg-primary px-4 text-sm font-semibold text-white">开始创作</router-link></div></section>
      <section v-else class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        <article v-for="story in stories" :key="story.id" class="flex min-w-0 flex-col rounded-[22px] border border-[#e8e1f5] bg-white p-5 shadow-[0_10px_30px_rgba(50,37,94,.04)]">
          <div class="flex items-start justify-between gap-3"><div class="min-w-0"><span class="rounded-full px-2.5 py-1 text-[10px] font-bold" :class="statusClass(story.status)">{{ statusLabel(story.status) }}</span><h2 class="mt-3 truncate text-lg font-bold text-on-surface">{{ story.titleCn }}</h2><p class="mt-1 truncate text-xs text-on-surface-variant">{{ story.title }}</p></div><span class="shrink-0 rounded-lg bg-[#f5f2fc] px-2 py-1 text-[10px] font-bold text-primary">{{ story.cefrLevel }}</span></div>
          <p class="mt-3 line-clamp-3 min-h-[66px] text-sm leading-[1.6] text-on-surface-variant">{{ story.premise }}</p>
          <p class="mt-3 text-[11px] text-[#9690a3]">{{ themeLabel(story.theme) }} · 更新于 {{ date(story.updatedAt) }}</p>
          <p v-if="story.reviewFeedback" class="mt-3 rounded-xl bg-rose-50 px-3 py-2 text-xs leading-5 text-rose-700">管理员建议：{{ story.reviewFeedback }}</p>
          <div class="mt-auto flex flex-wrap gap-2 pt-5">
            <button v-if="['private','rejected'].includes(story.status)" class="h-9 flex-1 rounded-xl bg-primary px-3 text-xs font-semibold text-white" @click="router.push(`/ai-story/${story.id}`)">继续故事</button>
            <a v-if="story.status === 'published'" :href="`/story/${story.publishedStoryId}`" class="inline-flex h-9 flex-1 items-center justify-center rounded-xl bg-primary px-3 text-xs font-semibold text-white">查看公开版</a>
            <button v-if="['private','rejected'].includes(story.status) && story.completed" class="h-9 rounded-xl border border-[#e5def1] px-3 text-xs font-semibold text-primary" @click="submit(story)">{{ story.status === 'rejected' ? '修改后重提审核' : '申请公开' }}</button>
            <span v-if="['private','rejected'].includes(story.status) && !story.completed" class="flex h-9 flex-1 items-center justify-center rounded-xl bg-[#f8f6fc] px-2 text-center text-[11px] text-on-surface-variant">完成故事后可申请公开</span>
            <button v-if="['private','rejected'].includes(story.status)" class="grid h-9 w-9 place-items-center rounded-xl border border-rose-100 text-rose-600 hover:bg-rose-50 disabled:cursor-not-allowed disabled:opacity-45" :title="deletingStoryId === story.id ? '删除中' : '删除故事'" :aria-label="deletingStoryId === story.id ? '删除中' : '删除故事'" :disabled="deletingStoryId === story.id" @click="remove(story)"><span class="material-symbols-outlined text-lg">{{ deletingStoryId === story.id ? 'progress_activity' : 'delete' }}</span></button>
            <span v-if="story.status === 'pending_review'" class="flex h-9 flex-1 items-center justify-center rounded-xl bg-amber-50 text-xs font-semibold text-amber-700">已提交，等待审核</span>
          </div>
        </article>
      </section>
      <div v-if="consentStory" class="fixed inset-0 z-[100] grid place-items-center bg-[#211b32]/40 p-4" @click.self="consentStory=null"><section class="w-full max-w-lg rounded-3xl bg-white p-5 shadow-2xl sm:p-7"><p class="text-xs font-bold tracking-wide text-primary">申请公开</p><h2 class="mt-2 text-xl font-bold text-on-surface">确认提交「{{ consentStory.titleCn }}」？</h2><p class="mt-3 text-sm leading-6 text-on-surface-variant">管理员会审核故事正文。审核通过后，这段故事将进入公开故事库，其他用户可以阅读。私人对话和个人回答不会公开。</p><label class="mt-5 flex items-start gap-3 rounded-2xl bg-[#f8f6fc] p-4 text-xs leading-5 text-on-surface-variant"><input v-model="consent" type="checkbox" class="mt-1 accent-[#7664ca]"><span>我确认拥有提交内容的公开权利，并同意管理员审核及在平台公开通过的故事。</span></label><div class="mt-5 flex justify-end gap-2"><button class="h-10 rounded-xl border border-[#e5def1] px-4 text-sm" @click="consentStory=null">取消</button><button class="h-10 rounded-xl bg-primary px-4 text-sm font-semibold text-white disabled:opacity-45" :disabled="!consent || submitting" @click="confirmSubmit">{{ submitting ? '提交中…' : '提交审核' }}</button></div></section></div>
    </main>
  </AppLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { userStories } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import XiaojingOrb from '@/components/xiaojing/XiaojingOrb.vue'

const router = useRouter(); const stories = ref([]); const loading = ref(true); const error = ref(''); const consentStory = ref(null); const consent = ref(false); const submitting = ref(false); const deletingStoryId = ref(null)
const themeNames = { campus: '校园日常', interview: '求职面试', workplace: '职场协作', travel: '旅行应急', social: '日常社交', world: '世界观察' }
const statusLabel = value => ({ private: '仅自己可见', pending_review: '审核中', rejected: '已退回', published: '已公开' })[value] || '私人故事'
const statusClass = value => ({ private: 'bg-[#f1edfc] text-[#6653b7]', pending_review: 'bg-amber-50 text-amber-700', rejected: 'bg-rose-50 text-rose-700', published: 'bg-emerald-50 text-emerald-700' })[value] || 'bg-slate-50 text-slate-600'
const themeLabel = value => themeNames[value] || value
const date = value => value ? new Date(value).toLocaleDateString('zh-CN') : '—'
async function load() { loading.value = true; try { const data = await userStories.list(); stories.value = data?.list || [] } catch (e) { error.value = e.message || '故事库加载失败' } finally { loading.value = false } }
function submit(story) { consentStory.value = story; consent.value = false }
async function confirmSubmit() { if (!consentStory.value || !consent.value || submitting.value) return; submitting.value = true; error.value = ''; try { await userStories.submit(consentStory.value.id, true); consentStory.value = null; await load() } catch (e) { error.value = e.message || '投稿失败' } finally { submitting.value = false } }
async function remove(story) { if (deletingStoryId.value !== null || !window.confirm(`确定删除「${story.titleCn}」吗？此操作无法撤销。`)) return; deletingStoryId.value = story.id; error.value = ''; try { await userStories.remove(story.id); stories.value = stories.value.filter(item => item.id !== story.id) } catch (e) { error.value = e.message || '删除失败，请刷新故事库后重试' } finally { deletingStoryId.value = null } }
onMounted(load)
</script>
