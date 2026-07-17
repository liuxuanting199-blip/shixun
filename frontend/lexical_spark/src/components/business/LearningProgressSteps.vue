<script setup lang="ts">
interface Step {
  id: string
  label: string
  icon: string
}

interface Props {
  steps?: Step[]
  current?: number
  currentLabel?: string
}

const props = withDefaults(defineProps<Props>(), {
  steps: () => [
    { id: 'reading', label: '阅读', icon: 'check' },
    { id: 'listening', label: '听力', icon: 'graphic_eq' },
    { id: 'speaking', label: '口语', icon: 'mic' },
    { id: 'writing', label: '写作', icon: 'edit_note' },
    { id: 'done', label: '完成', icon: 'flag' }
  ],
  current: 0,
  currentLabel: '进行中'
})

function circleClass(idx: number): string {
  if (idx < props.current) return 'bg-brand text-text-inverse border-brand'
  if (idx === props.current) return 'bg-brand-surface text-brand border-brand shadow-card'
  return 'bg-brand-background text-text-secondary border-brand-border opacity-60'
}

function labelClass(idx: number): string {
  return idx === props.current ? 'text-brand font-semibold' : 'text-text-secondary'
}
</script>

<template>
  <div class="flex items-start justify-between gap-2 w-full">
    <div
      v-for="(step, idx) in props.steps"
      :key="step.id"
      class="flex flex-col items-center gap-1 flex-1 min-w-0"
    >
      <div
        :class="['w-9 h-9 rounded-full border-2 flex items-center justify-center transition-all', circleClass(idx)]"
      >
        <span v-if="idx < props.current" class="material-symbols-outlined text-[18px]">check</span>
        <span v-else-if="idx === props.current" class="w-3 h-3 rounded-full bg-brand"></span>
        <span v-else class="material-symbols-outlined text-[18px]">{{ step.icon }}</span>
      </div>
      <span class="text-caption whitespace-nowrap" :class="labelClass(idx)">{{ step.label }}</span>
      <span
        v-if="idx === props.current"
        class="text-caption text-brand -mt-1 whitespace-nowrap"
      >
        {{ props.currentLabel }}
      </span>
    </div>
  </div>
</template>
