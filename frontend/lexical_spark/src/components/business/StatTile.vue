<script setup lang="ts">
type Trend = 'up' | 'down' | 'flat'

interface Props {
  icon: string
  value: string | number
  label: string
  trend?: { direction: Trend; text: string }
}

const props = defineProps<Props>()

function trendIcon(d: Trend): string {
  if (d === 'up') return 'trending_up'
  if (d === 'down') return 'trending_down'
  return 'trending_flat'
}

function trendColor(d: Trend): string {
  if (d === 'up') return 'text-semantic-success'
  if (d === 'down') return 'text-semantic-error'
  return 'text-text-secondary'
}
</script>

<template>
  <div class="bg-brand-surface rounded-xl p-4 border border-brand-border flex flex-col gap-1 transition-shadow hover:shadow-card">
    <div class="flex items-start justify-between gap-2">
      <span class="material-symbols-outlined text-text-secondary text-[20px] leading-none">{{ props.icon }}</span>
      <span
        v-if="props.trend"
        class="flex items-center gap-0.5 text-label font-medium leading-none"
        :class="trendColor(props.trend.direction)"
      >
        <span class="material-symbols-outlined text-[14px]">{{ trendIcon(props.trend.direction) }}</span>
        {{ props.trend.text }}
      </span>
    </div>
    <span class="text-h3 font-bold text-text-primary mt-2">{{ props.value }}</span>
    <span class="text-caption text-text-secondary">{{ props.label }}</span>
  </div>
</template>
