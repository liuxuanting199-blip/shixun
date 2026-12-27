<template>
  <StudioLayout>
    <main class="pt-8 max-w-page_max_width mx-auto px-6 lg:px-10 pb-10">

      <!-- Breadcrumb -->
      <nav class="flex items-center gap-2 text-[13px] text-on-surface-variant mb-6">
        <router-link to="/dashboard" class="hover:text-primary transition-colors">控制面板</router-link>
        <span class="material-symbols-outlined text-[16px]">chevron_right</span>
        <router-link to="/users" class="hover:text-primary transition-colors">用户管理</router-link>
        <span class="material-symbols-outlined text-[16px]">chevron_right</span>
        <span class="text-on-surface font-medium">{{ user.username }}</span>
      </nav>

      <div class="grid grid-cols-12 gap-6">
        <!-- Left: User Profile Card -->
        <aside class="col-span-12 lg:col-span-3">
          <div class="bg-white rounded-[20px] border border-outline-variant/30 shadow-[0_8px_30px_rgba(0,0,0,0.04)] overflow-hidden">
            <!-- Cover + Avatar -->
            <div class="h-24 bg-gradient-to-r from-primary to-secondary relative">
              <div class="absolute -bottom-8 left-1/2 -translate-x-1/2">
                <div class="w-20 h-20 rounded-full bg-white border-4 border-white shadow-md overflow-hidden">
                  <img
                    v-if="user.avatarUrl"
                    :src="user.avatarUrl"
                    :alt="user.username"
                    class="w-full h-full object-cover"
                  />
                  <div v-else class="w-full h-full bg-primary/10 flex items-center justify-center text-primary text-[28px] font-bold">
                    {{ (user.username || 'U').charAt(0).toUpperCase() }}
                  </div>
                </div>
              </div>
            </div>
            <div class="pt-12 pb-5 px-5 text-center">
              <h2 class="text-[16px] font-bold text-on-surface">{{ user.username }}</h2>
              <p class="text-[12px] text-on-surface-variant mt-1">{{ user.email || '无邮箱' }}</p>
              <div class="flex flex-wrap justify-center gap-2 mt-3">
                <span class="px-3 py-1 bg-primary/10 text-primary text-[11px] font-bold rounded-full">{{ user.cefrLevel || '未评估' }}</span>
                <span :class="['px-3 py-1 text-[11px] font-bold rounded-full', user.status === 1 ? 'bg-emerald-50 text-emerald-600' : 'bg-slate-50 text-slate-400']">
                  {{ user.status === 1 ? '活跃' : '未激活' }}
                </span>
              </div>
            </div>
            <div class="px-5 pb-5 space-y-3 border-t border-outline-variant/20 pt-4">
              <div class="flex items-center justify-between text-[13px]">
                <span class="text-on-surface-variant">注册时间</span>
                <span class="text-on-surface font-medium">{{ formatDate(user.createdAt) }}</span>
              </div>
              <div class="flex items-center justify-between text-[13px]">
                <span class="text-on-surface-variant">活跃天数</span>
                <span class="text-on-surface font-medium">{{ user.learnDays || 0 }} 天</span>
              </div>
              <div class="flex items-center justify-between text-[13px]">
                <span class="text-on-surface-variant">学习章节</span>
                <span class="text-on-surface font-medium">{{ user.chaptersLearned || 0 }}</span>
              </div>
            </div>
          </div>
        </aside>

        <!-- Right: Tabs Content -->
        <section class="col-span-12 lg:col-span-9">
          <!-- Tab Bar -->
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
              <!-- Overview Tab -->
              <div v-show="activeTab === 'overview'" class="space-y-5">
                <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
                  <div v-for="stat in overviewStats" :key="stat.label" class="bg-surface-container-low rounded-[14px] p-4 text-center">
                    <div class="text-[24px] font-bold text-primary">{{ stat.value }}</div>
                    <div class="text-[11px] text-on-surface-variant mt-1">{{ stat.label }}</div>
                  </div>
                </div>
                <div>
                  <h3 class="text-[14px] font-bold text-on-surface mb-3">学习概览</h3>
                  <div class="space-y-3">
                    <div class="flex items-center gap-3">
                      <span class="material-symbols-outlined text-[20px] text-primary">auto_stories</span>
                      <div class="flex-1">
                        <div class="flex justify-between text-[13px] mb-1">
                          <span class="text-on-surface">阅读完成率</span>
                          <span class="text-on-surface font-medium">{{ user.readingCompletionRate }}%</span>
                        </div>
                        <div class="h-2 bg-surface-container rounded-full overflow-hidden">
                          <div class="h-full bg-primary rounded-full" :style="{ width: user.readingCompletionRate + '%' }"></div>
                        </div>
                      </div>
                    </div>
                    <div class="flex items-center gap-3">
                      <span class="material-symbols-outlined text-[20px] text-secondary">headset</span>
                      <div class="flex-1">
                        <div class="flex justify-between text-[13px] mb-1">
                          <span class="text-on-surface">听力完成率</span>
                          <span class="text-on-surface font-medium">{{ user.listeningCompletionRate }}%</span>
                        </div>
                        <div class="h-2 bg-surface-container rounded-full overflow-hidden">
                          <div class="h-full bg-secondary rounded-full" :style="{ width: user.listeningCompletionRate + '%' }"></div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Ability Tab -->
              <div v-show="activeTab === 'ability'" class="space-y-5">
                <div>
                  <h3 class="text-[14px] font-bold text-on-surface mb-4">能力雷达图</h3>
                  <div class="flex items-center justify-center">
                    <svg viewBox="0 0 200 200" class="w-64 h-64">
                      <!-- Background pentagon -->
                      <polygon points="100,20 180,76 155,164 45,164 20,76" fill="none" stroke="#e4e2e4" stroke-width="1"/>
                      <polygon points="100,40 160,80 140,148 60,148 40,80" fill="none" stroke="#e4e2e4" stroke-width="1"/>
                      <polygon points="100,60 140,84 125,132 75,132 60,84" fill="none" stroke="#e4e2e4" stroke-width="1"/>
                      <polygon points="100,80 120,88 110,116 90,116 80,88" fill="none" stroke="#e4e2e4" stroke-width="1"/>
                      <!-- Data polygon -->
                      <polygon :points="radarPoints" fill="#2650cf" fill-opacity="0.2" stroke="#2650cf" stroke-width="2"/>
                      <!-- Labels -->
                      <text x="100" y="10" text-anchor="middle" font-size="11" fill="#1b1b1d" font-weight="600">阅读</text>
                      <text x="188" y="78" text-anchor="start" font-size="11" fill="#1b1b1d" font-weight="600">听力</text>
                      <text x="165" y="172" text-anchor="middle" font-size="11" fill="#1b1b1d" font-weight="600">词汇</text>
                      <text x="35" y="172" text-anchor="middle" font-size="11" fill="#1b1b1d" font-weight="600">口语</text>
                      <text x="12" y="78" text-anchor="end" font-size="11" fill="#1b1b1d" font-weight="600">写作</text>
                    </svg>
                  </div>
                </div>
                <div class="grid grid-cols-5 gap-3">
                  <div v-for="skill in abilitySkills" :key="skill.label" class="text-center">
                    <div class="text-[18px] font-bold" :style="{ color: skill.color }">{{ skill.value }}</div>
                    <div class="text-[10px] text-on-surface-variant mt-1">{{ skill.label }}</div>
                  </div>
                </div>
              </div>

              <!-- Sessions Tab -->
              <div v-show="activeTab === 'sessions'" class="space-y-4">
                <div v-for="session in sessions" :key="session.id" class="flex items-start gap-4 p-4 bg-surface-container-low rounded-[14px] hover:bg-surface-container transition-colors">
                  <div class="w-10 h-10 rounded-full flex items-center justify-center shrink-0" :class="session.iconBg">
                    <span class="material-symbols-outlined text-[20px]" :class="session.iconColor">{{ session.icon }}</span>
                  </div>
                  <div class="flex-1 min-w-0">
                    <p class="text-[13px] font-medium text-on-surface">{{ session.title }}</p>
                    <p class="text-[11px] text-on-surface-variant mt-1">{{ session.detail }}</p>
                  </div>
                  <span class="text-[11px] text-on-surface-variant shrink-0">{{ session.time }}</span>
                </div>
                <div v-if="sessions.length === 0" class="text-center py-10 text-on-surface-variant text-[13px]">暂无学习记录</div>
              </div>

              <!-- Badges Tab -->
              <div v-show="activeTab === 'badges'" class="space-y-6">
                <div>
                  <h3 class="text-[14px] font-bold text-on-surface mb-3">已解锁 <span class="text-primary">({{ badges.unlocked.length }})</span></h3>
                  <div class="grid grid-cols-2 sm:grid-cols-4 gap-3">
                    <div
                      v-for="b in badges.unlocked"
                      :key="b.name"
                      class="p-4 bg-surface-container-low rounded-[14px] border border-primary/20 text-center"
                    >
                      <span class="material-symbols-outlined text-[36px] text-primary filled mb-2 block">{{ b.icon }}</span>
                      <div class="text-[12px] font-semibold text-on-surface">{{ b.name }}</div>
                    </div>
                  </div>
                </div>
                <div>
                  <h3 class="text-[14px] font-bold text-on-surface mb-3">进行中 <span class="text-secondary">({{ badges.inProgress.length }})</span></h3>
                  <div class="grid grid-cols-2 sm:grid-cols-4 gap-3">
                    <div
                      v-for="b in badges.inProgress"
                      :key="b.name"
                      class="p-4 bg-surface-container-low rounded-[14px] text-center"
                    >
                      <span class="material-symbols-outlined text-[36px] text-outline filled mb-2 block">{{ b.icon }}</span>
                      <div class="text-[12px] font-semibold text-on-surface">{{ b.name }}</div>
                      <div class="h-1.5 bg-surface-container-high rounded-full mt-2 overflow-hidden">
                        <div class="h-full bg-primary rounded-full" :style="{ width: b.progress + '%' }"></div>
                      </div>
                      <div class="text-[10px] text-on-surface-variant mt-1">{{ b.progress }}%</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>
  </StudioLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import StudioLayout from '@/components/layout/StudioLayout.vue'
