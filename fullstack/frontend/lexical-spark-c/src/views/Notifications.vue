<template>
  <AppLayout>
    <main class="flex-grow w-full max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop py-8 md:py-12">
      <!-- Header -->
      <header class="flex items-center justify-between mb-8">
        <div class="flex items-center gap-4">
          <button
            @click="goBack"
            class="w-10 h-10 rounded-full bg-surface-container-lowest border border-outline-variant/40 flex items-center justify-center hover:bg-surface-container transition-colors"
            aria-label="返回"
          >
            <span class="material-symbols-outlined text-on-surface">arrow_back</span>
          </button>
          <h1 class="font-h1 text-h1-mobile md:text-h1 text-on-surface">通知中心</h1>
        </div>
        <button
          @click="markAllAsRead"
          class="font-label text-label text-primary hover:text-primary-fixed-dim transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
          :disabled="unreadCount === 0"
        >
          全部标记已读
        </button>
      </header>

      <!-- Tabs -->
      <div
        class="flex gap-2 overflow-x-auto hide-scrollbar mb-8 -mx-margin_mobile px-margin_mobile md:mx-0 md:px-0"
      >
        <button
          v-for="tab in tabs"
          :key="tab.id"
          @click="activeTab = tab.id"
          class="flex items-center gap-2 px-4 py-2 rounded-full font-label text-label whitespace-nowrap transition-all border"
          :class="
            activeTab === tab.id
              ? 'bg-primary text-on-primary border-primary'
              : 'bg-surface-container-lowest text-on-surface-variant border-outline-variant/30 hover:bg-surface-container'
          "
        >
          {{ tab.label }}
          <span
            v-if="tab.count > 0"
            class="px-2 py-0.5 rounded-full text-[10px] font-bold"
            :class="
              activeTab === tab.id
                ? 'bg-white/20 text-on-primary'
                : 'bg-error text-on-error'
            "
          >
            {{ tab.count }}
          </span>
        </button>
      </div>

      <!-- Notifications List -->
      <div v-if="filteredNotifications.length > 0" class="space-y-8">
        <section
          v-for="group in groupedNotifications"
          :key="group.date"
          class="space-y-3"
        >
          <h2 class="font-label text-label uppercase text-on-surface-variant px-2">
            {{ group.date }}
          </h2>
          <div class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] overflow-hidden">
            <button
              v-for="(notification, idx) in group.items"
              :key="notification.id"
              @click="handleClick(notification)"
              class="w-full flex items-start gap-4 p-5 text-left hover:bg-surface-bright transition-colors group relative"
              :class="idx !== group.items.length - 1 ? 'border-b border-outline-variant/20' : ''"
            >
              <!-- Icon -->
              <div
                class="w-10 h-10 rounded-full flex items-center justify-center flex-shrink-0"
                :class="iconBgClass(notification.type)"
              >
                <span class="material-symbols-outlined text-[22px]" :class="iconColorClass(notification.type)">
                  {{ iconForType(notification.type) }}
                </span>
              </div>

              <!-- Content -->
              <div class="flex-1 min-w-0">
                <div class="flex items-start justify-between gap-2">
                  <p class="font-body text-body font-semibold text-on-surface">
                    {{ notification.title }}
                  </p>
                  <span class="font-caption text-caption text-on-surface-variant whitespace-nowrap flex-shrink-0">
                    {{ notification.time }}
                  </span>
                </div>
                <p class="font-caption text-caption text-on-surface-variant mt-1 leading-relaxed">
                  {{ notification.description }}
                </p>
                <button
                  v-if="notification.actionLabel"
                  @click.stop="handleAction(notification)"
                  class="mt-3 inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-primary/10 text-primary font-label text-label hover:bg-primary/20 transition-colors"
                >
                  {{ notification.actionLabel }}
                  <span class="material-symbols-outlined text-[14px]">arrow_forward</span>
                </button>
              </div>

              <!-- Unread Indicator & Arrow -->
              <div class="flex items-center gap-2 flex-shrink-0 pt-2">
                <span
                  v-if="!notification.read"
                  class="w-2.5 h-2.5 rounded-full bg-primary"
                  aria-label="未读"
                ></span>
                <span class="material-symbols-outlined text-outline opacity-0 group-hover:opacity-100 transition-opacity">
                  chevron_right
                </span>
              </div>
            </button>
          </div>
        </section>
      </div>

      <!-- Empty State -->
      <div
        v-else
        class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] py-20 px-8 flex flex-col items-center text-center"
      >
        <div class="text-7xl mb-6">🔔</div>
        <h2 class="font-h3 text-h3 text-on-surface mb-2">暂无通知</h2>
        <p class="font-body text-body text-on-surface-variant mb-6 max-w-sm">
          全部已读，新的学习提醒和互动消息会在此处显示。
        </p>
        <router-link
          to="/dashboard"
          class="px-6 py-3 bg-primary text-on-primary rounded-full font-label text-label hover:bg-primary-fixed-dim transition-colors flex items-center gap-2"
        >
          <span class="material-symbols-outlined text-[18px]">school</span>
          去学习
        </router-link>
      </div>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { notifications as notificationsApi } from '@/api'
