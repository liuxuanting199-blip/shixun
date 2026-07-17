<script setup lang="ts">
import { computed } from 'vue'

type Size = 'sm' | 'md' | 'lg'

interface Props {
  modelValue: string
  placeholder?: string
  size?: Size
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: '搜索...',
  size: 'md',
  disabled: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
  (e: 'search', val: string): void
  (e: 'clear'): void
}>()

const onInput = (ev: Event) => {
  const v = (ev.target as HTMLInputElement).value
  emit('update:modelValue', v)
}

const onClear = () => {
  emit('update:modelValue', '')
  emit('clear')
}

const onSubmit = () => emit('search', props.modelValue)

const SIZE_CLASS: Record<Size, string> = {
  sm: 'h-9 pl-9 pr-9 text-caption',
  md: 'h-11 pl-11 pr-11 text-body',
  lg: 'h-13 pl-13 pr-13 text-h3'
}

const ICON_SIZE: Record<Size, string> = {
  sm: 'text-[16px]',
  md: 'text-[20px]',
  lg: 'text-[24px]'
}

const showClear = computed(() => props.modelValue.length > 0)
</script>

<template>
  <form class="relative block w-full" @submit.prevent="onSubmit">
    <span
      class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary pointer-events-none"
      :class="ICON_SIZE[props.size]"
    >
      search
    </span>
    <input
      type="search"
      :value="props.modelValue"
      :placeholder="props.placeholder"
      :disabled="props.disabled"
      class="w-full bg-brand-surface border border-brand-border rounded-lg text-text-primary placeholder:text-text-tertiary focus:outline-none focus:border-brand focus:ring-2 focus:ring-brand/20 transition-all"
      :class="SIZE_CLASS[props.size]"
      @input="onInput"
    />
    <button
      v-if="showClear && !props.disabled"
      type="button"
      class="absolute right-3 top-1/2 -translate-y-1/2 material-symbols-outlined text-text-secondary hover:text-text-primary"
      :class="ICON_SIZE[props.size]"
      aria-label="清空"
      @click="onClear"
    >
      close
    </button>
  </form>
</template>
