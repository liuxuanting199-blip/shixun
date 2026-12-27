<template>
  <AppLayout>
    <!-- Main Content -->
    <main
      class="profile-desktop flex-grow w-full max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop py-gutter flex flex-col gap-gutter"
    >
      <!-- Compact learner identity and next-step summary -->
      <header
        class="profile-hero relative w-full rounded-[24px] bg-surface-container-low border border-outline-variant overflow-hidden p-5 md:p-7 shadow-[0_8px_30px_rgba(0,0,0,0.06)] group"
      >
        <div
          class="absolute inset-0 bg-gradient-to-tr from-surface-container-low to-primary-fixed/30 pointer-events-none"
        ></div>
        <div class="relative z-10 flex flex-col lg:flex-row lg:items-center gap-5 w-full">
          <div
            class="w-24 h-24 rounded-full border-4 border-surface-container-lowest shadow-sm overflow-hidden flex-shrink-0"
          >
            <img
              :alt="`${displayName} 的头像`"
              class="w-full h-full object-cover"
              :src="avatarSrc"
              v-img-error:avatar
            />
          </div>
          <div class="flex-grow flex flex-col xl:flex-row xl:items-end xl:justify-between gap-4">
            <div>
              <h1
                class="font-h1 text-h1 text-on-surface mb-1 group-hover:text-primary transition-colors"
              >
                {{ displayName }}
              </h1>
              <div class="flex items-center gap-3 flex-wrap">
                <span
                  class="bg-primary/10 text-primary px-3 py-1 rounded-full font-label text-label flex items-center gap-1"
                >
                  <span class="material-symbols-outlined text-[16px]"
                    >school</span
                  >
                  {{ overview.cefrLevel || '未定级' }} 学习者
                </span>
                <span
                  class="text-on-surface-variant font-caption text-caption flex items-center gap-1"
                >
                  <span
                    class="material-symbols-outlined text-[16px] text-tertiary"
                    >local_fire_department</span
                  >
                  {{ overview.currentStreak || 0 }}天连续学习
                </span>
              </div>
            </div>
            <div class="flex flex-wrap items-center gap-2">
              <div class="profile-quick-stat"><strong>{{ overview.completedChapters || 0 }}</strong><span>已读章节</span></div>
              <div class="profile-quick-stat"><strong>{{ Number(overview.totalStudyHours || 0).toFixed(1) }}</strong><span>学习小时</span></div>
              <router-link
                to="/profile/edit"
                class="bg-surface-container-lowest border border-outline-variant text-on-surface px-4 h-10 inline-flex items-center justify-center rounded-[14px] font-label text-label hover:bg-surface-container hover:text-primary transition-colors shadow-sm"
              >
                编辑资料
              </router-link>
            </div>
          </div>
        </div>
      </header>

      <div v-if="loadError" class="profile-status" role="alert">
        <span class="material-symbols-outlined">cloud_off</span>
        <span>学习概览暂时未能更新，当前展示最近可用数据。</span>
        <button type="button" @click="reloadOverview">重试</button>
      </div>

      <!-- Bento Grid: Analytics -->
      <section class="profile-overview-grid grid grid-cols-1 md:grid-cols-12 gap-gutter">
        <!-- Stats Overview (5 cols, 2x2) -->
        <div class="md:col-span-5 grid grid-cols-2 gap-base h-full">
          <article
            v-for="stat in stats"
            :key="stat.label"
            class="profile-stat-card bg-surface-container-lowest border border-outline-variant rounded-[16px] p-4 flex flex-col justify-between shadow-[0_8px_30px_rgba(0,0,0,0.06)] hover:border-primary/50 transition-colors relative overflow-hidden"
          >
            <div
              v-if="stat.glow"
              class="absolute -right-4 -top-4 w-24 h-24 bg-primary-fixed/40 rounded-full blur-2xl pointer-events-none"
            ></div>
            <div
              class="flex justify-between items-start relative z-10"
            >
              <span
                class="material-symbols-outlined p-2 rounded-lg"
                :class="stat.iconClasses"
                >{{ stat.icon }}</span
              >
              <span
                v-if="stat.trend"
                class="text-tertiary text-label font-label bg-tertiary-fixed/30 px-2 py-0.5 rounded-full"
                >{{ stat.trend }}</span
              >
            </div>
            <div class="mt-4 relative z-10">
              <p
                class="text-on-surface-variant font-caption text-caption"
              >
                {{ stat.label }}
              </p>
              <p class="font-h2 text-h2 text-on-surface">
                <span>{{ stat.value }}</span>
                <span
                  v-if="stat.subValue"
                  class="text-h3 font-h3 text-on-surface-variant"
                  >{{ stat.subValue }}</span
                >
              </p>
            </div>
          </article>
        </div>

        <!-- Skills Radar (3 cols) -->
        <div
          class="profile-radar hidden md:col-span-3 bg-surface-container-lowest border border-outline-variant rounded-[24px] p-gutter shadow-[0_8px_30px_rgba(0,0,0,0.06)] md:flex flex-col items-center justify-center relative min-h-[300px]"
        >
          <h3
            class="font-section-title text-section-title text-on-surface self-start mb-4"
          >
            技能雷达
          </h3>
          <div class="relative w-48 h-48 mt-2">
            <svg
              class="w-full h-full overflow-visible"
              viewBox="0 0 100 100"
            >
              <polygon
                class="text-outline-variant"
                fill="none"
                points="50,10 90,50 50,90 10,50"
                stroke="currentColor"
                stroke-width="0.5"
              ></polygon>
              <polygon
                class="text-outline-variant"
                fill="none"
                points="50,30 70,50 50,70 30,50"
                stroke="currentColor"
                stroke-width="0.5"
              ></polygon>
              <line
                class="text-outline-variant"
                stroke="currentColor"
                stroke-width="0.5"
                x1="50"
                x2="50"
                y1="10"
                y2="90"
              ></line>
              <line
                class="text-outline-variant"
                stroke="currentColor"
                stroke-width="0.5"
                x1="10"
                x2="90"
                y1="50"
                y2="50"
              ></line>
              <polygon
                class="text-primary"
                fill="currentColor"
                fill-opacity="0.2"
                :points="radarPoints"
                stroke="currentColor"
                stroke-width="2"
              ></polygon>
              <circle v-for="(point, index) in radarPointList" :key="index" class="fill-primary" :cx="point.x" :cy="point.y" r="2"></circle>
            </svg>
            <span
              class="absolute -top-4 left-1/2 -translate-x-1/2 font-label text-label text-on-surface"
              >阅读</span
            >
            <span
              class="absolute top-1/2 -right-8 -translate-y-1/2 font-label text-label text-on-surface"
              >听力</span
            >
            <span
              class="absolute -bottom-4 left-1/2 -translate-x-1/2 font-label text-label text-on-surface"
              >写作</span
            >
            <span
              class="absolute top-1/2 -left-8 -translate-y-1/2 font-label text-label text-on-surface"
              >口语</span
            >
          </div>
        </div>

        <!-- AI Learning Report (4 cols) -->
        <article
          class="profile-insight md:col-span-4 bg-secondary text-on-secondary rounded-[24px] p-gutter shadow-[0_8px_30px_rgba(0,0,0,0.06)] relative overflow-hidden flex flex-col justify-between group"
        >
          <div
            class="absolute -right-12 -top-12 w-40 h-40 bg-secondary-fixed/30 rounded-full blur-3xl group-hover:scale-110 transition-transform duration-700 pointer-events-none"
          ></div>
          <div class="relative z-10">
            <div class="flex items-center gap-2 mb-4">
              <span class="material-symbols-outlined text-secondary-fixed"
                >auto_awesome</span
              >
              <h3 class="font-section-title text-section-title text-secondary-fixed">
                Spark AI 洞察
              </h3>
            </div>
            <p
              class="font-body text-body text-on-secondary/90 leading-relaxed"
            >
              {{ learningInsight }}
            </p>
          </div>
          <div class="mt-6 pt-4 border-t border-on-secondary/20 relative z-10">
            <p
              class="font-label text-label text-secondary-fixed mb-2 uppercase tracking-wider"
            >
              建议路线
            </p>
            <button
              class="w-full bg-surface-container-lowest text-secondary h-[48px] rounded-[14px] font-label text-label flex items-center justify-center gap-2 hover:bg-surface transition-colors shadow-sm"
              @click="$router.push({ path: '/story-center', query: { intent: insightIntent } })"
            >
              {{ insightActionLabel }}
              <span class="material-symbols-outlined text-[18px]"
                >arrow_forward</span
              >
            </button>
          </div>
        </article>
      </section>

      <!-- Diagnostic Shortcut -->
      <router-link
        to="/diagnostic"
        class="bg-gradient-to-br from-primary to-secondary rounded-[24px] p-6 text-white hover:shadow-[0_8px_30px_rgba(38,80,207,0.35)] transition-all group block"
      >
        <div class="flex items-center gap-4">
          <div
            class="w-12 h-12 rounded-xl bg-white/15 flex items-center justify-center flex-shrink-0"
          >
            <span class="material-symbols-outlined text-[26px]">tune</span>
          </div>
          <div class="flex-1 min-w-0">
            <h3 class="font-h3 text-h3 font-semibold">能力诊断</h3>
            <p class="font-caption text-caption opacity-90 mt-0.5">
              12 道题约 5 分钟,基于真实故事片段,自适应 CEFR
            </p>
          </div>
          <span
            class="material-symbols-outlined text-[28px] opacity-80 group-hover:opacity-100 group-hover:translate-x-1 transition-all"
            >arrow_forward</span
            >
        </div>
      </router-link>

      <!-- Learning Heatmap -->
      <section
        class="hidden bg-surface-container-lowest border border-outline-variant rounded-[24px] p-gutter shadow-[0_8px_30px_rgba(0,0,0,0.06)] overflow-x-auto md:block"
      >
        <div class="flex justify-between items-center mb-6 min-w-[600px]">
          <h3 class="font-section-title text-section-title text-on-surface">
            一致性热力图
          </h3>
          <div
            class="flex items-center gap-2 font-caption text-caption text-on-surface-variant"
          >
            <span>少</span>
            <div class="w-3 h-3 rounded-sm bg-surface-variant"></div>
            <div class="w-3 h-3 rounded-sm bg-primary/20"></div>
            <div class="w-3 h-3 rounded-sm bg-primary/50"></div>
            <div class="w-3 h-3 rounded-sm bg-primary/80"></div>
            <div class="w-3 h-3 rounded-sm bg-primary"></div>
            <span>多</span>
          </div>
        </div>
        <div class="flex gap-1 min-w-[700px]">
          <div
            class="flex flex-col gap-1 pr-2 text-[10px] text-on-surface-variant justify-around h-[100px]"
          >
            <span>周一</span>
            <span>周三</span>
            <span>周五</span>
          </div>
          <div class="flex gap-1">
            <div
              v-for="(week, wIdx) in heatmapWeeks"
              :key="wIdx"
              class="flex flex-col gap-1"
            >
              <div
                v-for="(cell, dIdx) in week"
                :key="dIdx"
                class="w-3 h-3 rounded-[2px] cursor-pointer transition-transform hover:scale-110"
                :class="cell.color"
                :title="`Week ${wIdx + 1}, Day ${dIdx + 1}`"
              ></div>
            </div>
          </div>
        </div>
      </section>

      <!-- Story Collection Shelf -->
      <section class="hidden md:block">
        <h3 class="font-section-title text-section-title text-on-surface mb-4">
          已完成系列
        </h3>
        <div
          class="flex gap-4 overflow-x-auto pb-4 snap-x snap-mandatory"
          style="scrollbar-width: thin"
        >
          <article
            v-for="story in stories"
            :key="story.id"
            class="min-w-[280px] bg-surface-container-lowest border border-outline-variant rounded-[16px] p-4 shadow-[0_8px_30px_rgba(0,0,0,0.06)] snap-start flex-shrink-0 hover:border-primary transition-colors cursor-pointer group"
          >
            <div
              class="h-32 rounded-[12px] bg-surface-container mb-4 overflow-hidden relative"
            >
              <img
                :alt="story.title"
                class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                :src="story.cover"
                v-img-error:story
              />
              <div
                class="absolute top-2 right-2 bg-surface-container-lowest/90 backdrop-blur-sm rounded-full p-1"
              >
                <span class="material-symbols-outlined text-tertiary text-[18px]"
                  >check_circle</span
                >
              </div>
            </div>
            <h4 class="font-h3 text-h3 text-on-surface mb-1">
              {{ story.title }}
            </h4>
            <p
              class="font-caption text-caption text-on-surface-variant flex justify-between items-center"
            >
              <span>{{ story.progress }}</span>
              <span class="text-primary font-label text-label">复习</span>
            </p>
          </article>
          <router-link
            to="/story-center"
            class="min-w-[280px] bg-surface-container border border-outline-variant border-dashed rounded-[16px] p-4 shadow-sm snap-start flex-shrink-0 flex items-center justify-center hover:bg-surface-container-high transition-colors"
          >
            <div class="text-center">
              <span class="material-symbols-outlined text-4xl text-on-surface-variant mb-2"
                >library_add</span
              >
              <p class="font-label text-label text-on-surface-variant">
                探索新故事
              </p>
            </div>
          </router-link>
        </div>
      </section>

      <!-- Vocabulary Notebook Entry -->
      <router-link
        to="/notebook"
        class="bg-surface-container-lowest border border-outline-variant rounded-[24px] p-gutter shadow-[0_8px_30px_rgba(0,0,0,0.06)] hover:border-primary transition-colors cursor-pointer group block"
      >
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-4">
            <div
              class="w-12 h-12 bg-primary/10 rounded-[12px] flex items-center justify-center text-primary"
            >
              <span class="material-symbols-outlined text-3xl">auto_stories</span>
            </div>
            <div>
              <h3 class="font-section-title text-section-title text-on-surface">
                我的生词本
              </h3>
              <p class="font-caption text-caption text-on-surface-variant">
                查看所有收藏的单词与例句
              </p>
            </div>
          </div>
          <div
            class="flex items-center gap-2 text-primary font-label text-label"
          >
            <span>进入</span>
            <span
              class="material-symbols-outlined group-hover:translate-x-1 transition-transform"
              >arrow_forward</span
            >
          </div>
        </div>
      </router-link>

      <section class="profile-bottom-grid grid grid-cols-1 lg:grid-cols-2 gap-gutter">
        <article class="bg-surface-container-lowest border border-outline-variant rounded-[24px] p-gutter shadow-[0_8px_30px_rgba(0,0,0,0.06)]">
          <div class="flex items-start justify-between gap-4"><div><p class="text-[11px] font-bold tracking-[.14em] text-primary">LEARNING RHYTHM</p><h3 class="mt-2 font-section-title text-section-title text-on-surface">学习计划</h3></div><router-link to="/profile/edit" class="h-9 rounded-full border border-primary/20 px-4 inline-flex items-center text-sm font-semibold text-primary hover:bg-primary/5 transition-colors">调整计划</router-link></div>
          <div class="mt-7 grid grid-cols-3 gap-3"><div class="rounded-2xl bg-primary/5 p-4"><p class="text-xs text-on-surface-variant">每日目标</p><strong class="mt-2 block text-xl text-primary">{{ dailyGoal }}<small class="ml-1 text-xs font-medium">分钟</small></strong></div><div class="rounded-2xl bg-secondary/5 p-4"><p class="text-xs text-on-surface-variant">每周节奏</p><strong class="mt-2 block text-xl text-secondary">{{ weeklyGoal }}<small class="ml-1 text-xs font-medium">天</small></strong></div><div class="rounded-2xl bg-accent-fixed p-4"><p class="text-xs text-on-surface-variant">连续目标</p><strong class="mt-2 block text-xl text-accent">{{ streakGoal }}<small class="ml-1 text-xs font-medium">天</small></strong></div></div>
          <div class="mt-6 pt-4 border-t border-outline-variant"><div class="flex items-center justify-between mb-3"><span class="text-sm text-on-surface-variant">今天的学习进度</span><strong class="text-sm text-primary">{{ overview.todayStudyMinutes || 0 }}/{{ dailyGoal }} 分钟</strong></div><div class="h-2 overflow-hidden rounded-full bg-surface-variant"><div class="h-full rounded-full bg-primary transition-all duration-500" :style="{ width: Math.min(100, ((overview.todayStudyMinutes || 0) / dailyGoal) * 100) + '%' }"></div></div></div>
        </article>
        <article class="profile-membership-card rounded-[24px] p-gutter text-white shadow-[0_12px_34px_rgba(70,52,157,.20)] relative overflow-hidden"><div class="absolute -right-10 -top-10 h-40 w-40 rounded-full bg-white/10 blur-2xl"></div><div class="relative z-10 flex h-full flex-col"><div class="flex items-start justify-between gap-4"><div><p class="text-[11px] font-bold tracking-[.14em] text-white/65">SPARK MEMBERSHIP</p><h3 class="mt-2 font-section-title text-section-title">{{ membershipTitle }}</h3></div><span class="material-symbols-outlined rounded-xl bg-white/12 p-2">workspace_premium</span></div><p class="mt-4 max-w-[430px] text-sm leading-6 text-white/80">{{ membershipDescription }}</p><router-link to="/membership" class="mt-auto pt-6 inline-flex items-center gap-2 text-sm font-semibold text-white hover:text-white/75 transition-colors">{{ membershipAction }} <span class="material-symbols-outlined text-[18px]">arrow_forward</span></router-link></div></article>
      </section>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'
