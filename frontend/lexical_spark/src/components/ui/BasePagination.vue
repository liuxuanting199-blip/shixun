<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  modelValue: number
  total: number
  pageSize?: number
  showEdges?: boolean
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  pageSize: 10,
  showEdges: true,
  disabled: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: number): void
}>()

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))

const items = computed<(number | '...')[]>(() => {
  const total = totalPages.value
  const cur = props.modelValue
  if (total <= 7) {
    return Array.from({ length: total }, (_, i) => i + 1)
  }
  const out: (number | '...')[] = [1]
  if (props.showEdges && cur > 4) out.push('...')
  const start = Math.max(2, cur - 1)
  const end = Math.min(total - 1, cur + 1)
  for (let i = start; i <= end; i++) out.push(i)
  if (props.showEdges && cur < total - 3) out.push('...')
  out.push(total)
  return out
})

function go(p: number | '...') {
  if (props.disabled || p === '...') return
  const n = typeof p === 'number' ? p : 0
  if (n >= 1 && n <= totalPages.value && n !== props.modelValue) {
    emit('update:modelValue', n)
  }
}
</script>

<template>
  <nav class="flex items-center gap-1" aria-label="pagination">
    <button
      type="button"
      class="w-9 h-9 rounded-md flex items-center justify-center text-text-secondary hover:bg-brand-background hover:text-text-primary transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
      :disabled="props.disabled || props.modelValue <= 1"
      aria-label="previous"
      @click="go(props.modelValue - 1)"
    >
      <span class="material-symbols-outlined text-[20px]">chevron_left</span>
    </button>
    <button
      v-for="(p, idx) in items"
      :key="idx"
      type="button"
      :disabled="p === '...' || props.disabled"
      :aria-current="p === props.modelValue ? 'page' : undefined"
      class="min-w-[36px] h-9 px-2 rounded-md text-caption font-medium transition-colors"
      :class="[
        p === props.modelValue
          ? 'bg-brand text-text-inverse'
          : p === '...'
          ? 'text-text-tertiary cursor-default'
          : 'text-text-secondary hover:bg-brand-background hover:text-text-primary'
      ]"
      @click="go(p)"
    >
      {{ p }}
    </button>
    <button
      type="button"
      class="w-9 h-9 rounded-md flex items-center justify-center text-text-secondary hover:bg-brand-background hover:text-text-primary transition-colors disabled:opacity-40 disabled:cursor-not-allowed"
      :disabled="props.disabled || props.modelValue >= totalPages"
      aria-label="next"
      @click="go(props.modelValue + 1)"
    >
      <span class="material-symbols-outlined text-[20px]">chevron_right</span>
    </button>
  </nav>
</template>