import { users as usersApi } from '@/api'

const route = useRoute()
const userId = computed(() => route.params.userId)
const activeTab = ref('overview')

const tabs = [
  { id: 'overview', label: '学习总览', icon: 'dashboard' },
  { id: 'ability', label: '能力档案', icon: 'radar' },
  { id: 'sessions', label: '学习记录', icon: 'history' },
  { id: 'badges', label: '勋章成就', icon: 'emoji_events' },
]

const user = ref({
  username: '加载中...',
  email: '',
  avatarUrl: '',
  cefrLevel: '',
  status: 1,
  createdAt: '',
  learnDays: 0,
  chaptersLearned: 0,
  readingCompletionRate: 0,
  listeningCompletionRate: 0,
  abilities: { reading: 0, listening: 0, vocabulary: 0, speaking: 0, writing: 0 },
})

const overviewStats = computed(() => [
  { label: '活跃天数', value: user.value.learnDays || 0 },
  { label: '已学章节', value: user.value.chaptersLearned || 0 },
  { label: '收藏词汇', value: user.value.vocabCount || 0 },
  { label: '累计时长', value: (user.value.studyMinutes || 0) + '分钟' },
])

const abilitySkills = computed(() => [
  { label: '阅读', value: user.value.abilities?.reading || 0, color: '#2650cf' },
  { label: '听力', value: user.value.abilities?.listening || 0, color: '#5f3add' },
  { label: '词汇', value: user.value.abilities?.vocabulary || 0, color: '#34C759' },
  { label: '口语', value: user.value.abilities?.speaking || 0, color: '#FF9F0A' },
  { label: '写作', value: user.value.abilities?.writing || 0, color: '#FF3B30' },
])

