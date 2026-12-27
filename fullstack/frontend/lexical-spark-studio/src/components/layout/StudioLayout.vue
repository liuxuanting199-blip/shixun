<template>
  <div class="min-h-screen bg-background text-on-surface font-sans">
    <button v-if="navOpen" type="button" class="fixed inset-0 z-40 bg-[#282039]/25 lg:hidden" aria-label="关闭导航菜单" @click="navOpen = false" />
    <StudioSidebar :open="navOpen" @navigate="navOpen = false" />

    <!-- Top bar -->
    <header
      class="sticky top-0 z-30 h-16 border-b border-[#ece7f6] bg-[#fcfaff]/85 backdrop-blur-2xl flex items-center px-4 md:px-6 lg:ml-[240px] lg:px-8 gap-3 md:gap-4"
    >
      <button type="button" class="grid h-9 w-9 shrink-0 place-items-center rounded-xl text-[#6253a5] hover:bg-[#f0ebfb] lg:hidden" aria-label="打开导航菜单" @click="navOpen = true"><span class="material-symbols-outlined">menu</span></button>
      <!-- Breadcrumb -->
      <nav class="flex items-center gap-1.5 text-[12px] md:text-[13px] min-w-0 flex-1">
        <router-link
          to="/dashboard"
          class="text-on-surface-variant hover:text-primary transition-colors truncate"
        >Workspace</router-link>
        <template v-for="(crumb, i) in crumbs" :key="i">
          <span class="material-symbols-outlined text-[16px] text-on-surface-variant/60">chevron_right</span>
          <router-link
            v-if="crumb.to"
            :to="crumb.to"
            class="text-on-surface-variant hover:text-primary transition-colors truncate"
          >{{ crumb.label }}</router-link>
          <span v-else class="text-on-surface font-medium truncate">{{ crumb.label }}</span>
        </template>
      </nav>

      <!-- Right cluster -->
      <div class="flex items-center gap-3">
        <!-- Admin avatar + name -->
        <router-link
          to="/dashboard"
          class="flex items-center gap-2 px-3 py-1.5 rounded-full bg-surface-container-low hover:bg-surface-container transition-colors"
        >
          <div class="w-7 h-7 rounded-full bg-primary text-white flex items-center justify-center text-xs font-bold overflow-hidden">
            <img v-if="adminUser.avatarUrl" :src="adminUser.avatarUrl" :alt="adminUser.username" class="w-full h-full object-cover" />
            <span v-else>{{ (adminUser.username || 'A').charAt(0).toUpperCase() }}</span>
          </div>
          <span class="text-[13px] font-medium text-on-surface hidden md:inline">{{ adminUser.username || '管理员' }}</span>
        </router-link>
        <button
          type="button"
          @click="handleLogout"
          class="h-9 px-3 rounded-lg text-on-surface-variant hover:text-error hover:bg-error/5 transition-colors flex items-center gap-1.5 text-[13px] font-medium"
          title="退出登录"
        >
          <span class="material-symbols-outlined text-[18px]">logout</span>
          <span class="hidden md:inline">退出</span>
        </button>
      </div>
    </header>

    <!-- Main content -->
    <main class="min-h-[calc(100vh-4rem)] studio-page-enter lg:ml-[240px]">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import StudioSidebar from './StudioSidebar.vue'
import { auth } from '@/api'
import { resolveUserLoginUrl } from '@/lib/adminNavigation'

const route = useRoute()
const navOpen = ref(false)

const adminUser = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('admin_user') || '{}')
  } catch {
    return {}
  }
})

const labelMap = {
  dashboard: '控制面板',
  content: '故事工坊',
  editor: '故事编辑器',
  users: '用户管理',
  memberships: '会员与订单',
  stats: '数据统计',
  'ai-monitor': 'AI 监控',
  'audit-log': '审计日志',
  team: '团队管理',
  settings: '系统设置',
  new: '新建',
}

const crumbs = computed(() => {
  const segs = route.path.split('/').filter(Boolean)
  return segs.map((seg, i) => ({
    label: labelMap[seg] || seg,
    to: i < segs.length - 1 ? '/' + segs.slice(0, i + 1).join('/') : null,
  }))
})

const handleLogout = () => {
  auth.logout()
  window.location.replace(resolveUserLoginUrl({
    isDevelopment: import.meta.env.DEV,
    currentOrigin: window.location.origin,
    userAppUrl: import.meta.env.VITE_USER_APP_URL || '',
  }))
}
</script>
