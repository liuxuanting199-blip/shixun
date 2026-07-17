<script setup lang="ts">
type Variant = 'default' | 'active'
type Size = 'sm' | 'md'

interface Props {
  variant?: Variant
  size?: Size
  clickable?: boolean
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'default',
  size: 'md',
  clickable: false,
  disabled: false
})

const emit = defineEmits<{
  (e: 'click', ev: MouseEvent): void
}>()

const VARIANT_CLASS: Record<Variant, string> = {
  default: 'bg-brand-background text-text-secondary border border-brand-border',
  active: 'bg-brand/10 text-brand border border-brand/30'
}

const SIZE_CLASS: Record<Size, string> = {
  sm: 'px-3 py-1 text-label gap-1',
  md: 'px-4 py-1.5 text-body gap-1.5'
}

function onClick(ev: MouseEvent | KeyboardEvent) {
  if (props.disabled) return
  if (props.clickable) emit('click', ev as MouseEvent)
}
</script>

<template>
  <span
    :class="[
      'inline-flex items-center font-medium rounded-pill whitespace-nowrap transition-colors duration-200',
      SIZE_CLASS[props.size],
      VARIANT_CLASS[props.variant],
      props.clickable && !props.disabled && 'cursor-pointer hover:opacity-90',
      props.disabled && 'opacity-50 cursor-not-allowed pointer-events-none'
    ]"
    role="button"
    :tabindex="props.clickable && !props.disabled ? 0 : undefined"
    @click="onClick"
    @keydown.enter="onClick"
    @keydown.space.prevent="onClick"
  >
    <slot />
  </span>
</template>