const sessions = ref([])
const badges = ref({ unlocked: [], inProgress: [] })

const radarPoints = computed(() => {
  // Pentagonal radar, values normalized to 0-80% of radius
  const skills = abilitySkills.value.map(skill => skill.value)
  const r = 70
  const cx = 100, cy = 100
  const angles = [-Math.PI / 2, -Math.PI / 10, Math.PI / 5, Math.PI * 3 / 5, Math.PI * 9 / 10]
  return skills.map((v, i) => {
    const pct = v / 100
    return `${cx + Math.cos(angles[i]) * r * pct},${cy + Math.sin(angles[i]) * r * pct}`
  }).join(' ')
})

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  if (isNaN(d)) return '-'
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const activityPresentation = (record) => {
  const type = String(record.activityType || 'study').toLowerCase()
  if (type.includes('listen')) return { icon: 'headset', iconBg: 'bg-secondary/10', iconColor: 'text-secondary', title: '听力训练' }
  if (type.includes('speak')) return { icon: 'record_voice_over', iconBg: 'bg-amber-100', iconColor: 'text-amber-600', title: '口语训练' }
  if (type.includes('writ')) return { icon: 'edit_note', iconBg: 'bg-rose-100', iconColor: 'text-rose-600', title: '写作训练' }
  if (type.includes('word') || type.includes('vocab')) return { icon: 'translate', iconBg: 'bg-tertiary/10', iconColor: 'text-tertiary', title: '词汇学习' }
  return { icon: 'auto_stories', iconBg: 'bg-primary/10', iconColor: 'text-primary', title: '章节学习' }
}

const formatSession = (record) => {
  const presentation = activityPresentation(record)
  const targets = [record.storyId ? `故事 #${record.storyId}` : '', record.chapterId ? `章节 #${record.chapterId}` : ''].filter(Boolean)
  return {
    ...presentation,
    id: record.id,
    detail: `${targets.join(' · ') || '学习活动'} · ${record.durationMinutes || 0} 分钟`,
    time: formatDate(record.createdAt || record.studyDate),
  }
}

const loadUser = async () => {
  try {
    const u = await usersApi.detail(userId.value)
    user.value = {
      ...user.value,
      ...u,
      username: u?.username || '未知用户',
      email: u?.email || '',
      avatarUrl: u?.avatarUrl || '',
      cefrLevel: u?.cefrLevel || '',
      status: u?.status ?? 1,
      abilities: u?.abilities || user.value.abilities,
    }
    sessions.value = (u?.sessions || []).map(formatSession)
    const achievementRows = u?.badges || []
    badges.value = {
      unlocked: achievementRows.filter(item => item.state === 'unlocked'),
      inProgress: achievementRows.filter(item => item.state !== 'unlocked' && Number(item.progress) > 0),
    }
  } catch (e) {
    console.warn('[UserDetail] load failed', e)
  }
}

onMounted(loadUser)
</script>
