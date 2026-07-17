<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AdminLayout from '@/layouts/AdminLayout.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseSelect from '@/components/ui/BaseSelect.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import type { AdminStoryRow } from '@/types/admin'
import { fetchAdminStories } from '@/services/admin'

const route = useRoute()
const router = useRouter()
const storyId = route.params.storyId ? String(route.params.storyId) : 'new'

const story = ref<AdminStoryRow | null>(null)
const loading = ref(true)
const isNew = storyId === 'new'

const title = ref('')
const subtitle = ref('')
const cefr = ref('B1')
const status = ref<'draft' | 'published' | 'pending'>('draft')
const chapters = ref<{ id: string; order: number; title: string }[]>([])

const cefrOptions = [
  { label: 'A1', value: 'A1' },
  { label: 'A2', value: 'A2' },
  { label: 'B1', value: 'B1' },
  { label: 'B2', value: 'B2' },
  { label: 'C1', value: 'C1' }
]

const statusOptions = [
  { label: '草稿', value: 'draft' },
  { label: '待审核', value: 'pending' },
  { label: '已发布', value: 'published' }
]

onMounted(async () => {
  if (!isNew) {
    const rows = (await fetchAdminStories()).rows
    story.value = rows.find(r => r.id === storyId) ?? null
    if (story.value) {
      title.value = story.value.title
      subtitle.value = story.value.subtitle
      cefr.value = story.value.cefr
      status.value = story.value.status
    }
  }
  loading.value = false
})

function handleSave() {
  console.log('save', { title: title.value, subtitle: subtitle.value, cefr: cefr.value, status: status.value })
}

function handleCancel() {
  router.back()
}

function handleAddChapter() {
  const nextOrder = chapters.value.length + 1
  chapters.value.push({ id: `new-${nextOrder}`, order: nextOrder, title: `Chapter ${nextOrder.toString().padStart(2, '0')}` })
}

function handleDeleteChapter(idx: number) {
  chapters.value.splice(idx, 1)
}
</script>

<template>
  <AdminLayout active="editor">
    <BaseLoading v-if="loading" />

    <div v-else class="flex flex-col gap-6 min-w-0 max-w-3xl">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-h1 font-bold text-text-primary">{{ isNew ? '新建故事' : '编辑故事' }}</h1>
          <p class="text-body text-text-secondary mt-1">{{ isNew ? '创建新的学习故事' : `编辑: ${story?.title ?? storyId}` }}</p>
        </div>
        <div class="flex items-center gap-2">
          <BaseButton variant="outline" @click="handleCancel">取消</BaseButton>
          <BaseButton @click="handleSave">保存</BaseButton>
        </div>
      </div>

      <BaseCard padding="lg">
        <div class="flex flex-col gap-4">
          <BaseInput v-model="title" label="故事标题" placeholder="输入故事标题" />
          <BaseInput v-model="subtitle" label="副标题" placeholder="输入副标题" />
          <div class="grid grid-cols-2 gap-4">
            <BaseSelect v-model="cefr" label="CEFR 级别" :options="cefrOptions" />
            <BaseSelect v-model="status" label="状态" :options="statusOptions" />
          </div>
        </div>
      </BaseCard>

      <BaseCard padding="lg">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-h3 font-semibold text-text-primary">章节列表</h2>
          <BaseButton size="sm" @click="handleAddChapter">
            <span class="material-symbols-outlined text-[16px]">add</span>
            添加章节
          </BaseButton>
        </div>
        <div class="flex flex-col gap-2">
          <div
            v-for="(ch, idx) in chapters"
            :key="ch.id"
            class="flex items-center gap-3 p-3 rounded-lg bg-brand-background"
          >
            <span class="text-caption text-text-tertiary w-8">{{ ch.order.toString().padStart(2, '0') }}</span>
            <span class="flex-1 text-body text-text-primary">{{ ch.title }}</span>
            <button
              type="button"
              class="w-7 h-7 rounded-pill flex items-center justify-center text-text-secondary hover:bg-brand-tintSoft transition-colors"
              @click="handleDeleteChapter(idx)"
            >
              <span class="material-symbols-outlined text-[16px]">delete</span>
            </button>
          </div>
          <div v-if="!chapters.length" class="text-center py-8 text-caption text-text-tertiary">
            暂无章节，点击添加
          </div>
        </div>
      </BaseCard>

      <BaseCard v-if="!isNew && story" padding="lg">
        <h2 class="text-h3 font-semibold text-text-primary mb-4">词汇编辑</h2>
        <div class="flex flex-col gap-3">
          <div class="flex items-center gap-3 p-3 rounded-lg bg-brand-background">
            <span class="text-caption text-text-tertiary w-20">word</span>
            <span class="text-caption text-text-tertiary w-32">phonetic</span>
            <span class="flex-1 text-caption text-text-tertiary">meaning</span>
          </div>
          <div class="text-center py-4 text-caption text-text-tertiary">
            词汇编辑功能开发中...
          </div>
        </div>
      </BaseCard>
    </div>
  </AdminLayout>
</template>