import AppLayout from '@/components/layout/AppLayout.vue'

const router = useRouter()

const activeTab = ref('all')

// 演示数据只能由显式 VITE_DEMO_MODE 开启；默认始终读取服务端真实通知。
const notifications = ref(import.meta.env.VITE_DEMO_MODE === 'true' ? [
  // Today
  {
    id: 1,
    type: 'learning',
    title: '今天的口语训练即将开始',
    description: 'Business Interview - Chapter 05 "Tough Questions" 还有 10 分钟开始。',
    time: '10 分钟前',
    date: '今天',
    timestamp: Date.now() - 1000 * 60 * 10,
    read: false,
    actionLabel: '立即开始',
    actionRoute: '/story-center',
  },
  {
    id: 2,
    type: 'achievement',
    title: '恭喜！你已坚持学习 30 天',
    description: '解锁"坚持者"徽章，奖励 200 经验值。',
    time: '1 小时前',
    date: '今天',
    timestamp: Date.now() - 1000 * 60 * 60,
    read: false,
    actionLabel: '查看徽章',
    actionRoute: '/achievements',
  },
  {
    id: 3,
    type: 'interaction',
    title: 'Sarah 在评论中提到了你',
    description: '"@李晓 你的发音练习真的太棒了！能分享下方法吗？"',
    time: '3 小时前',
    date: '今天',
    timestamp: Date.now() - 1000 * 60 * 60 * 3,
    read: false,
    actionLabel: '查看评论',
    actionRoute: '/profile',
  },
  {
    id: 4,
    type: 'system',
    title: '新功能上线：多端同步已开启',
    description: '现在你可以在手机、平板和网页之间无缝切换学习进度。',
    time: '5 小时前',
    date: '今天',
    timestamp: Date.now() - 1000 * 60 * 60 * 5,
    read: true,
    actionLabel: '了解详情',
    actionRoute: '/about',
  },

  // Yesterday
  {
    id: 5,
    type: 'learning',
    title: '生词复习提醒',
    description: '你有 12 个生词需要复习，掌握率会下降哦。',
    time: '昨天 20:00',
    date: '昨天',
    timestamp: Date.now() - 1000 * 60 * 60 * 24,
    read: true,
    actionLabel: '去复习',
    actionRoute: '/review',
  },
  {
    id: 6,
    type: 'achievement',
    title: '你突破了 B1 等级！',
    description: '完成"B1 商务面试"全部章节，正式进入 B2 阶段。',
    time: '昨天 16:30',
    date: '昨天',
    timestamp: Date.now() - 1000 * 60 * 60 * 26,
    read: true,
    actionLabel: '查看进度',
    actionRoute: '/profile',
  },
  {
    id: 7,
    type: 'interaction',
    title: 'Emily 点赞了你的口语录音',
    description: '你的口语录音 "Job Interview Practice" 获得了新的点赞。',
    time: '昨天 14:12',
    date: '昨天',
    timestamp: Date.now() - 1000 * 60 * 60 * 30,
    read: true,
    actionLabel: null,
    actionRoute: null,
  },

  // This Week
  {
    id: 8,
    type: 'learning',
    title: '本周学习报告已生成',
    description: '本周累计学习 5 小时 20 分钟，比上周提升 18%。',
    time: '2 天前',
    date: '本周',
    timestamp: Date.now() - 1000 * 60 * 60 * 48,
    read: true,
    actionLabel: '查看报告',
    actionRoute: '/profile',
  },
  {
    id: 9,
    type: 'system',
    title: '账户安全提示',
    description: '检测到你的密码已超过 90 天未更换，建议定期更换以保障账户安全。',
    time: '3 天前',
    date: '本周',
    timestamp: Date.now() - 1000 * 60 * 60 * 72,
    read: true,
    actionLabel: '前往设置',
    actionRoute: '/profile/edit',
  },
  {
    id: 10,
    type: 'achievement',
    title: '解锁"夜猫子"成就',
    description: '在凌晨 2 点还在学习？给你颁个奖杯！',
    time: '4 天前',
    date: '本周',
    timestamp: Date.now() - 1000 * 60 * 60 * 96,
    read: true,
    actionLabel: '查看徽章',
    actionRoute: '/achievements',
  },
  {
    id: 11,
    type: 'interaction',
    title: 'Michael 关注了你',
    description: '商务英语 B2 学习者，关注你可查看彼此的学习动态。',
    time: '5 天前',
    date: '本周',
    timestamp: Date.now() - 1000 * 60 * 60 * 120,
    read: true,
    actionLabel: '查看主页',
    actionRoute: '/profile',
  },
] : [])

