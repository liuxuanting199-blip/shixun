<script setup lang="ts">
type Size = 'sm' | 'md'

interface Props {
  modelValue: boolean
  size?: Size
  disabled?: boolean
  label?: string
  ariaLabel?: string
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  disabled: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void
  (e: 'change', val: boolean): void
}>()

function toggle() {
  if (props.disabled) return
  emit('update:modelValue', !props.modelValue)
  emit('change', !props.modelValue)
}

const SIZE_TRACK: Record<Size, string> = {
  sm: 'w-9 h-5',
  md: 'w-11 h-6'
}
const SIZE_DOT: Record<Size, string> = {
  sm: 'w-4 h-4 translate-x-4',
  md: 'w-5 h-5 translate-x-5'
}
</script>

<template>
  <label
    class="inline-flex items-center gap-3 select-none"
    :class="props.disabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'"
  >
    <button
      type="button"
      role="switch"
      :aria-checked="props.modelValue"
      :aria-label="props.ariaLabel"
      :disabled="props.disabled"
      class="relative inline-flex items-center rounded-full transition-colors duration-200"
      :class="[SIZE_TRACK[props.size], props.modelValue ? 'bg-brand' : 'bg-brand-background border border-brand-border']"
      @click="toggle"
    >
      <span
        class="absolute left-0.5 top-0.5 bg-brand-surface rounded-full shadow-sm transition-transform duration-200"
        :class="[SIZE_DOT[props.size].split(' ')[0], SIZE_DOT[props.size].split(' ')[1], props.modelValue ? SIZE_DOT[props.size].split(' ')[2] : 'translate-x-0']"
      />
    </button>
    <span v-if="props.label" class="text-body text-text-primary">{{ props.label }}</span>
  </label>
</template>
