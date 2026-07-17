<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import HeroBanner from '@/components/dashboard/HeroBanner.vue'
import ContinueLearningCard from '@/components/business/ContinueLearningCard.vue'
import StoryCard from '@/components/business/StoryCard.vue'
import StatsGrid from '@/components/business/StatsGrid.vue'
import StatTile from '@/components/business/StatTile.vue'
import LearningJourney from '@/components/business/LearningJourney.vue'
import FloatingAssistant from '@/components/business/FloatingAssistant.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import type { DashboardData } from '@/types/dashboard'
import { fetchDashboard } from '@/services/dashboard'

const router = useRouter()
const data = ref<DashboardData | null>(null)
const loading = ref(true)

onMounted(async () => {
  data.value = await fetchDashboard()
  loading.value = false
})

function handleContinue() {
  router.push('/reading/chapter-05')
}

function handleViewPlan() {
  router.push('/story-center')
}
</script>

<template>
  <DefaultLayout>
    <BaseLoading v-if="loading" />
    <template v-else-if="data">
      <div class="flex flex-col gap-8">
        <HeroBanner
          :title="data.hero.title"
          :subtitle="data.hero.subtitle"
          :hero-image-url="data.hero.imageUrl"
          @continue="handleContinue"
          @view-plan="handleViewPlan"
        />

        <ContinueLearningCard
          :title="data.todayChapter.title"
          :subtitle="data.todayChapter.subtitle"
          :progress="data.todayChapter.progress"
          :badges="data.todayChapter.badges"
        />

        <section class="flex flex-col gap-4">
          <div class="flex items-center justify-between">
            <h2 class="text-h3 font-semibold text-text-primary">我的故事</h2>
            <button
              type="button"
              class="text-brand text-label font-medium hover:underline flex items-center gap-1"
              @click="handleViewPlan"
            >
              查看全部
              <span class="material-symbols-outlined text-[16px]">arrow_forward</span>
            </button>
          </div>
          <StatsGrid :columns="2">
            <StoryCard
              v-for="story in data.stories"
              :key="story.id"
              :title="story.title"
              :chapter-info="story.chapterInfo"
              :cover="story.cover"
              :progress="story.progress"
              @click="handleViewPlan"
            />
          </StatsGrid>
        </section>

        <section class="flex flex-col gap-4">
          <h2 class="text-h3 font-semibold text-text-primary">学习数据</h2>
          <StatsGrid :columns="4">
            <StatTile
              v-for="stat in data.stats"
              :key="stat.label"
              :icon="stat.icon"
              :value="stat.value"
              :label="stat.label"
              :trend="stat.trend"
            />
          </StatsGrid>
        </section>

        <LearningJourney
          :levels="data.journey.levels"
          :current-index="data.journey.currentIndex"
          :current-label="data.journey.currentLabel"
        />

        <FloatingAssistant
          :title="data.ai.title"
          :body="data.ai.body"
          :cta-text="data.ai.ctaText"
          @action="handleContinue"
        />
      </div>
    </template>
  </DefaultLayout>
</template>
