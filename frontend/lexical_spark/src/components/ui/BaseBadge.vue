<script setup lang="ts">
import { computed, useSlots } from 'vue'

type Variant = 'brand' | 'success' | 'warning' | 'danger' | 'info' | 'muted' | 'outline'
type Size = 'sm' | 'md' | 'lg'

const VARIANT_CLASS: Record<Variant, string> = {
  brand: 'bg-brand/10 text-brand',
  success: 'bg-semantic-successBg text-semantic-success',
  warning: 'bg-semantic-warningBg text-semantic-warning',
  danger: 'bg-semantic-errorBg text-semantic-error',
  info: 'bg-brand-tintSoft text-brand',
  muted: 'bg-brand-background text-text-secondary',
  outline: 'bg-transparent border border-brand text-brand hover:bg-brand-tintSoft'
}

const SIZE_CLASS: Record<Size, string> = {
  sm: 'h-6 px-2 text-label gap-1',
  md: 'h-7 px-3 text-label gap-1.5',
  lg: 'h-8 px-4 text-caption gap-2'
}

interface Props {
  variant?: Variant
  size?: Size
  rounded?: boolean
  icon?: string
  closable?: boolean
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'muted',
  size: 'md',
  rounded: true,
  closable: false,
  disabled: false
})

const emit = defineEmits<{
  (e: 'close'): void
}>()

const slots = useSlots()
const hasIconSlot = computed(() => !!slots.icon)

const rootClass = computed(() => [
  'inline-flex items-center font-medium leading-none whitespace-nowrap transition-colors duration-200',
  SIZE_CLASS[props.size],
  VARIANT_CLASS[props.variant],
  props.rounded ? 'rounded-full' : 'rounded-md',
  props.disabled && 'opacity-50 cursor-not-allowed pointer-events-none'
])

const iconSize = computed(() => {
  if (props.size === 'sm') return 'text-[14px]'
  if (props.size === 'md') return 'text-[16px]'
  return 'text-[18px]'
})

function onClose(ev: MouseEvent) {
  ev.stopPropagation()
  emit('close')
}
</script>

<template>
  <span :class="rootClass">
    <span
      v-if="props.icon || hasIconSlot"
      class="material-symbols-outlined leading-none"
      :class="iconSize"
    >
      <slot name="icon">{{ props.icon }}</slot>
    </span>
    <slot />
    <button
      v-if="props.closable"
      type="button"
      class="material-symbols-outlined hover:opacity-70 leading-none"
      :class="iconSize"
      aria-label="close"
      @click.stop="onClose"
    >
      close
    </button>
  </span>
</template>
