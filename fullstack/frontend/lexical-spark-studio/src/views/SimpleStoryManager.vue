<template>
  <StudioLayout>
    <main class="pt-8 max-w-page_max_width mx-auto px-6 lg:px-10 pb-10">
      <header class="flex items-center justify-between mb-8">
        <div>
          <h1 class="text-h1 text-on-surface">故事资源管理</h1>
          <p class="text-on-surface-variant">上传故事封面图与各章节音频</p>
        </div>
        <div class="flex gap-3">
          <button
            @click="loadData"
            class="h-11 px-4 bg-surface-container-low text-on-surface rounded-button flex items-center gap-2 hover:bg-surface-container transition-all"
          >
            <span class="material-symbols-outlined">refresh</span>
            刷新
          </button>
        </div>
      </header>

      <!-- Loading -->
      <div v-if="loading" class="text-center py-12 text-on-surface-variant">
        加载中...
      </div>

      <!-- Story Cards -->
      <section v-else class="space-y-6">
        <article
          v-for="story in stories"
          :key="story.id"
          class="bg-white rounded-card border border-outline-variant/30 shadow-sm p-6"
        >
          <header class="flex items-start justify-between mb-4">
            <div>
              <h2 class="text-section-title font-bold">{{ story.titleCn || story.title }}</h2>
              <p class="text-caption text-on-surface-variant mt-1">
                {{ story.title }} · ID {{ story.id }} · {{ story.cefrLevel }} · {{ story.totalChapters }} 章
              </p>
            </div>
            <span
              class="px-3 py-1 rounded-full text-label font-bold"
              :class="statusClass(story.status)"
            >{{ statusLabel(story.status) }}</span>
          </header>

          <!-- Cover Image -->
          <div class="mb-4">
            <label class="block text-label font-medium text-on-surface-variant mb-2">故事封面图</label>
            <div class="flex items-start gap-4">
              <div class="w-32 h-44 bg-surface-container-low rounded-card overflow-hidden flex-shrink-0 border border-outline-variant/30">
                <img
                  v-if="story.coverImageUrl"
                  :src="story.coverImageUrl"
                  class="w-full h-full object-cover"
                />
                <div v-else class="w-full h-full flex items-center justify-center text-outline">
                  <span class="material-symbols-outlined text-4xl">image</span>
                </div>
              </div>
              <div class="flex-1">
                <input
                  type="file"
                  accept="image/jpeg,image/png,image/webp,image/gif"
                  @change="(e) => uploadCover(story, e)"
                  class="block w-full text-label text-on-surface-variant file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:bg-primary file:text-white hover:file:brightness-110 cursor-pointer"
                />
                <p class="text-caption text-on-surface-variant mt-2">
                  支持 JPG/PNG/WebP，单张最大 10MB
                </p>
              </div>
            </div>
          </div>

          <!-- Chapters -->
          <div>
            <label class="block text-label font-medium text-on-surface-variant mb-2">章节音频</label>
            <div class="space-y-2">
              <div
                v-for="ch in story.chapters"
                :key="ch.id"
                class="flex items-center gap-3 p-3 bg-surface-container-low rounded-button"
              >
                <span class="font-label text-label text-on-surface-variant w-16 flex-shrink-0">
                  Ch{{ ch.chapterNumber }}
                </span>
                <span class="flex-1 text-body text-on-surface truncate">{{ ch.title }}</span>
                <audio
                  v-if="ch.audioUrl"
                  :src="ch.audioUrl"
                  controls
                  class="h-8 w-32 flex-shrink-0"
                />
                <span
                  v-else
                  class="text-caption text-outline italic flex-shrink-0"
                >未上传音频</span>
                <label
                  class="h-9 px-3 bg-primary text-white rounded-button cursor-pointer flex items-center gap-1 hover:brightness-110 transition-all text-label flex-shrink-0"
                >
                  <span class="material-symbols-outlined text-[16px]">upload_file</span>
                  {{ ch.audioUrl ? '替换' : '上传' }}
                  <input
                    type="file"
                    accept="audio/mp3,audio/mpeg,audio/wav,audio/ogg,audio/m4a"
                    class="hidden"
                    @change="(e) => uploadChapterAudio(story, ch, e)"
                  />
                </label>
              </div>
            </div>
            <p class="text-caption text-on-surface-variant mt-2">
              支持 MP3/WAV/OGG/M4A，最大 10MB。用户端会用此音频代替 TTS 朗读
            </p>
          </div>
        </article>

        <div v-if="!stories.length" class="text-center py-12 text-on-surface-variant">
          暂无故事数据
        </div>
      </section>

      <!-- Toast Notification -->
      <transition>
        <div
          v-if="toast.text"
          class="fixed bottom-6 left-1/2 -translate-x-1/2 px-5 py-3 rounded-full shadow-lg z-50"
          :class="toast.type === 'success' ? 'bg-emerald-600 text-white' : 'bg-error text-white'"
        >
          {{ toast.text }}
        </div>
      </transition>
    </main>
  </StudioLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import StudioLayout from '@/components/layout/StudioLayout.vue'
