<script setup lang="ts">
import { useRoute } from 'vue-router'
import LearnLayout from '@/layouts/LearnLayout.vue'
import PagePlaceholder from '@/components/ui/PagePlaceholder.vue'

const route = useRoute()
const chapterId = String(route.params.chapterId)
</script>

<template>
  <LearnLayout :current-step="4" :chapter-title="`第05章 · 商务面试`">
    <template #badges>
      <span class="px-3 py-1 rounded-pill bg-brand-background text-text-secondary text-label">B1</span>
      <span class="px-3 py-1 rounded-pill bg-brand-background text-text-secondary text-label">商务</span>
      <span class="px-3 py-1 rounded-pill bg-brand-background text-text-secondary text-label flex items-center gap-1">
        <span class="material-symbols-outlined text-[14px]">schedule</span> 45 分钟
      </span>
    </template>
    <PagePlaceholder>
      <p class="text-caption text-text-tertiary mt-2">chapterId: {{ chapterId }}</p>
    </PagePlaceholder>
  </LearnLayout>
</template>