import { user as userApi } from '@/api'

const overview = reactive({
  username: '', avatarUrl: '', cefrLevel: '', currentStreak: 0,
  totalStudyHours: 0, completedChapters: 0, vocabularyCount: 0,
  todayStudyMinutes: 0, profile: {}, completedStories: [], activity: [], practiceInsight: null,
})
const dailyGoal = ref(30)
const weeklyGoal = ref(5)
const streakGoal = ref(7)
const heatmapWeeks = ref([])
const loadError = ref(false)
const displayName = computed(() => overview.profile?.displayName || overview.username || '学习者')
const avatarSrc = computed(() => {
  if (overview.avatarUrl) return overview.avatarUrl
  const initial = (displayName.value.trim().slice(0, 1).toUpperCase() || 'L').replace(/[<>&]/g, '')
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="192" height="192" viewBox="0 0 192 192"><defs><linearGradient id="g" x1="0" x2="1" y1="0" y2="1"><stop stop-color="#8b7cf6"/><stop offset="1" stop-color="#c4b5fd"/></linearGradient></defs><rect width="192" height="192" rx="96" fill="url(#g)"/><text x="96" y="116" text-anchor="middle" font-family="Arial,sans-serif" font-size="78" font-weight="700" fill="white">${initial}</text></svg>`
  return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`
})

