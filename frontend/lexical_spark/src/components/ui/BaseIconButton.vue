<script setup lang="ts">
type Variant = 'brand' | 'muted' | 'ghost' | 'danger'
type Size = 'sm' | 'md' | 'lg'

interface Props {
  icon: string
  ariaLabel: string
  variant?: Variant
  size?: Size
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'ghost',
  size: 'md',
  disabled: false
})

const emit = defineEmits<{
  (e: 'click', ev: MouseEvent): void
}>()

const VARIANT_CLASS: Record<Variant, string> = {
  brand: 'text-brand hover:bg-brand/10',
  muted: 'text-text-secondary hover:bg-brand-background',
  ghost: 'text-text-secondary hover:bg-brand-background',
  danger: 'text-semantic-error hover:bg-semantic-errorBg'
}

const SIZE_CLASS: Record<Size, string> = {
  sm: 'p-1.5 text-[18px]',
  md: 'p-2 text-[20px]',
  lg: 'p-3 text-[28px]'
}

function onClick(ev: MouseEvent) {
  if (props.disabled) return
  emit('click', ev)
}
</script>

<template>
  <button
    type="button"
    :disabled="props.disabled"
    :aria-label="props.ariaLabel"
    :title="props.ariaLabel"
    class="inline-flex items-center justify-center rounded-pill transition-colors duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
    :class="[VARIANT_CLASS[props.variant], SIZE_CLASS[props.size]]"
    @click="onClick"
  >
    <span class="material-symbols-outlined leading-none">{{ props.icon }}</span>
  </button>
</template>
