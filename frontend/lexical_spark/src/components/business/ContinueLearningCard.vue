<script setup lang="ts">
import { computed } from 'vue'
import BaseCard from '../ui/BaseCard.vue'
import BaseBadge from '../ui/BaseBadge.vue'

export interface Badge {
  text: string
  icon?: string
  variant?: 'brand' | 'muted'
}

interface Props {
  title: string
  subtitle: string
  progress: number
  badges?: Badge[]
}

const props = withDefaults(defineProps<Props>(), {
  badges: () => []
})

const clipPath = computed(() =>
  `polygon(50% 50%, 50% 0, 100% 0, 100% 100%, 0 100%, 0 ${props.progress}%, 50% 50%)`
)
</script>

<template>
  <BaseCard>
    <div class="flex justify-between items-start gap-4">
      <div class="flex-1 flex flex-col gap-2 min-w-0">
        <div v-if="props.badges.length" class="flex items-center gap-2 flex-wrap">
          <BaseBadge
            v-for="(b, idx) in props.badges"
            :key="idx"
            :variant="b.variant"
            :icon="b.icon"
          >
            {{ b.text }}
          </BaseBadge>
        </div>
        <h2 class="text-h2 text-text-primary mt-2">{{ props.title }}</h2>
        <p class="text-body text-text-secondary">{{ props.subtitle }}</p>
      </div>
      <div class="w-16 h-16 rounded-full border-4 border-brand-background flex items-center justify-center relative flex-shrink-0">
        <div
          class="absolute inset-0 rounded-full border-4 border-brand"
          :style="{ clipPath }"
        />
        <span class="text-label text-text-primary font-bold relative z-10">{{ props.progress }}%</span>
      </div>
    </div>
    <slot />
  </BaseCard>
</template>