const skillValues = computed(() => [
  Number(overview.profile?.readingAbility || 0),
  Number(overview.profile?.listeningAbility || 0),
  Number(overview.profile?.writingAbility || 0),
  Number(overview.profile?.speakingAbility || 0),
])
const radarPointList = computed(() => [
  { x: 50, y: 50 - skillValues.value[0] * 0.4 },
  { x: 50 + skillValues.value[1] * 0.4, y: 50 },
  { x: 50, y: 50 + skillValues.value[2] * 0.4 },
  { x: 50 - skillValues.value[3] * 0.4, y: 50 },
])
const radarPoints = computed(() => radarPointList.value.map(point => `${point.x},${point.y}`).join(' '))
const learningInsight = computed(() => {
  if (overview.practiceInsight?.message) return overview.practiceInsight.message
  const names = ['阅读', '听力', '写作', '口语']
  const minimum = Math.min(...skillValues.value)
  if (skillValues.value.every(value => value === 0)) return '完成能力诊断和学习练习后，这里会根据真实记录生成个性化建议。'
  return `当前相对薄弱项是${names[skillValues.value.indexOf(minimum)]}，建议优先选择该技能的章节练习。`
})
const insightIntent = computed(() => overview.practiceInsight?.intent || 'reading')
const insightActionLabel = computed(() => overview.practiceInsight?.actionLabel || '开始阅读练习')
const hasPremium = computed(() => {
  const profile = overview.profile || {}
  const expiresAt = profile.subscriptionExpiresAt
  return String(profile.subscriptionType || '').toLowerCase() === 'premium'
    && (!expiresAt || new Date(expiresAt).getTime() > Date.now())
})
const membershipTitle = computed(() => hasPremium.value ? 'Spark 会员正在生效' : '解锁更完整的学习体验')
const membershipDescription = computed(() => hasPremium.value
  ? '你可以继续使用更高额度的 AI 深度反馈，并在每次练习后获得更完整的学习建议。'
  : '基础练习始终可用；升级后可获得更多口语与写作 AI 深度反馈，以及更充足的学习额度。')
