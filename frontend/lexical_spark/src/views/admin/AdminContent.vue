<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AdminLayout from '@/layouts/AdminLayout.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseSearch from '@/components/ui/BaseSearch.vue'
import BaseSelect from '@/components/ui/BaseSelect.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import type { AdminStoryRow, ContentFilters } from '@/types/admin'
import { fetchAdminStories } from '@/services/admin'

const router = useRouter()
const rows = ref<AdminStoryRow[]>([])
const loading = ref(true)
const search = ref('')
const activeCategory = ref('全部')

const categories = ['全部', '校园', '商务', '生活', '旅行']

const categoryOptions = categories.map(c => ({ label: c, value: c }))

onMounted(async () => {
  rows.value = (await fetchAdminStories()).rows
  loading.value = false
})

function handleEdit(story: AdminStoryRow) {
  router.push(`/admin/editor/${story.id}`)
}

function handleNew() {
  router.push('/admin/editor/new')
}

function statusVariant(status: AdminStoryRow['status']): 'success' | 'warning' | 'muted' {
  const map: Record<AdminStoryRow['status'], 'success' | 'warning' | 'muted'> = { published: 'success', pending: 'warning', draft: 'muted' }
  return map[status]
}

function statusText(status: AdminStoryRow['status']): string {
  const map = { published: '已发布', pending: '待审核', draft: '草稿' }
  return map[status]
}
</script>

<template>
  <AdminLayout active="content">
    <div class="flex flex-col gap-6 min-w-0">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-h1 font-bold text-text-primary">Story Studio</h1>
          <p class="text-body text-text-secondary mt-1">管理所有故事和章节</p>
        </div>
        <BaseButton @click="handleNew">
          <span class="material-symbols-outlined text-[18px]">add</span>
          新建故事
        </BaseButton>
      </div>

      <BaseCard padding="md">
        <div class="flex flex-wrap gap-4 items-center">
          <BaseSearch v-model="search" placeholder="搜索故事..." size="sm" class="w-64" />
          <BaseSelect
            v-model="activeCategory"
            :options="categoryOptions"
            placeholder="分类"
            size="sm"
            class="w-40"
          />
        </div>
      </BaseCard>

      <BaseLoading v-if="loading" />

      <div v-else class="flex flex-col gap-3">
        <BaseCard
          v-for="story in rows"
          :key="story.id"
          padding="md"
          hover
          clickable
          @click="handleEdit(story)"
        >
          <div class="flex items-center gap-4">
            <img :src="story.cover" :alt="story.title" class="w-16 h-12 rounded-lg object-cover bg-brand-background" />
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-2">
                <h3 class="text-body font-semibold text-text-primary truncate">{{ story.title }}</h3>
                <BaseBadge :variant="statusVariant(story.status)" size="sm">
                  {{ statusText(story.status) }}
                </BaseBadge>
              </div>
              <p class="text-caption text-text-secondary truncate mt-0.5">{{ story.subtitle }}</p>
              <div class="flex items-center gap-3 mt-1 text-caption text-text-tertiary">
                <span>{{ story.cefrLabelEn }}</span>
                <span>{{ story.chapterCount }} 章</span>
                <span>{{ story.studyDuration }}</span>
                <span>{{ story.updatedAt }}</span>
              </div>
            </div>
            <button
              type="button"
              class="w-8 h-8 rounded-pill flex items-center justify-center text-text-secondary hover:bg-brand-background transition-colors"
              @click.stop="handleEdit(story)"
            >
              <span class="material-symbols-outlined text-[18px]">edit</span>
            </button>
          </div>
        </BaseCard>
      </div>
    </div>
  </AdminLayout>
</template>