import { stories as storiesApi, upload, chapters as chaptersApi } from '@/api'

const loading = ref(false)
const stories = ref([])
const toast = ref({ text: '', type: 'success' })

function showToast(text, type = 'success') {
  toast.value = { text, type }
  setTimeout(() => { toast.value = { text: '', type: 'success' } }, 3000)
}

function statusLabel(s) {
  return { 0: '草稿', 1: '待审核', 2: '已发布', 3: '已下线' }[s] || '未知'
}
function statusClass(s) {
  return {
    0: 'bg-slate-100 text-slate-500',
    1: 'bg-orange-100 text-orange-600',
    2: 'bg-emerald-50 text-emerald-600',
    3: 'bg-rose-50 text-rose-500',
  }[s] || 'bg-slate-100 text-slate-500'
}

const loadData = async () => {
  loading.value = true
  try {
    const data = await storiesApi.list({ page: 1, pageSize: 50 })
    const list = data?.list || []
    // 并行拉每个故事的章节
    const storiesWithChapters = await Promise.all(list.map(async (s) => {
      try {
        const detail = await storiesApi.detail ? storiesApi.detail(s.id) : null
        return { ...s, chapters: detail?.chapters || [] }
      } catch {
        return { ...s, chapters: [] }
      }
    }))
    stories.value = storiesWithChapters
  } catch (e) {
    showToast('加载失败: ' + e.message, 'error')
  } finally {
    loading.value = false
  }
}

const uploadCover = async (story, event) => {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 10 * 1024 * 1024) {
    showToast('封面图不能超过 10MB', 'error')
    return
  }
  try {
    showToast('上传中...', 'success')
    const res = await upload.storyCover(file)
    const url = res.url || res.data?.url
    if (!url) throw new Error('未返回 URL')

    // 更新数据库
    await storiesApi.update(story.id, { coverImageUrl: url })
    story.coverImageUrl = url
    showToast('封面图上传成功')
  } catch (e) {
    showToast('上传失败: ' + e.message, 'error')
  } finally {
    event.target.value = ''
  }
}

const uploadChapterAudio = async (story, chapter, event) => {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 10 * 1024 * 1024) {
    showToast('音频不能超过 10MB', 'error')
    return
  }
  const rightsConfirmed = confirm('请确认该章节正文及本次音频均为原创或已获得合法授权，并允许平台和 AI 处理。')
  if (!rightsConfirmed) {
    event.target.value = ''
    return
  }
  try {
    showToast('上传中...', 'success')
    const res = await upload.listening(file)
    const url = res.url || res.data?.url
    if (!url) throw new Error('未返回 URL')

    // 更新章节的 audio_url
    await chaptersApi.upsert(story.id, chapter.id, {
      title: chapter.title,
      titleCn: chapter.titleCn,
      summary: chapter.summary,
      readingContentEn: chapter.readingContentEn,
      readingContentCn: chapter.readingContentCn,
      audioUrl: url,
      estimatedMinutes: chapter.estimatedMinutes,
      status: chapter.status,
      rightsConfirmed,
    })
    chapter.audioUrl = url
    showToast('音频上传成功')
  } catch (e) {
    showToast('上传失败: ' + e.message, 'error')
  } finally {
    event.target.value = ''
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.v-enter-active, .v-leave-active {
  transition: opacity 0.3s, transform 0.3s;
}
.v-enter-from, .v-leave-to {
  opacity: 0;
  transform: translateY(20px);
}
</style>
