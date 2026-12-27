<template>
  <AppLayout>
    <main class="flex-grow w-full px-margin_mobile md:px-margin_desktop py-gutter">
      <div class="max-w-content_max_width mx-auto flex flex-col gap-8">
        <!-- Hero Banner -->
        <section
          class="relative overflow-hidden rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-8 md:p-12"
          style="
            background: linear-gradient(135deg, #e8f0ff 0%, #f7e8ff 100%);
          "
        >
          <div
            class="absolute -right-16 -top-16 w-64 h-64 bg-primary/10 rounded-full blur-3xl pointer-events-none"
          ></div>
          <div
            class="absolute -left-12 -bottom-12 w-48 h-48 bg-secondary/10 rounded-full blur-3xl pointer-events-none"
          ></div>

          <div class="relative z-10 flex flex-col md:flex-row items-center gap-8">
            <div class="text-[80px] leading-none">🏆</div>
            <div class="flex-grow text-center md:text-left">
              <h1 class="font-h1 text-h1 text-on-surface">我的成就</h1>
              <p class="font-body text-body text-on-surface-variant mt-2">
                解锁徽章，记录你每一次成长。
              </p>
            </div>
            <div class="grid grid-cols-4 gap-3 md:gap-6">
              <div
                v-for="stat in heroStats"
                :key="stat.label"
                class="flex flex-col items-center gap-1"
              >
                <span class="font-h2 text-h2 text-primary">{{ stat.value }}</span>
                <span class="font-caption text-caption text-on-surface-variant">
                  {{ stat.label }}
                </span>
              </div>
            </div>
          </div>

          <!-- Progress to next level -->
          <div class="relative z-10 mt-8 flex flex-col gap-3">
            <div class="flex justify-between items-center">
              <p class="font-label text-label text-on-surface">
                距离下一等级还差
                <span class="text-primary font-bold">{{ xpToNext }} XP</span>
              </p>
              <p class="font-caption text-caption text-on-surface-variant">
                {{ currentXp }} / {{ nextLevelXp }} XP
              </p>
            </div>
            <div class="h-2 rounded-full bg-surface-container-lowest overflow-hidden">
              <div
                class="h-full bg-gradient-to-r from-primary to-secondary transition-all duration-700"
                :style="{ width: xpPercent + '%' }"
              ></div>
            </div>
          </div>
        </section>

        <!-- Recently Obtained -->
        <section v-if="recentBadges.length" class="flex flex-col gap-4">
          <div class="flex items-center justify-between">
            <h2 class="font-h2 text-h2 text-on-surface">近期获得</h2>
            <span class="font-caption text-caption text-on-surface-variant">
              最近 {{ recentBadges.length }} 个徽章
            </span>
          </div>
          <div class="flex gap-4 overflow-x-auto pb-4 snap-x snap-mandatory" style="scrollbar-width: thin">
            <article
              v-for="badge in recentBadges"
              :key="badge.id"
              class="min-w-[220px] bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-5 flex flex-col items-center text-center gap-3 snap-start flex-shrink-0 hover:border-primary transition-colors cursor-pointer group"
              @click="openBadge(badge)"
            >
              <div class="text-[48px] leading-none">{{ badge.icon }}</div>
              <div>
                <h3 class="font-h3 text-h3 text-on-surface">{{ badge.name }}</h3>
                <p class="font-caption text-caption text-on-surface-variant mt-1">
                  {{ badge.description }}
                </p>
              </div>
              <span
                class="font-label text-label text-on-surface-variant bg-surface-container-low px-3 py-1 rounded-full"
              >
                {{ badge.obtainedAt }}
              </span>
            </article>
          </div>
        </section>

        <!-- All Achievements -->
        <section class="flex flex-col gap-6">
          <div class="flex items-center justify-between flex-wrap gap-3">
            <h2 class="font-h2 text-h2 text-on-surface">全部成就</h2>
            <span class="font-caption text-caption text-on-surface-variant">
              共 {{ allBadges.length }} 个，已解锁 {{ unlockedCount }} 个
            </span>
          </div>

          <!-- Category Tabs -->
          <div class="flex gap-2 overflow-x-auto pb-2" style="scrollbar-width: thin">
            <button
              v-for="cat in categories"
              :key="cat.id"
              class="rounded-full px-5 py-2 font-label text-label whitespace-nowrap transition-colors border"
              :class="
                activeCategory === cat.id
                  ? 'bg-primary text-on-primary border-primary'
                  : 'bg-surface-container-lowest text-on-surface border-outline-variant hover:border-primary'
              "
              @click="activeCategory = cat.id"
            >
              {{ cat.label }}
              <span
                v-if="cat.count !== undefined"
                class="ml-2 opacity-70"
              >{{ cat.count }}</span>
            </button>
          </div>

          <!-- Badge Grid -->
          <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
            <article
              v-for="badge in filteredBadges"
              :key="badge.id"
              class="bg-surface-container-lowest rounded-[24px] border border-[#ECECEC] shadow-[0_8px_30px_rgba(0,0,0,0.06)] p-5 flex flex-col items-center text-center gap-3 relative overflow-hidden cursor-pointer hover:border-primary transition-colors group"
              :class="badge.state === 'locked' ? 'opacity-60 grayscale-[30%]' : ''"
              @click="badge.state === 'unlocked' && openBadge(badge)"
            >
              <!-- Progress overlay for in-progress badges -->
              <div
                v-if="badge.state === 'in_progress'"
                class="absolute top-0 left-0 right-0 h-1 bg-surface-variant"
              >
                <div
                  class="h-full bg-primary"
                  :style="{ width: badge.progress + '%' }"
                ></div>
              </div>

              <!-- Locked overlay -->
              <div
                v-if="badge.state === 'locked'"
                class="absolute top-2 right-2 w-7 h-7 rounded-full bg-surface-container flex items-center justify-center text-on-surface-variant"
              >
                <span class="material-symbols-outlined text-[16px]">lock</span>
              </div>

              <!-- Rarity ribbon for unlocked -->
              <span
                v-if="badge.state === 'unlocked' && badge.rarity === 'rare'"
                class="absolute top-2 right-2 bg-secondary text-on-secondary px-2 py-0.5 rounded-full font-label text-label text-[10px]"
              >
                稀有
              </span>

              <div class="text-[48px] leading-none">
                {{ badge.state === 'locked' ? '🔒' : badge.icon }}
              </div>

              <div class="flex-grow">
                <h3 class="font-h3 text-h3 text-on-surface">{{ badge.name }}</h3>
                <p class="font-caption text-caption text-on-surface-variant mt-1 leading-snug">
                  {{
                    badge.state === 'locked'
                      ? badge.requirement
                      : badge.description
                  }}
                </p>
              </div>

              <div class="w-full">
                <span
                  v-if="badge.state === 'unlocked'"
                  class="font-label text-label text-on-surface-variant bg-surface-container-low px-3 py-1 rounded-full inline-block"
                >
                  {{ badge.obtainedAt }}
                </span>
                <span
                  v-else-if="badge.state === 'in_progress'"
                  class="font-label text-label text-primary bg-primary-fixed px-3 py-1 rounded-full inline-block"
                >
                  进度 {{ badge.progress }}%
                </span>
                <span
                  v-else
                  class="font-label text-label text-on-surface-variant bg-surface-container px-3 py-1 rounded-full inline-block"
                >
                  未解锁
                </span>
              </div>
            </article>
          </div>

          <!-- Empty state -->
          <div
            v-if="!filteredBadges.length"
            class="flex flex-col items-center text-center py-12 gap-3"
          >
            <span class="material-symbols-outlined text-5xl text-on-surface-variant">
              emoji_events
            </span>
            <p class="font-body text-body text-on-surface-variant">
              这个分类下还没有成就
            </p>
          </div>
        </section>
      </div>

      <!-- Badge Detail Modal -->
      <transition
        enter-active-class="transition-opacity duration-200"
        enter-from-class="opacity-0"
        enter-to-class="opacity-100"
      >
        <div
          v-if="selectedBadge"
          class="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4"
          @click.self="selectedBadge = null"
        >
          <div
            class="bg-surface-container-lowest rounded-[24px] p-8 max-w-md w-full flex flex-col gap-6 shadow-ambient relative overflow-hidden"
          >
            <div
              v-if="showConfetti"
              class="absolute inset-0 pointer-events-none"
              aria-hidden="true"
            >
              <div
                v-for="i in 12"
                :key="i"
                class="absolute w-2 h-3 rounded-sm animate-pulse-slow"
                :style="confettiStyle(i)"
              ></div>
            </div>

            <button
              class="absolute top-4 right-4 w-8 h-8 rounded-full bg-surface-container flex items-center justify-center text-on-surface-variant hover:text-on-surface transition-colors z-10"
              aria-label="关闭"
              @click="selectedBadge = null"
            >
              <span class="material-symbols-outlined text-[18px]">close</span>
            </button>

            <div class="flex flex-col items-center text-center gap-4 relative z-10">
              <div
                class="w-24 h-24 rounded-[24px] flex items-center justify-center"
                :class="
                  selectedBadge.rarity === 'rare'
                    ? 'bg-secondary-fixed'
                    : 'bg-primary-fixed'
                "
              >
                <span class="text-[64px] leading-none">{{ selectedBadge.icon }}</span>
              </div>
              <div>
                <h3 class="font-h2 text-h2 text-on-surface">{{ selectedBadge.name }}</h3>
                <p
                  v-if="selectedBadge.rarity === 'rare'"
                  class="font-label text-label text-secondary mt-1"
                >
                  稀有徽章
                </p>
              </div>
              <p class="font-body text-body text-on-surface-variant leading-relaxed">
                {{ selectedBadge.description }}
              </p>
              <div
                class="w-full rounded-[14px] bg-surface-container-low border border-outline-variant p-4 flex flex-col gap-1"
              >
                <div class="flex justify-between font-label text-label">
                  <span class="text-on-surface-variant">获得时间</span>
                  <span class="text-on-surface">{{ selectedBadge.obtainedAt }}</span>
                </div>
                <div class="flex justify-between font-label text-label">
                  <span class="text-on-surface-variant">稀有度</span>
                  <span class="text-primary">+{{ selectedBadge.xp || 100 }} XP</span>
                </div>
              </div>
            </div>

            <div class="flex gap-3 relative z-10">
              <button
                class="flex-1 h-12 rounded-[14px] border border-outline-variant bg-surface-container-lowest font-label text-label text-on-surface hover:bg-surface-container transition-colors flex items-center justify-center gap-2"
                @click="shareBadge"
              >
                <span class="material-symbols-outlined text-[18px]">share</span>
                分享
              </button>
              <button
                class="flex-1 h-12 rounded-[14px] bg-primary text-on-primary font-label text-label transition-colors shadow-sm flex items-center justify-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed"
                disabled
                title="徽章展示位将在后续版本开放"
              >
                <span class="material-symbols-outlined text-[18px]">check_circle</span>
                展示位尚未开放
              </button>
            </div>
          </div>
        </div>
      </transition>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'
import { achievements as achievementsApi } from '@/api'

const activeCategory = ref('all')

const allBadges = reactive(import.meta.env.VITE_DEMO_MODE === 'true' ? [
  // 学习类
  {
    id: 'b1',
    name: '初出茅庐',
    description: '完成第1章节，迈出第一步。',
    icon: '🌱',
    category: 'learning',
    state: 'unlocked',
    obtainedAt: '2026-05-12',
    rarity: 'common',
    xp: 50,
  },
  {
    id: 'b2',
    name: '词汇达人',
    description: '掌握 500 个核心词汇。',
    icon: '📚',
    category: 'learning',
    state: 'unlocked',
    obtainedAt: '2026-06-03',
    rarity: 'common',
    xp: 100,
  },
  {
    id: 'b3',
    name: '语法专家',
    description: '完成 30 个语法挑战。',
    icon: '✏️',
    category: 'learning',
    state: 'in_progress',
    progress: 73,
  },
  {
    id: 'b4',
    name: '听力大师',
    description: '完成 100 段听力训练。',
    icon: '🎧',
    category: 'learning',
    state: 'in_progress',
    progress: 45,
  },
  {
    id: 'b5',
    name: '口语明星',
    description: '在 50 次对话中获得 4 星以上。',
    icon: '🎤',
    category: 'learning',
    state: 'locked',
    requirement: '还需 23 次',
  },
  {
    id: 'b6',
    name: '写作高手',
    description: '完成 20 篇命题作文。',
    icon: '🖊️',
    category: 'learning',
    state: 'locked',
    requirement: '还需 18 篇',
  },
  // 坚持类
  {
    id: 'b7',
    name: '7天连续',
    description: '连续学习 7 天。',
    icon: '🔥',
    category: 'persistence',
    state: 'unlocked',
    obtainedAt: '2026-04-20',
    rarity: 'common',
    xp: 80,
  },
  {
    id: 'b8',
    name: '30天连续',
    description: '连续学习 30 天。',
    icon: '💪',
    category: 'persistence',
    state: 'unlocked',
    obtainedAt: '2026-06-15',
    rarity: 'rare',
    xp: 200,
  },
  {
    id: 'b9',
    name: '100天连续',
    description: '连续学习 100 天。',
    icon: '🏅',
    category: 'persistence',
    state: 'in_progress',
    progress: 18,
  },
  {
    id: 'b10',
    name: '百日筑基',
    description: '完成 100 天的筑基训练。',
    icon: '🏯',
    category: 'persistence',
    state: 'locked',
    requirement: '还需 82 天',
  },
  // 社交类
  {
    id: 'b11',
    name: '帮助他人',
    description: '评论被社区采纳 10 次。',
    icon: '🤝',
    category: 'social',
    state: 'unlocked',
    obtainedAt: '2026-05-30',
    rarity: 'common',
    xp: 80,
  },
  {
    id: 'b12',
    name: '分享达人',
    description: '分享学习心得 20 次。',
    icon: '📢',
    category: 'social',
    state: 'in_progress',
    progress: 60,
  },
  {
    id: 'b13',
    name: '邀请好友',
    description: '邀请 5 位好友加入。',
    icon: '👋',
    category: 'social',
    state: 'locked',
    requirement: '还需 3 位',
  },
  // 特殊类
  {
    id: 'b14',
    name: '完美主义者',
    description: '在一章节中获得 100% 准确率。',
    icon: '💎',
    category: 'special',
    state: 'unlocked',
    obtainedAt: '2026-06-22',
    rarity: 'rare',
    xp: 250,
  },
  {
    id: 'b15',
    name: '速度之王',
    description: '在限时挑战中获得满分。',
    icon: '⚡',
    category: 'special',
    state: 'unlocked',
    obtainedAt: '2026-07-01',
    rarity: 'rare',
    xp: 200,
  },
  {
    id: 'b16',
    name: '深夜学者',
    description: '在午夜完成 10 次学习。',
    icon: '🌙',
    category: 'special',
    state: 'locked',
    requirement: '还需 6 次',
  },
  {
    id: 'b17',
    name: '早起鸟',
    description: '连续 7 天在 7 点前开始学习。',
    icon: '🐦',
    category: 'special',
    state: 'locked',
    requirement: '还需 5 天',
  },
] : [])

const unlockedCount = computed(
  () => allBadges.filter((badge) => badge.state === 'unlocked').length
)
const inProgressCount = computed(
  () => allBadges.filter((badge) => badge.state === 'in_progress').length
)
const currentXp = computed(() => allBadges
  .filter((badge) => badge.state === 'unlocked')
  .reduce((sum, badge) => sum + Number(badge.xp || 0), 0))
const nextLevelXp = computed(() => Math.max(100, Math.ceil((currentXp.value + 1) / 100) * 100))
const xpToNext = computed(() => nextLevelXp.value - currentXp.value)
const xpPercent = computed(() => (currentXp.value / nextLevelXp.value) * 100)
const heroStats = computed(() => [
  { label: '总成就', value: allBadges.length },
  { label: '已解锁', value: unlockedCount.value },
  { label: '进行中', value: inProgressCount.value },
  { label: '总积分', value: currentXp.value.toLocaleString('zh-CN') },
])
const categories = computed(() => [
  { id: 'all', label: '全部', count: allBadges.length },
  { id: 'learning', label: '学习', count: allBadges.filter((b) => b.category === 'learning').length },
  { id: 'persistence', label: '坚持', count: allBadges.filter((b) => b.category === 'persistence').length },
  { id: 'social', label: '社交', count: allBadges.filter((b) => b.category === 'social').length },
  { id: 'special', label: '特殊', count: allBadges.filter((b) => b.category === 'special').length },
])

const loadAchievements = async () => {
  if (import.meta.env.VITE_DEMO_MODE === 'true') return
  try {
    const data = await achievementsApi.list()
    allBadges.splice(0, allBadges.length, ...(data?.list || []))
  } catch (error) {
    console.warn('[Achievements] load failed', error)
    allBadges.splice(0)
  }
}

const recentBadges = computed(() =>
  allBadges.filter((b) => b.state === 'unlocked').slice(0, 4)
)

const filteredBadges = computed(() => {
  if (activeCategory.value === 'all') return allBadges
  return allBadges.filter((b) => b.category === activeCategory.value)
})

// Modal state
const selectedBadge = ref(null)
const showConfetti = ref(false)

const openBadge = (badge) => {
  selectedBadge.value = badge
  showConfetti.value = true
  setTimeout(() => {
    showConfetti.value = false
  }, 1500)
}

const confettiStyle = (i) => {
  const colors = ['#6859cd', '#9688eb', '#006b27', '#FFC107', '#FF6B6B']
  const angle = (i * 30 * Math.PI) / 180
  const radius = 80 + (i % 3) * 30
  return {
    left: `calc(50% + ${Math.cos(angle) * radius}px)`,
    top: `calc(50% + ${Math.sin(angle) * radius}px)`,
    backgroundColor: colors[i % colors.length],
    transform: `rotate(${i * 30}deg)`,
  }
}

const shareBadge = () => {
  if (navigator.share) {
    navigator.share({
      title: selectedBadge.value.name,
      text: `我在 Lexical Spark 解锁了徽章: ${selectedBadge.value.name}!`,
    })
  } else {
    alert('分享: ' + selectedBadge.value.name)
  }
}

onMounted(loadAchievements)
</script>
