<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import BaseAvatar from '@/components/ui/BaseAvatar.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseTag from '@/components/ui/BaseTag.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import StatsGrid from '@/components/business/StatsGrid.vue'
import StatTile from '@/components/business/StatTile.vue'
import LearningJourney from '@/components/business/LearningJourney.vue'
import type { UserProfile, UserStats } from '@/types/user'
import { fetchProfile } from '@/services/profile'

const profile = ref<UserProfile | null>(null)
const stats = ref<UserStats | null>(null)
const loading = ref(true)

onMounted(async () => {
  const result = await fetchProfile()
  profile.value = result.profile
  stats.value = result.stats
  loading.value = false
})

const radarLabels = computed(() => stats.value ? [
  { label: '词汇', value: stats.value.radar.vocabulary },
  { label: '语法', value: stats.value.radar.grammar },
  { label: '听力', value: stats.value.radar.listening },
  { label: '口语', value: stats.value.radar.speaking },
  { label: '阅读', value: stats.value.radar.reading }
] : [])

const totalActivity = computed(() => {
  if (!stats.value) return 0
  return stats.value.heatmap.flat().reduce((sum, cell) => sum + cell.level, 0)
})
</script>

<template>
  <DefaultLayout>
    <BaseLoading v-if="loading" />

    <div v-else-if="profile && stats" class="flex flex-col gap-6">
      <BaseCard padding="lg">
        <div class="flex items-center gap-4">
          <BaseAvatar :src="profile.avatar" :name="profile.nickname" size="xl" />
          <div class="flex-1 min-w-0">
            <h1 class="text-h2 font-bold text-text-primary">{{ profile.nickname }}</h1>
            <p class="text-body text-text-secondary mt-0.5">{{ profile.email }}</p>
            <div class="flex items-center gap-2 mt-2 flex-wrap">
              <BaseTag variant="active">{{ profile.cefr }}</BaseTag>
              <BaseTag v-if="profile.plan === 'premium'">Premium</BaseTag>
              <span class="text-caption text-text-secondary">
                {{ profile.streakDays }} 天连续学习
              </span>
            </div>
          </div>
        </div>
      </BaseCard>

      <StatsGrid :columns="4">
        <StatTile icon="calendar_today" :value="stats.activeDays" label="活跃天数" />
        <StatTile icon="timer" :value="stats.studyHours" label="学习时长(小时)" />
        <StatTile icon="menu_book" :value="stats.learnedChapters" label="已学章节" />
        <StatTile icon="sort_by_alpha" :value="stats.vocabSize" label="掌握词汇" />
      </StatsGrid>

      <BaseCard padding="lg">
        <h2 class="text-h3 font-semibold text-text-primary mb-4">能力雷达</h2>
        <div class="flex flex-wrap gap-3">
          <div
            v-for="item in radarLabels"
            :key="item.label"
            class="flex flex-col items-center gap-1 min-w-[80px]"
          >
            <div class="w-16 h-16 rounded-full border-4 border-brand-background relative flex items-center justify-center"
              :style="{ borderColor: `rgb(var(--color-brand) / ${item.value / 100})` }"
            >
              <span class="text-h3 font-bold text-text-primary">{{ item.value }}</span>
            </div>
            <span class="text-caption text-text-secondary">{{ item.label }}</span>
          </div>
        </div>
      </BaseCard>

      <BaseCard padding="lg">
        <h2 class="text-h3 font-semibold text-text-primary mb-4">学习热力图</h2>
        <div class="flex flex-col gap-1">
          <div
            v-for="(week, wIdx) in stats.heatmap"
            :key="wIdx"
            class="flex gap-1"
          >
            <div
              v-for="(cell, dIdx) in week"
              :key="dIdx"
              class="w-3 h-3 rounded-[2px] transition-colors"
              :class="cell.level === 0 ? 'bg-brand-background' : `bg-brand opacity-${30 + cell.level * 20}`"
              :title="`Level ${cell.level}`"
            />
          </div>
        </div>
        <div class="flex items-center gap-2 mt-3 text-caption text-text-secondary">
          <span>少</span>
          <div class="flex gap-1">
            <div class="w-3 h-3 rounded-[2px] bg-brand-background" />
            <div class="w-3 h-3 rounded-[2px] bg-brand opacity-30" />
            <div class="w-3 h-3 rounded-[2px] bg-brand opacity-50" />
            <div class="w-3 h-3 rounded-[2px] bg-brand opacity-70" />
            <div class="w-3 h-3 rounded-[2px] bg-brand" />
          </div>
          <span>多</span>
        </div>
      </BaseCard>

      <LearningJourney
        :levels="['A1', 'A2', 'B1', 'B2', 'C1']"
        :current-index="2"
        current-label="B1 进行中"
      />
    </div>
  </DefaultLayout>
</template>
