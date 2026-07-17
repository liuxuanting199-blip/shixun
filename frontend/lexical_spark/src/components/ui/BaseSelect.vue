<script setup lang="ts">
import { computed } from 'vue'

type Size = 'sm' | 'md' | 'lg'

export interface SelectOption {
  label: string
  value: string | number
  disabled?: boolean
}

interface Props {
  modelValue: string | number
  options: SelectOption[]
  placeholder?: string
  disabled?: boolean
  size?: Size
}

const props = withDefaults(defineProps<Props>(), {
  disabled: false,
  size: 'md'
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: string | number): void
  (e: 'change', val: string | number): void
}>()

const onChange = (ev: Event) => {
  const v = (ev.target as HTMLSelectElement).value
  const matched = props.options.find((o) => String(o.value) === v)
  const emitValue = matched ? matched.value : v
  emit('update:modelValue', emitValue)
  emit('change', emitValue)
}

const SIZE_CLASS: Record<Size, string> = {
  sm: 'h-9 pl-3 pr-9 text-caption rounded-md',
  md: 'h-11 pl-3.5 pr-11 text-body rounded-lg',
  lg: 'h-13 pl-4 pr-13 text-h3 rounded-lg'
}
const ICON_SIZE: Record<Size, string> = {
  sm: 'text-[16px]',
  md: 'text-[20px]',
  lg: 'text-[24px]'
}

const inputClass = computed(() => [
  'w-full appearance-none bg-brand-surface border border-brand-border text-text-primary focus:outline-none focus:border-brand focus:ring-2 focus:ring-brand/20 transition-all',
  SIZE_CLASS[props.size],
  props.disabled && 'opacity-60 cursor-not-allowed'
])
</script>

<template>
  <div class="relative w-full">
    <select
      :value="String(props.modelValue)"
      :disabled="props.disabled"
      :class="inputClass"
      @change="onChange"
    >
      <option v-if="props.placeholder" value="" disabled hidden>
        {{ props.placeholder }}
      </option>
      <option
        v-for="opt in props.options"
        :key="String(opt.value)"
        :value="String(opt.value)"
        :disabled="opt.disabled"
      >
        {{ opt.label }}
      </option>
    </select>
    <span
      class="material-symbols-outlined absolute right-3 top-1/2 -translate-y-1/2 text-text-secondary pointer-events-none"
      :class="ICON_SIZE[props.size]"
    >
      unfold_more
    </span>
  </div>
</template>
