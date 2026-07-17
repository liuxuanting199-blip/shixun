<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import StoryCard from '@/components/business/StoryCard.vue'
import BaseTabs from '@/components/ui/BaseTabs.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import BaseEmpty from '@/components/ui/BaseEmpty.vue'
import type { Story, StoryFilter } from '@/types/story'
import { fetchStories } from '@/services/story'

const router = useRouter()
const stories = ref<Story[]>([])
const filter = ref<StoryFilter | null>(null)
const activeTab = ref('全部')
const loading = ref(true)

onMounted(async () => {
  const result = await fetchStories()
  stories.value = result.stories
  filter.value = result.filter
  activeTab.value = result.filter.active
  loading.value = false
})

const tabs = filter.value
  ? filter.value.categories.map(cat => ({ id: cat, label: cat }))
  : []

function handleTabChange(tab: { id: string | number }) {
  activeTab.value = String(tab.id)
}

function handleStoryClick(story: Story) {
  router.push(`/reading/${story.id}/chapter-01`)
}
</script>

<template>
  <DefaultLayout>
    <div class="flex flex-col gap-6">
      <div>
        <h1 class="text-h1 text-text-primary">故事中心</h1>
        <p class="text-body text-text-secondary mt-1">选择适合您水平的故事，开始学习</p>
      </div>

      <BaseTabs
        v-if="tabs.length"
        v-model="activeTab"
        :tabs="tabs"
        variant="pill"
        @change="handleTabChange"
      />

      <BaseLoading v-if="loading" />

      <template v-else-if="stories.length">
        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
          <StoryCard
            v-for="story in stories"
            :key="story.id"
            :title="story.title"
            :chapter-info="`共 ${story.totalChapters} 章`"
            :cover="story.cover"
            :progress="story.progress ?? 0"
            @click="handleStoryClick(story)"
          />
        </div>
      </template>

      <BaseEmpty
        v-else
        icon="auto_stories"
        title="暂无故事"
        description="故事中心正在更新中，请稍后再来看看"
      />
    </div>
  </DefaultLayout>
</template>