const toViewModel = (item) => {
  const createdAt = item.createdAt ? new Date(item.createdAt) : null
  const today = new Date()
  const dayDiff = createdAt
    ? Math.floor((new Date(today.getFullYear(), today.getMonth(), today.getDate())
      - new Date(createdAt.getFullYear(), createdAt.getMonth(), createdAt.getDate())) / 86400000)
    : 0
  return {
    id: item.id,
    type: item.type || 'system',
    title: item.title,
    description: item.content || '',
    timestamp: createdAt?.getTime() || 0,
    time: createdAt ? createdAt.toLocaleString('zh-CN') : '',
    date: dayDiff === 0 ? '今天' : dayDiff === 1 ? '昨天' : '更早',
    read: Number(item.isRead) === 1,
    actionLabel: null,
    actionRoute: null,
  }
}

const loadNotifications = async () => {
  if (import.meta.env.VITE_DEMO_MODE === 'true') return
  try {
    const data = await notificationsApi.list()
    notifications.value = (data?.list || []).map(toViewModel)
  } catch (error) {
    console.warn('[Notifications] load failed', error)
    notifications.value = []
  }
}

const tabs = computed(() => {
  const counts = {
    all: notifications.value.filter((n) => !n.read).length,
    learning: notifications.value.filter((n) => n.type === 'learning' && !n.read).length,
    achievement: notifications.value.filter((n) => n.type === 'achievement' && !n.read).length,
    interaction: notifications.value.filter((n) => n.type === 'interaction' && !n.read).length,
    system: notifications.value.filter((n) => n.type === 'system' && !n.read).length,
  }
  return [
    { id: 'all', label: '全部', count: counts.all },
    { id: 'learning', label: '学习提醒', count: counts.learning },
    { id: 'achievement', label: '成就', count: counts.achievement },
    { id: 'interaction', label: '互动消息', count: counts.interaction },
    { id: 'system', label: '系统通知', count: counts.system },
  ]
})

const filteredNotifications = computed(() => {
  if (activeTab.value === 'all') return notifications.value
  return notifications.value.filter((n) => n.type === activeTab.value)
})

const groupedNotifications = computed(() => {
  const groups = {}
  filteredNotifications.value.forEach((n) => {
    if (!groups[n.date]) groups[n.date] = []
    groups[n.date].push(n)
  })
  // Preserve the natural order from notifications (today, yesterday, this week)
  const orderedDates = []
  const seen = new Set()
  filteredNotifications.value.forEach((n) => {
    if (!seen.has(n.date)) {
      seen.add(n.date)
      orderedDates.push(n.date)
    }
  })
  return orderedDates.map((date) => ({ date, items: groups[date] }))
})

const unreadCount = computed(() => notifications.value.filter((n) => !n.read).length)

function iconForType(type) {
  const map = {
    learning: 'calendar_today',
    achievement: 'emoji_events',
    interaction: 'chat_bubble',
    system: 'info',
  }
  return map[type] || 'notifications'
}

function iconBgClass(type) {
  const map = {
    learning: 'bg-primary-fixed',
    achievement: 'bg-[#FEF3C7]',
    interaction: 'bg-[#EDE9FE]',
    system: 'bg-surface-variant',
  }
  return map[type] || 'bg-surface-variant'
}

function iconColorClass(type) {
  const map = {
    learning: 'text-primary',
    achievement: 'text-[#B45309]',
    interaction: 'text-secondary',
    system: 'text-on-surface-variant',
  }
  return map[type] || 'text-on-surface-variant'
}

async function handleClick(notification) {
  if (!notification.read) {
    await notificationsApi.markRead(notification.id)
    notification.read = true
  }
  if (notification.actionRoute) {
    router.push(notification.actionRoute)
  }
}

async function handleAction(notification) {
  if (!notification.read) {
    await notificationsApi.markRead(notification.id)
    notification.read = true
  }
  if (notification.actionRoute) {
    router.push(notification.actionRoute)
  }
}

async function markAllAsRead() {
  await notificationsApi.markAllRead()
  notifications.value.forEach((n) => (n.read = true))
}

onMounted(loadNotifications)

function goBack() {
  router.back()
}
</script>