const membershipAction = computed(() => hasPremium.value ? '查看会员权益' : '了解会员权益')

const stats = computed(() => [
  { label: '已读章节', value: overview.completedChapters || 0, icon: 'menu_book', iconClasses: 'text-primary bg-primary-fixed/50' },
  { label: '沉浸时长', value: Number(overview.totalStudyHours || 0).toFixed(1), icon: 'schedule', iconClasses: 'text-secondary bg-secondary-fixed/50' },
  { label: '核心词汇', value: Number(overview.vocabularyCount || 0).toLocaleString('zh-CN'), icon: 'sort_by_alpha', iconClasses: 'text-tertiary bg-tertiary-fixed/30' },
  { label: '预估水平', value: overview.cefrLevel || '-', icon: 'trending_up', iconClasses: 'text-primary bg-primary-fixed/50', glow: true },
])
const stories = computed(() => (overview.completedStories || []).map(story => ({
  ...story,
  cover: story.cover || '/story-placeholder.svg',
  progress: `${story.completedChapters}/${story.totalChapters} 章节`,
})))

const activityColor = (minutes) => {
  if (minutes >= 60) return 'bg-primary'
  if (minutes >= 30) return 'bg-primary/80'
  if (minutes >= 15) return 'bg-primary/50'
  if (minutes > 0) return 'bg-primary/20'
  return 'bg-surface-variant'
}
const buildHeatmap = (activity) => {
  const cells = activity.map(item => ({ ...item, color: activityColor(Number(item.minutes || 0)) }))
  const weeks = []
  for (let index = 0; index < cells.length; index += 7) weeks.push(cells.slice(index, index + 7))
  heatmapWeeks.value = weeks
}

