<script setup lang="ts">
import { computed } from 'vue'

type Size = 'xs' | 'sm' | 'md' | 'lg' | 'xl'
type Shape = 'circle' | 'square'

interface Props {
  src?: string
  name?: string
  alt?: string
  size?: Size
  shape?: Shape
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  shape: 'circle'
})

const SIZE_CLASS: Record<Size, string> = {
  xs: 'w-8 h-8 text-label',
  sm: 'w-10 h-10 text-caption',
  md: 'w-12 h-12 text-body',
  lg: 'w-16 h-16 text-h3',
  xl: 'w-20 h-20 text-h2'
}

const SHAPE_CLASS: Record<Shape, string> = {
  circle: 'rounded-full',
  square: 'rounded-md'
}

const initials = computed(() => {
  if (!props.name) return ''
  const parts = props.name.trim().split(/\s+/).filter(Boolean)
  if (!parts.length) return ''
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase()
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
})

const showFallback = computed(() => !props.src)
</script>

<template>
  <span
    :class="[
      'inline-flex items-center justify-center overflow-hidden bg-brand-surface border border-brand-border flex-shrink-0 select-none',
      SIZE_CLASS[props.size],
      SHAPE_CLASS[props.shape]
    ]"
    role="img"
    :aria-label="props.alt ?? props.name ?? 'avatar'"
  >
    <img
      v-if="props.src"
      :src="props.src"
      :alt="props.alt ?? props.name ?? ''"
      class="w-full h-full object-cover"
    />
    <span
      v-else-if="initials"
      class="font-bold text-brand-text-primary"
      :class="props.size === 'xs' || props.size === 'sm' ? 'text-label' : ''"
    >
      {{ initials }}
    </span>
    <span
      v-else
      class="material-symbols-outlined text-text-secondary"
      :class="props.size === 'xs' || props.size === 'sm' ? 'text-[16px]' : 'text-[24px]'"
    >
      person
    </span>
  </span>
</template>
