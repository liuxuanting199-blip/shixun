<script setup lang="ts">
interface Props {
  levels: string[]
  currentIndex: number
  currentLabel?: string
}

const props = withDefaults(defineProps<Props>(), {
  currentLabel: '进行中'
})

function circleClass(idx: number, current: number): string {
  const base = 'rounded-full border-2 flex items-center justify-center font-label font-semibold transition-all'
  if (idx === current) return `${base} w-10 h-10 border-brand text-brand shadow-card bg-brand-surface`
  if (idx < current) return `${base} w-8 h-8 border-brand text-text-inverse bg-brand`
  return `${base} w-8 h-8 border-brand-border text-text-secondary bg-brand-background`
}
</script>

<template>
  <div class="bg-brand-surface rounded-2xl p-6 border border-brand-border flex flex-col gap-4">
    <h3 class="text-h3 font-semibold text-text-primary">学习旅程</h3>
    <div class="relative flex justify-between items-center gap-2 py-4">
      <div class="absolute left-0 right-0 top-1/2 -translate-y-1/2 h-0.5 bg-brand-background z-0"></div>
      <div
        class="absolute top-1/2 -translate-y-1/2 h-0.5 bg-brand z-0 transition-all duration-300"
        :style="{
          left: 0,
          width: props.levels.length > 1
            ? `${(props.currentIndex / (props.levels.length - 1)) * 100}%`
            : '0%'
        }"
      />
      <div
        v-for="(lv, idx) in props.levels"
        :key="lv"
        class="relative z-10 flex flex-col items-center"
      >
        <div :class="circleClass(idx, props.currentIndex)">
          {{ lv }}
        </div>
        <span
          v-if="props.currentIndex === idx && props.currentLabel"
          class="absolute top-full mt-2 text-caption text-brand whitespace-nowrap"
        >
          {{ props.currentLabel }}
        </span>
      </div>
    </div>
  </div>
</template>
