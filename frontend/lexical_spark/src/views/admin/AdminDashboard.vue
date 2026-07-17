<script setup lang="ts">
import { ref, onMounted } from 'vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import StatsGrid from '@/components/business/StatsGrid.vue'
import StatTile from '@/components/business/StatTile.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import type { AdminStats, ActivityItem } from '@/types/admin'
import { fetchAdminStats, fetchAdminActivity } from '@/services/admin'

const stats = ref<AdminStats | null>(null)
const activity = ref<ActivityItem[]>([])
const loading = ref(true)

onMounted(async () => {
  const [statsResult, activityResult] = await Promise.all([
    fetchAdminStats(),
    fetchAdminActivity()
  ])
  stats.value = statsResult
  activity.value = activityResult
  loading.value = false
})

function activityIcon(type: ActivityItem['type']): string {
  const map = { new: 'add', edit: 'edit', publish: 'publish', delete: 'delete' }
  return map[type]
}

function activityColor(type: ActivityItem['type']): string {
  const map = { new: 'text-brand', edit: 'text-semantic-warning', publish: 'text-semantic-success', delete: 'text-semantic-error' }
  return map[type]
}
</script>

<template>
  <AdminLayout active="dashboard">
    <BaseLoading v-if="loading" />

    <div v-else-if="stats" class="flex flex-col gap-6 min-w-0">
      <div>
        <h1 class="text-h1 font-bold text-text-primary">Studio Dashboard</h1>
        <p class="text-body text-text-secondary mt-1">内容运营全局概览</p>
      </div>

      <StatsGrid :columns="4">
        <StatTile icon="auto_stories" :value="stats.storyCount" label="故事总数" />
        <StatTile icon="menu_book" :value="stats.chapterCount" label="章节总数" />
        <StatTile icon="check_circle" :value="stats.publishedCount" label="已发布" />
        <StatTile icon="edit_note" :value="stats.draftCount" label="草稿" />
      </StatsGrid>

      <StatsGrid :columns="4">
        <StatTile icon="trending_up" :value="stats.trends.stories" label="故事趋势" />
        <StatTile icon="trending_up" :value="stats.trends.chapters" label="章节趋势" />
        <StatTile icon="trending_up" :value="stats.trends.published" label="发布趋势" />
        <StatTile icon="trending_flat" :value="stats.trends.drafts" label="草稿趋势" />
      </StatsGrid>

      <BaseCard padding="lg">
        <h2 class="text-h3 font-semibold text-text-primary mb-4">最近活动</h2>
        <div class="flex flex-col gap-3">
          <div
            v-for="item in activity"
            :key="item.id"
            class="flex items-center gap-3"
          >
            <span class="material-symbols-outlined" :class="activityColor(item.type)">
              {{ activityIcon(item.type) }}
            </span>
            <span class="text-body text-text-primary">{{ item.actor }}</span>
            <span class="text-body text-text-secondary">{{ item.target }}</span>
            <span class="text-caption text-text-tertiary ml-auto">{{ item.timeAgo }}</span>
          </div>
        </div>
      </BaseCard>
    </div>
  </AdminLayout>
</template>
