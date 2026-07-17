<script setup lang="ts">
type Size = 'sm' | 'md'

export interface ToggleOption {
  label: string
  value: string | number
  icon?: string
}

interface Props {
  modelValue: string | number
  options: ToggleOption[]
  size?: Size
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  disabled: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: string | number): void
  (e: 'change', val: string | number): void
}>()

const SIZE_BTN: Record<Size, string> = {
  sm: 'px-3 h-8 text-label gap-1',
  md: 'px-4 h-10 text-caption gap-2'
}
const ICON_SIZE: Record<Size, string> = {
  sm: 'text-[16px]',
  md: 'text-[18px]'
}
</script>

<template>
  <div
    role="radiogroup"
    class="inline-flex bg-brand-background rounded-lg p-1 gap-1"
    :class="props.disabled && 'opacity-50 pointer-events-none'"
  >
    <button
      v-for="opt in props.options"
      :key="String(opt.value)"
      type="button"
      role="radio"
      :aria-checked="props.modelValue === opt.value"
      class="inline-flex items-center justify-center font-medium rounded-md transition-all duration-200"
      :class="[
        SIZE_BTN[props.size],
        props.modelValue === opt.value
          ? 'bg-brand-surface text-brand shadow-sm'
          : 'text-text-secondary hover:text-text-primary'
      ]"
      @click="emit('update:modelValue', opt.value); emit('change', opt.value)"
    >
      <span v-if="opt.icon" class="material-symbols-outlined leading-none" :class="ICON_SIZE[props.size]">
        {{ opt.icon }}
      </span>
      <span>{{ opt.label }}</span>
    </button>
  </div>
</template>
