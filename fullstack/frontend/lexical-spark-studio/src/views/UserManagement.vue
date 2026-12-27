<template>
  <StudioLayout>
    <main class="pt-8 max-w-page_max_width mx-auto px-6 lg:px-10 pb-10">

      <!-- Page Header -->
      <header class="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-8">
        <div>
          <h1 class="text-[28px] font-bold text-on-surface">用户管理</h1>
          <p class="text-on-surface-variant mt-1">查看和管理所有注册用户</p>
        </div>
        <div class="text-[14px] text-on-surface-variant">
          共 <span class="font-bold text-primary">{{ totalCount }}</span> 位用户
        </div>
      </header>

      <!-- Search & Filter -->
      <section class="bg-white rounded-[20px] p-5 mb-6 border border-outline-variant/30 shadow-[0_8px_30px_rgba(0,0,0,0.04)]">
        <div class="flex flex-col md:flex-row gap-4">
          <div class="relative flex-1">
            <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-on-surface-variant text-[20px]">search</span>
            <input
              v-model="searchQuery"
              type="text"
              placeholder="搜索用户名或邮箱..."
              class="w-full h-11 pl-12 pr-4 bg-surface-container-low/40 border border-outline-variant rounded-[12px] text-[14px] focus:border-primary focus:ring-4 focus:ring-primary/10 transition-all"
            />
          </div>
          <div class="flex gap-2">
            <button
              v-for="s in statusFilters"
              :key="s.value"
              @click="activeStatus = s.value"
              :class="[
                'h-10 px-4 rounded-full text-[13px] font-medium transition-all',
                activeStatus === s.value
                  ? 'bg-primary text-white shadow-sm'
                  : 'bg-surface-container-low text-on-surface-variant hover:bg-surface-container',
              ]"
            >
              {{ s.label }}
            </button>
          </div>
        </div>
      </section>

      <!-- User Grid -->
      <section class="mb-8">
        <div v-if="loading" class="text-center py-16 text-on-surface-variant">加载中...</div>
        <div v-else-if="filteredUsers.length === 0" class="text-center py-16 text-on-surface-variant bg-white rounded-[20px] border border-outline-variant/30">
          <span class="material-symbols-outlined text-[48px] text-outline mb-3">group_off</span>
          <p>暂无匹配的用户</p>
        </div>
        <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
          <router-link
            v-for="user in filteredUsers"
            :key="user.id"
            :to="`/users/${user.id}`"
            class="bg-white rounded-[20px] overflow-hidden border border-outline-variant/30 shadow-[0_8px_30px_rgba(0,0,0,0.04)] hover:shadow-[0_8px_30px_rgba(38,80,207,0.12)] hover:border-primary/30 transition-all group"
          >
            <div class="h-20 bg-gradient-to-r from-primary to-secondary relative">
              <div class="absolute -bottom-8 left-4">
                <div class="w-16 h-16 rounded-full bg-white border-4 border-white shadow-md overflow-hidden">
                  <img
                    v-if="user.avatarUrl"
                    :src="user.avatarUrl"
                    :alt="user.username"
                    class="w-full h-full object-cover"
                  />
                  <div v-else class="w-full h-full bg-primary/10 flex items-center justify-center text-primary text-[22px] font-bold">
                    {{ (user.username || 'U').charAt(0).toUpperCase() }}
                  </div>
                </div>
              </div>
            </div>
            <div class="pt-10 pb-4 px-4">
              <h3 class="text-[14px] font-bold text-on-surface">{{ user.username || '未知用户' }}</h3>
              <p class="text-[12px] text-on-surface-variant mt-0.5 truncate">{{ user.email || '无邮箱' }}</p>
              <div class="flex flex-wrap items-center gap-2 mt-3">
                <span class="px-2 py-0.5 bg-primary/10 text-primary text-[10px] font-bold rounded-full">{{ user.cefrLevel || '未评估' }}</span>
                <span :class="['px-2 py-0.5 text-[10px] font-bold rounded-full', user.status === 1 ? 'bg-emerald-50 text-emerald-600' : 'bg-slate-50 text-slate-400']">
                  {{ user.status === 1 ? '活跃' : '未激活' }}
                </span>
              </div>
              <div class="mt-3 pt-3 border-t border-outline-variant/20 grid grid-cols-2 gap-2 text-[11px] text-on-surface-variant">
                <span>注册: {{ formatDate(user.createdAt) }}</span>
                <span>学习: {{ user.learnDays || 0 }} 天</span>
              </div>
            </div>
          </router-link>
        </div>
      </section>

      <!-- Pagination -->
      <section v-if="totalPages > 1" class="flex items-center justify-center gap-3">
        <button @click="page--" :disabled="page <= 1" class="h-10 px-4 bg-white border border-outline-variant rounded-[12px] text-[13px] font-medium hover:bg-surface-container-low disabled:opacity-40 transition-all">上一页</button>
        <span class="text-[13px] text-on-surface-variant">第 {{ page }} / {{ totalPages }} 页</span>
        <button @click="page++" :disabled="page >= totalPages" class="h-10 px-4 bg-white border border-outline-variant rounded-[12px] text-[13px] font-medium hover:bg-surface-container-low disabled:opacity-40 transition-all">下一页</button>
      </section>
    </main>
  </StudioLayout>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import StudioLayout from '@/components/layout/StudioLayout.vue'
import { users as usersApi } from '@/api'

const searchQuery = ref('')
const activeStatus = ref('all')
const page = ref(1)
const pageSize = 24
const totalCount = ref(0)
const usersList = ref([])
const loading = ref(false)

const totalPages = computed(() => Math.max(1, Math.ceil(totalCount.value / pageSize)))

const statusFilters = [
  { value: 'all', label: '全部' },
  { value: 'active', label: '活跃' },
  { value: 'inactive', label: '未激活' },
]

const filteredUsers = computed(() => {
  let list = usersList.value
  if (activeStatus.value === 'active') list = list.filter(u => u.status === 1)
  if (activeStatus.value === 'inactive') list = list.filter(u => u.status !== 1)
  if (searchQuery.value) {
    const kw = searchQuery.value.toLowerCase()
    list = list.filter(u =>
      (u.username || '').toLowerCase().includes(kw) ||
      (u.email || '').toLowerCase().includes(kw)
    )
  }
  return list
})

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  if (isNaN(d)) return '-'
  return `${d.getMonth() + 1}月${d.getDate()}日`
}

const loadUsers = async () => {
  loading.value = true
  try {
    const data = await usersApi.list({ page: page.value, pageSize })
    const list = Array.isArray(data) ? data : (data?.list || data?.users || [])
    totalCount.value = data?.total || list.length
    usersList.value = list.map(u => ({
      id: u.id,
      username: u.username || u.displayName || '',
      email: u.email || '',
      avatarUrl: u.avatarUrl || '',
      cefrLevel: u.cefrLevel || '',
      status: u.status ?? 1,
      createdAt: u.createdAt || u.registeredAt || '',
      learnDays: u.learnDays || u.activeDays || u.currentStreak || 0,
    }))
  } catch (e) {
    console.warn('[UserManagement] load failed', e)
    usersList.value = []
  } finally {
    loading.value = false
  }
}

watch(page, loadUsers)
onMounted(() => {
  loadUsers()
})
</script>
