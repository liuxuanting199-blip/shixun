<template>
  <AppLayout>
    <!-- Main Content -->
    <main
      class="story-center-page flex-grow w-full max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-8 py-6 md:py-10 space-y-9 md:space-y-12"
    >
      <!-- Header & Tags -->
      <header class="space-y-6">
        <div class="space-y-2">
          <h1 class="font-h1-mobile md:font-h1 text-h1-mobile md:text-h1 text-on-surface">
            我的世界
          </h1>
          <p class="font-body text-body text-on-surface-variant">
            在已审核的精选故事里继续，也可以让小镜陪你开启一段专属故事。
          </p>
        </div>
        <div class="flex flex-wrap gap-2"><router-link to="/story-create" class="inline-flex min-h-11 items-center justify-center gap-2 rounded-xl bg-[#7664ca] px-4 text-sm font-semibold text-white shadow-[0_8px_20px_rgba(103,83,190,.2)] hover:bg-[#6653b7]"><span class="material-symbols-outlined text-[18px]">auto_awesome</span>让小镜创作新故事</router-link><router-link to="/my-stories" class="inline-flex min-h-11 items-center justify-center gap-2 rounded-xl border border-[#e5def1] bg-white px-4 text-sm font-semibold text-[#5d4aa5] hover:bg-[#f8f6fc]"><span class="material-symbols-outlined text-[18px]">bookmarks</span>我的故事库</router-link></div>

        <!-- Tags -->
        <div
          class="flex gap-3 overflow-x-auto hide-scrollbar pb-2 pt-1 -mx-margin_mobile px-margin_mobile md:mx-0 md:px-0"
        >
          <button
            v-for="tag in tags"
            :key="tag"
            class="font-label text-label px-4 py-2 rounded-full whitespace-nowrap transition-colors"
            :class="
              tag === activeTag
                ? 'bg-primary/10 text-primary border border-primary/20 hover:bg-primary/20'
                : 'bg-surface-container text-on-surface-variant hover:bg-surface-container-high border border-transparent'
            "
            @click="activeTag = tag"
          >
            {{ tag }}
          </button>
        </div>
      </header>

      <!-- Loading state -->
      <div v-if="loading" class="flex items-center justify-center py-12">
        <div class="text-on-surface-variant flex items-center gap-2">
          <span class="w-5 h-5 border-2 border-primary/30 border-t-primary rounded-full animate-spin"></span>
          加载中...
        </div>
      </div>

      <!-- Error state -->
      <div v-else-if="errorMsg && storyList.length === 0" class="p-8 text-center">
        <div class="text-error mb-4">{{ errorMsg }}</div>
        <button @click="loadStories" class="px-4 py-2 bg-primary text-on-primary rounded-lg">
          重试
        </button>
      </div>

      <template v-else>
        <!-- Continue & Hero Section (Bento Grid) -->
        <section class="grid grid-cols-1 md:grid-cols-12 gap-6 md:gap-8">
          <!-- Continue Learning -->
          <div
            class="md:col-span-4 bento-card bg-surface-container-lowest rounded-[24px] p-6 flex flex-col justify-between relative overflow-hidden group"
          >
            <div class="absolute inset-0 bg-gradient-to-br from-transparent to-primary/5 opacity-50"></div>
            <div class="relative z-10 space-y-4">
              <div class="flex items-center gap-2 text-primary font-label text-label">
                <span class="material-symbols-outlined text-sm">play_circle</span>
                <span>{{ storyProgress?.hasProgress ? '继续学习' : '推荐故事' }}</span>
              </div>
              <div>
                <h3 class="font-h3 text-h3 text-on-surface mb-1">
                  {{ featuredStory?.title || '加载中...' }}
                </h3>
                <p class="font-caption text-caption text-on-surface-variant">
                  {{ featuredStory?.titleCn || '选择一本故事开始' }}
                </p>
              </div>
              <div class="space-y-4 pt-4">
                <div class="space-y-2">
                  <div class="flex justify-between font-label text-label">
                    <span class="text-on-surface-variant">故事学习进度</span>
                    <span class="text-primary font-bold">{{ storyProgress ? `${storyProgress.storyProgressPercentage}%` : '—' }}</span>
                  </div>
                  <div class="h-1.5 w-full bg-surface-variant rounded-full overflow-hidden">
                    <div
                      class="h-full bg-primary rounded-full"
                      :style="{ width: `${storyProgress?.storyProgressPercentage || 0}%` }"
                    ></div>
                  </div>
                </div>
                <div class="flex items-center justify-between w-full pt-2">
                  <div
                    v-for="(step, i) in flowSteps"
                    :key="i"
                    class="flex flex-col items-center gap-1"
                  >
                    <div
                      class="rounded-full flex items-center justify-center font-label text-[12px]"
                      :class="stepClass(step)"
                    >
                      <span v-if="step.done" class="material-symbols-outlined text-[14px]">check</span>
                      <span v-else-if="step.current" class="font-label text-[12px]">{{ step.num }}</span>
                      <span v-else-if="step.icon" class="material-symbols-outlined text-[14px]">{{ step.icon }}</span>
                      <span v-else>{{ step.num }}</span>
                    </div>
                    <span
                      class="font-label text-[10px]"
                      :class="step.current ? 'text-primary font-bold' : 'text-on-surface-variant'"
                    >{{ step.label }}</span>
                  </div>
                </div>
                <p class="font-caption text-caption text-on-surface-variant pt-2 flex items-center gap-1">
                  <span class="material-symbols-outlined text-[16px]">schedule</span>
                  预计 {{ featuredStory?.estimatedMinutes || 30 }} 分钟
                </p>
              </div>
            </div>
            <button
              type="button"
              @click.stop="continueLast"
              class="relative z-10 w-full mt-6 bg-primary text-on-primary font-label text-label h-12 rounded-[14px] hover:bg-primary-fixed-variant transition-colors flex items-center justify-center gap-2"
            >
              {{ storyProgress?.hasProgress ? '继续阅读' : '开始阅读' }}
              <span class="material-symbols-outlined text-lg">arrow_forward</span>
            </button>
          </div>

          <!-- Hero Feature -->
          <div
            v-if="featuredStory"
            class="md:col-span-8 bento-card rounded-[24px] overflow-hidden relative min-h-[360px] flex flex-col justify-end group cursor-pointer"
            @click.stop="openStory(featuredStory)"
          >
            <div class="absolute inset-0 z-0">
              <img
                v-if="featuredStory.coverImageUrl"
                class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-105"
                :src="featuredStory.coverImageUrl"
                :alt="featuredStory.title"
                v-img-error:story
              />
              <div v-else class="w-full h-full bg-gradient-to-br from-primary via-secondary to-tertiary"></div>
              <div class="absolute inset-0 bg-gradient-to-t from-on-background/90 via-on-background/40 to-transparent"></div>
            </div>
            <div class="relative z-10 p-6 md:p-8 space-y-4">
              <span class="bg-primary text-on-primary font-label text-label px-3 py-1 rounded-full inline-flex border border-primary-fixed-dim/30 backdrop-blur-sm">
                精选
              </span>
              <h2 class="font-h2 text-h2 text-surface-container-lowest max-w-lg">
                {{ featuredStory.title }}
              </h2>
              <p class="font-body text-body text-surface-variant max-w-md line-clamp-2">
                {{ featuredStory.description || '点击开始学习' }}
              </p>
              <div class="flex items-center gap-4 pt-2">
                <span class="flex items-center gap-1 font-caption text-caption text-surface-variant">
                  <span class="material-symbols-outlined text-sm">menu_book</span>
                  {{ featuredStory.totalChapters || 0 }} 章
                </span>
                <span class="flex items-center gap-1 font-caption text-caption text-surface-variant">
                  <span class="material-symbols-outlined text-sm">schedule</span>
                  {{ featuredStory.estimatedMinutes || 30 }} 分钟
                </span>
                <span
                  v-if="featuredStory.cefrLevel"
                  class="px-2 py-0.5 bg-secondary/80 backdrop-blur text-on-primary font-label text-[10px] rounded"
                >CEFR {{ featuredStory.cefrLevel }}</span>
              </div>
            </div>
          </div>

          <!-- 没有 featuredStory 时占位 -->
          <div
            v-else
            class="md:col-span-8 bento-card rounded-[24px] bg-surface-container-lowest flex items-center justify-center min-h-[360px]"
          >
            <div class="text-center">
              <span class="material-symbols-outlined text-6xl text-outline-variant">menu_book</span>
              <p class="mt-4 text-on-surface-variant">暂无精选故事, 请稍后再试</p>
            </div>
          </div>
        </section>

        <!-- Quick Skills Entry -->
        <section class="space-y-6">
          <div class="flex items-end justify-between gap-4">
            <div>
              <h2 class="font-h2 text-h2 text-on-surface">技能训练</h2>
              <p class="font-caption text-caption text-on-surface-variant mt-1">
                从故事章节进入阅读、听力、口语与写作训练。
              </p>
            </div>
            <router-link
              to="/library"
              class="font-caption text-caption text-primary hover:underline flex items-center gap-1"
            >
              查看全部
              <span class="material-symbols-outlined text-[16px]">arrow_forward</span>
            </router-link>
          </div>
          <div class="grid grid-cols-2 md:grid-cols-4 gap-4 md:gap-6">
            <button
              v-for="skill in skills"
              :key="skill.label"
              type="button"
              class="bento-card bg-surface-container-lowest rounded-[24px] p-6 flex flex-col gap-3 group text-left transition-all hover:shadow-md cursor-pointer"
              @click.stop="skillClick(skill)"
            >
              <div class="w-12 h-12 rounded-xl flex items-center justify-center" :class="skill.iconBg">
                <span class="material-symbols-outlined text-[26px]" :class="skill.iconColor">{{ skill.icon }}</span>
              </div>
              <div>
                <h3 class="font-h3 text-h3 text-on-surface">{{ skill.label }}</h3>
                <p class="font-caption text-caption text-on-surface-variant mt-1">{{ skill.desc }}</p>
              </div>
              <span class="material-symbols-outlined text-on-surface-variant group-hover:text-primary group-hover:translate-x-1 transition-all self-end">
                arrow_forward
              </span>
            </button>
          </div>
        </section>

        <!-- 推荐故事列表 -->
        <section class="space-y-6">
          <div class="flex items-end justify-between gap-4">
            <div>
              <h2 class="font-h2 text-h2 text-on-surface">为你推荐</h2>
              <p class="font-caption text-caption text-on-surface-variant mt-1">
                根据你的学习目标与兴趣挑选
              </p>
            </div>
            <router-link
              to="/library"
              class="font-caption text-caption text-primary hover:underline flex items-center gap-1"
            >
              全部故事
              <span class="material-symbols-outlined text-[16px]">arrow_forward</span>
            </router-link>
          </div>

          <!-- 空状态 -->
          <div v-if="filteredList.length === 0" class="text-center py-12 text-on-surface-variant">
            <span class="material-symbols-outlined text-6xl text-outline-variant">search_off</span>
            <p class="mt-4">当前分类下暂无故事</p>
            <button @click="activeTag = '全部'" class="mt-3 px-4 py-2 text-primary hover:underline">
              查看全部故事
            </button>
          </div>

          <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6">
            <article
              v-for="(story, index) in filteredList"
              :key="story.id"
              class="bento-card bg-surface-container-lowest rounded-[20px] md:rounded-[24px] overflow-hidden cursor-pointer group"
              :class="index < mobileVisibleCount ? '' : 'hidden md:block'"
              @click.stop="openStory(story)"
            >
              <div class="aspect-[16/8] md:aspect-[16/10] overflow-hidden relative bg-surface-container">
                <img
                  v-if="story.coverImageUrl"
                  class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                  :src="story.coverImageUrl"
                  :alt="story.title"
                  v-img-error:story
                />
                <div v-else class="w-full h-full bg-gradient-to-br from-primary to-secondary flex items-center justify-center">
                  <span class="material-symbols-outlined text-on-primary text-6xl">menu_book</span>
                </div>
                <div class="absolute top-3 left-3 flex items-center gap-2">
                  <span class="bg-primary text-on-primary font-label text-[11px] px-2.5 py-1 rounded-full">{{ story.cefrLevel }}</span>
                  <span class="bg-surface/90 backdrop-blur text-on-surface font-label text-[11px] px-2.5 py-1 rounded-full">{{ story.category }}</span>
                </div>
              </div>
              <div class="p-4 md:p-5 space-y-2">
                <h3 class="font-section-title text-section-title text-on-surface">{{ story.title }}</h3>
                <p class="font-caption text-caption text-on-surface-variant line-clamp-2">
                  {{ story.description }}
                </p>
                <div class="flex items-center justify-between pt-2">
                  <span class="flex items-center gap-1 font-label text-label text-on-surface-variant">
                    <span class="material-symbols-outlined text-[16px]">schedule</span>
                    {{ story.estimatedMinutes || 30 }} 分钟
                  </span>
                  <span class="text-primary font-label text-label font-bold flex items-center gap-1 group-hover:gap-2 transition-all">
                    开始
                    <span class="material-symbols-outlined text-[16px]">arrow_forward</span>
                  </span>
                </div>
              </div>
            </article>
          </div>
          <button
            v-if="mobileVisibleCount < filteredList.length"
            type="button"
            class="mx-auto flex min-h-11 w-full max-w-xs items-center justify-center gap-2 rounded-xl border border-[#ded6f2] bg-white px-4 text-sm font-semibold text-primary md:hidden"
            @click="showMoreStories"
          >
            加载更多故事 <span class="material-symbols-outlined text-[18px]">expand_more</span>
          </button>
        </section>
      </template>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import { stories as storiesApi, learning as learningApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'
import { getVisibleMobileCount } from '@/utils/storyCenterMobile'

const router = useRouter()

const tags = ['全部', '经典', '商务', '校园', '科幻', '日常']
const activeTag = ref('全部')
const mobileVisibleCount = ref(3)

const flowSteps = computed(() => {
  const data = storyProgress.value
  const definitions = [
    { label: '阅读', num: '1', key: 'readingCompleted' },
    { label: '听力', num: '2', key: 'listeningCompleted' },
    { label: '口语', num: '3', key: 'speakingCompleted' },
    { label: '写作', num: '4', key: 'writingCompleted' },
  ]
  const next = data ? definitions.findIndex(step => !data[step.key]) : -1
  return [...definitions.map((step, i) => ({ ...step, done: Boolean(data?.[step.key]), current: i === next })),
    { label: '完成', icon: 'sports_score', done: Boolean(data) && next === -1 }]
})

const skills = [
  { label: '阅读', desc: '沉浸式剧情阅读', icon: 'auto_stories', iconBg: 'bg-primary-fixed', iconColor: 'text-primary' },
  { label: '听力', desc: 'AI 实时评测', icon: 'headphones', iconBg: 'bg-secondary/10', iconColor: 'text-secondary' },
  { label: '口语', desc: '开口即得反馈', icon: 'record_voice_over', iconBg: 'bg-tertiary/10', iconColor: 'text-tertiary' },
  { label: '写作', desc: 'AI 智能批改', icon: 'edit_note', iconBg: 'bg-amber-500/10', iconColor: 'text-amber-600' },
]

const storyList = ref([])
const storyProgress = ref(null)
let progressRequest = 0
const loading = ref(false)
const errorMsg = ref('')
const featuredStory = computed(() => storyList.value[0] || null)

const categoryMap = {
  '全部': null,
  '经典': 'classic',
  '商务': 'business',
  '校园': 'campus',
  '旅行': 'travel',
  '科幻': 'sci-fi',
  '日常': 'dining',
  '学术': 'academic',
  '酒店': 'hotel',
  '餐饮': 'dining',
}

const coverPool = [
  'https://images.unsplash.com/photo-1686315179231-f63e5c8d6d06?auto=format&fit=crop&w=1600&q=80',
  'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=1600&q=80',
  'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=1600&q=80',
  'https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=1600&q=80',
]
const coverFor = (id) => coverPool[Number(id || 0) % coverPool.length]

const loadStories = async () => {
  // Discard responses for an older category selection.
  const version = ++progressRequest
  if (storyList.value.length === 0) loading.value = true
  errorMsg.value = ''
  try {
    const params = { pageSize: 12 }
    const cat = categoryMap[activeTag.value]
    if (cat) params.category = cat
    const data = await storiesApi.list(params)
    if (version !== progressRequest) return
    storyList.value = (data?.list || []).map(story => ({ ...story, coverImageUrl: story.coverImageUrl || coverFor(story.id) }))
    storyProgress.value = null
    if (storyList.value[0] && localStorage.getItem('lexical_token')) {
      try {
        const progress = await learningApi.progress(storyList.value[0].id)
        if (version === progressRequest) storyProgress.value = progress
      } catch (error) {
        console.warn('[StoryCenter] 学习进度加载失败:', error)
      }
    }
  } catch (e) {
    if (version === progressRequest) {
      errorMsg.value = e.message || '加载失败'
      storyList.value = []
    }
  } finally {
    if (version === progressRequest) loading.value = false
  }
}

const filteredList = computed(() => {
  if (activeTag.value === '全部') return storyList.value
  const cat = categoryMap[activeTag.value]
  return storyList.value.filter(s => s.category === cat)
})

/**
 * 关键修复: 直接用 storyId 跳转到故事详情, 不再循环所有 stories 调 API
 * 这样能解决"点不进去"的 bug
 */
const openStory = (story) => {
  if (!story || !story.id) {
    console.warn('StoryCenter: invalid story', story)
    return
  }
  router.push(`/story/${story.id}`)
}

/**
 * 技能点击 - 跳转到第一本故事的阅读/听力/口语/写作
 * 修复: 不再循环 stories 调 detail API, 而是直接用第一本故事的 ID 跳到 Reading 列表
 */
const skillClick = async (skill) => {
  if (storyList.value.length === 0) {
    errorMsg.value = '暂无故事, 请稍后再试'
    return
  }
  const targetStory = storyList.value[0]
  router.push(`/story/${targetStory.id}?intent=${encodeURIComponent(skill.label)}`)
}

// 继续阅读 - 跳到第一本故事
const continueLast = () => {
  if (storyList.value.length > 0) {
    openStory(storyList.value[0])
  } else {
    errorMsg.value = '暂无故事, 请稍后再试'
  }
}

// 不再每 30 秒全量拉列表：仅在页面重新可见时刷新一次。
const refreshIfVisible = () => {
  if (document.visibilityState === 'visible') loadStories()
}

onMounted(() => {
  loadStories()
  document.addEventListener('visibilitychange', refreshIfVisible)
})
onBeforeUnmount(() => {
  document.removeEventListener('visibilitychange', refreshIfVisible)
})
const showMoreStories = () => {
  mobileVisibleCount.value = getVisibleMobileCount({
    action: 'more', current: mobileVisibleCount.value, total: filteredList.value.length,
  })
}

watch(activeTag, () => {
  mobileVisibleCount.value = getVisibleMobileCount({ action: 'reset', current: mobileVisibleCount.value, total: Number.MAX_SAFE_INTEGER })
  loadStories()
})

const stepClass = (s) => {
  if (s.done) return 'w-6 h-6 bg-primary text-on-primary'
  if (s.current) return 'w-6 h-6 bg-primary text-on-primary ring-4 ring-primary-fixed-dim/30'
  return 'w-6 h-6 bg-surface-variant text-on-surface-variant'
}
</script>
