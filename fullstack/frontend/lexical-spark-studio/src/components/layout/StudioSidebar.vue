<template>
  <aside class="fixed inset-y-0 left-0 z-50 flex w-[240px] flex-col overflow-hidden border-r border-[#e8e1f5] bg-[#fbf9ff] text-[#302846] shadow-[12px_0_34px_rgba(60,45,105,.06)] transition-transform duration-200 lg:z-40 lg:translate-x-0" :class="open ? 'translate-x-0' : '-translate-x-full'">
    <div class="pointer-events-none absolute -right-16 -top-14 h-40 w-40 rounded-full bg-[#cfc3ff]/35 blur-3xl" />
    <router-link to="/dashboard" class="relative flex h-16 shrink-0 items-center gap-2.5 border-b border-[#ece7f6] px-5 transition-colors hover:bg-[#f4f0fb]" @click="$emit('navigate')">
      <span class="grid h-8 w-8 place-items-center rounded-[10px] bg-gradient-to-br from-[#c7b9ff] to-[#8f7ce2] text-white shadow-[0_6px_16px_rgba(96,74,166,.2)]"><span class="material-symbols-outlined filled text-[18px]">auto_stories</span></span>
      <span class="leading-tight"><b class="block text-[14px] tracking-tight">语镜 Studio</b><em class="mt-0.5 block text-[9px] font-semibold not-italic tracking-[.16em] text-[#928aa4]">小镜运营工作台</em></span>
    </router-link>
    <div class="relative mx-3 mt-4 flex h-10 items-center gap-2 rounded-xl border border-[#e9e2f5] bg-white px-3"><span class="grid h-5 w-5 place-items-center rounded-md bg-[#eee9fb] text-[#6756b5]"><span class="material-symbols-outlined text-[13px]">school</span></span><span class="min-w-0 flex-1"><small class="block text-[9px] font-semibold tracking-[.14em] text-[#9a92a8]">WORKSPACE</small><b class="block truncate text-[12px] font-medium">管理工作台</b></span><span class="material-symbols-outlined text-[17px] text-[#9a92a8]">grid_view</span></div>
    <nav class="custom-scrollbar relative flex-1 overflow-y-auto px-3 py-5"><div v-for="group in groups" :key="group.label" class="mb-5"><p class="px-2 pb-2 text-[10px] font-semibold tracking-[.12em] text-[#9a92a8]">{{ group.label }}</p><ul class="space-y-1"><li v-for="item in group.items" :key="item.to"><router-link :to="item.to" class="group flex h-10 items-center gap-2.5 rounded-xl px-2.5 text-[13px] font-medium transition-all" :class="isActive(item.to) ? 'bg-[#eee9fb] text-[#5d4aa5] shadow-[inset_3px_0_0_#8f7ce2]' : 'text-[#716a80] hover:bg-white hover:text-[#4e3e8b]'" @click="$emit('navigate')"><span class="material-symbols-outlined text-[19px]" :class="isActive(item.to) ? 'filled' : ''">{{ item.icon }}</span><span class="min-w-0 flex-1 truncate">{{ item.label }}</span></router-link></li></ul></div></nav>
    <footer class="relative shrink-0 border-t border-[#ece7f6] p-3"><p class="mb-2 flex items-center gap-2 px-2 text-[10px] text-[#9a92a8]"><i class="h-1.5 w-1.5 rounded-full bg-[#aa98ee]" />语镜 · AI 英语故事</p><div class="flex h-11 items-center gap-2.5 rounded-xl px-2 transition-colors hover:bg-white"><img v-if="adminUser.avatarUrl" :src="adminUser.avatarUrl" :alt="adminUser.username" class="h-7 w-7 rounded-full border border-[#e8e1f5] object-cover" /><span v-else class="grid h-7 w-7 place-items-center rounded-full bg-[#eee9fb] text-[11px] font-bold text-[#5d4aa5]">{{ adminInitial }}</span><span class="min-w-0 flex-1"><b class="block truncate text-[12px]">{{ adminUser.username || '管理员' }}</b><small class="block truncate text-[10px] text-[#928aa4]">{{ roleLabel }}</small></span><span class="material-symbols-outlined text-[18px] text-[#9a92a8]">more_horiz</span></div></footer>
  </aside>
</template>
<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
defineProps({ open: { type: Boolean, default: false } })
defineEmits(['navigate'])
const route = useRoute()
const adminUser = computed(() => { try { return JSON.parse(localStorage.getItem('admin_user') || '{}') } catch { return {} } })
const adminInitial = computed(() => (adminUser.value.username || 'A').charAt(0).toUpperCase())
const roleLabel = computed(() => ({ super_admin: '超级管理员', content_admin: '内容管理员', user_admin: '用户管理员' }[adminUser.value.role] || '管理员'))
const groups = [
  { label: '工作台', items: [{ to: '/dashboard', label: '运营概览', icon: 'dashboard' }] },
  { label: '内容运营', items: [{ to: '/content', label: '故事宇宙', icon: 'auto_stories' }, { to: '/user-story-submissions', label: '用户投稿审核', icon: 'rate_review' }, { to: '/editor/new', label: '创作故事', icon: 'add_circle' }] },
  { label: '用户成长', items: [{ to: '/users', label: '用户管理', icon: 'group' }, { to: '/memberships', label: '会员与订单', icon: 'workspace_premium' }] },
  { label: 'AI 与安全', items: [{ to: '/stats', label: '学习数据', icon: 'monitoring' }, { to: '/ai-monitor', label: 'AI 用量监控', icon: 'auto_awesome' }, { to: '/audit-log', label: '操作记录', icon: 'receipt_long' }] },
]
const isActive = path => path === '/dashboard' ? route.path === '/' || route.path === '/dashboard' : path === '/editor/new' ? route.path.startsWith('/editor') : route.path === path || route.path.startsWith(path + '/')
</script>
<style scoped>.custom-scrollbar::-webkit-scrollbar{width:5px}.custom-scrollbar::-webkit-scrollbar-thumb{background:rgba(255,255,255,.16);border-radius:10px}</style>