const loadOverview = async () => {
  try {
    const data = await userApi.overview()
    Object.assign(overview, data || {})
    dailyGoal.value = data?.profile?.dailyStudyGoalMinutes || 30
    weeklyGoal.value = data?.profile?.weeklyStudyGoalDays || 5
    streakGoal.value = data?.profile?.streakGoalDays || 7
    buildHeatmap(data?.activity || [])
    loadError.value = false
  } catch (error) {
    loadError.value = true
    throw error
  }
}
const reloadOverview = () => loadOverview().catch(error => console.warn('[Profile] reload failed', error))

onMounted(() => reloadOverview())
</script>

<style scoped>
.profile-desktop { max-width: 1440px; padding-inline: clamp(20px, 4vw, 56px); background:radial-gradient(circle at 90% 4%, rgba(127,101,224,.09), transparent 26rem); }
.profile-hero { box-shadow:0 18px 46px rgba(45,32,100,.08); }
.profile-quick-stat { min-width:76px; display:flex; flex-direction:column; gap:2px; padding:8px 11px; border-radius:12px; background:rgba(255,255,255,.58); border:1px solid rgba(104,89,205,.12); }
.profile-quick-stat strong { color:#5546ad; font-size:18px; line-height:1; }
.profile-quick-stat span { color:#756f86; font-size:11px; }
.profile-stat-card { min-height:142px; transition:transform .22s ease, box-shadow .22s ease, border-color .22s ease; }
.profile-stat-card:hover { transform:translateY(-3px); box-shadow:0 16px 36px rgba(45,32,100,.10); }
.profile-radar, .profile-insight { transition:transform .24s ease, box-shadow .24s ease; }
.profile-radar:hover, .profile-insight:hover { transform:translateY(-2px); box-shadow:0 18px 38px rgba(45,32,100,.12); }
.profile-insight button { transition:transform .2s ease, box-shadow .2s ease, background-color .2s ease; }
.profile-insight button:hover { transform:translateY(-1px); box-shadow:0 8px 20px rgba(20,14,58,.18); }
.profile-membership-card { background:linear-gradient(135deg, #51418f 0%, #7665d6 58%, #9588ec 100%); transition:transform .24s ease, box-shadow .24s ease; }
.profile-membership-card:hover { transform:translateY(-3px); box-shadow:0 20px 42px rgba(70,52,157,.28); }
.profile-status { display:flex; align-items:center; gap:10px; padding:12px 16px; border:1px solid color-mix(in srgb, var(--md-sys-color-error, #ba1a1a) 22%, transparent); border-radius:14px; background:#fff8f6; color:#7f2018; font-size:14px; }
.profile-status button { margin-left:auto; color:var(--md-sys-color-primary, #6859cd); font-weight:650; }
@media (min-width: 1024px) {
  .profile-desktop :deep(.lg\\:sticky) { top: 92px; }
  .profile-hero { min-height:164px; }
  .profile-stat-card { min-height:154px; padding:20px; }
}
@media (max-width: 640px) {
  .profile-desktop { padding-inline:16px; }
  .profile-desktop header { height:auto; min-height:0; padding:20px; }
}
@media (prefers-reduced-motion: reduce) {
  .profile-stat-card, .profile-radar, .profile-insight, .profile-insight button, .profile-membership-card { transition:none; }
}
</style>
