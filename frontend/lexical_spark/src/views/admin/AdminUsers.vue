<script setup lang="ts">
import { ref, onMounted } from 'vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseSearch from '@/components/ui/BaseSearch.vue'
import BaseSelect from '@/components/ui/BaseSelect.vue'
import BaseAvatar from '@/components/ui/BaseAvatar.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import BasePagination from '@/components/ui/BasePagination.vue'
import type { AdminUserRow, UserFilters, AdminUserStats } from '@/types/admin'
import { fetchAdminUsers } from '@/services/admin'

const rows = ref<AdminUserRow[]>([])
const stats = ref<AdminUserStats | null>(null)
const loading = ref(true)
const search = ref('')
const cefrFilter = ref<'all' | string>('all')
const statusFilter = ref<'all' | string>('all')
const page = ref(1)

const cefrOptions = [
  { label: '全部级别', value: 'all' },
  { label: 'A1', value: 'A1' },
  { label: 'A2', value: 'A2' },
  { label: 'B1', value: 'B1' },
  { label: 'B2', value: 'B2' },
  { label: 'C1', value: 'C1' }
]

const statusOptions = [
  { label: '全部状态', value: 'all' },
  { label: '活跃', value: 'active' },
  { label: '不活跃', value: 'inactive' },
  { label: '受限', value: 'restricted' }
]

onMounted(async () => {
  const result = await fetchAdminUsers()
  rows.value = result.rows
  stats.value = result.stats
  loading.value = false
})

function statusVariant(status: AdminUserRow['status']): 'success' | 'warning' | 'danger' | 'muted' {
  const map: Record<AdminUserRow['status'], 'success' | 'warning' | 'danger' | 'muted'> = { active: 'success', inactive: 'muted', restricted: 'danger' }
  return map[status]
}

function statusText(status: AdminUserRow['status']): string {
  const map = { active: '活跃', inactive: '不活跃', restricted: '受限' }
  return map[status]
}

function handlePageChange(newPage: number) {
  page.value = newPage
}
</script>

<template>
  <AdminLayout active="users">
    <div class="flex flex-col gap-6 min-w-0">
      <div>
        <h1 class="text-h1 font-bold text-text-primary">User Management</h1>
        <p class="text-body text-text-secondary mt-1">管理所有学习者账户</p>
      </div>

      <BaseCard padding="md">
        <div class="flex flex-wrap gap-4 items-center">
          <BaseSearch v-model="search" placeholder="搜索用户..." size="sm" class="w-64" />
          <BaseSelect v-model="cefrFilter" :options="cefrOptions" placeholder="级别" size="sm" class="w-36" />
          <BaseSelect v-model="statusFilter" :options="statusOptions" placeholder="状态" size="sm" class="w-36" />
        </div>
      </BaseCard>

      <BaseLoading v-if="loading" />

      <BaseCard v-else padding="none">
        <div class="overflow-x-auto">
          <table class="w-full border-collapse">
            <thead class="bg-brand-background">
              <tr class="border-b border-brand-border">
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-left">用户</th>
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-left">级别</th>
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-right">故事</th>
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-right">章节</th>
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-right">学习时长</th>
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-right">连续天数</th>
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-left">状态</th>
                <th class="px-4 py-3 text-caption font-medium text-text-secondary text-right">最后活跃</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-brand-border">
              <tr
                v-for="user in rows"
                :key="user.id"
                class="hover:bg-brand-background transition-colors"
              >
                <td class="px-4 py-3">
                  <div class="flex items-center gap-3">
                    <BaseAvatar :src="user.avatar" :name="user.nickname" size="sm" />
                    <div>
                      <p class="text-body text-text-primary font-medium">{{ user.nickname }}</p>
                      <p class="text-caption text-text-tertiary">{{ user.email }}</p>
                    </div>
                  </div>
                </td>
                <td class="px-4 py-3 text-body text-text-primary">{{ user.cefrLabelEn }}</td>
                <td class="px-4 py-3 text-body text-text-primary text-right">{{ user.completedStories }}</td>
                <td class="px-4 py-3 text-body text-text-primary text-right">{{ user.chapterCount }}</td>
                <td class="px-4 py-3 text-body text-text-secondary text-right">{{ user.studyHours }}</td>
                <td class="px-4 py-3 text-body text-text-primary text-right">{{ user.streakDays }}</td>
                <td class="px-4 py-3">
                  <BaseBadge :variant="statusVariant(user.status)" size="sm">
                    {{ statusText(user.status) }}
                  </BaseBadge>
                </td>
                <td class="px-4 py-3 text-caption text-text-tertiary text-right">{{ user.lastSeenAgo }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </BaseCard>

      <BasePagination
        v-if="stats"
        v-model="page"
        :total="stats.total"
        :page-size="stats.showing"
      />
    </div>
  </AdminLayout>
</template>
