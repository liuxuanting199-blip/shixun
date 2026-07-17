<script setup lang="ts">
import { computed } from 'vue'

type Color = 'brand' | 'success' | 'warning' | 'danger'
type Size = 'sm' | 'md' | 'lg'

interface Props {
  value: number
  max?: number
  color?: Color
  size?: Size
  showLabel?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  max: 100,
  color: 'brand',
  size: 'md',
  showLabel: false
})

const percent = computed(() => {
  const v = (props.value / props.max) * 100
  return Math.min(100, Math.max(0, v))
})

const SIZE_TRACK: Record<Size, string> = {
  sm: 'h-1',
  md: 'h-2',
  lg: 'h-3'
}
const SIZE_FILL: Record<Size, string> = {
  sm: 'h-1',
  md: 'h-2',
  lg: 'h-3'
}
const FILL_COLOR: Record<Color, string> = {
  brand: 'bg-brand',
  success: 'bg-semantic-success',
  warning: 'bg-semantic-warning',
  danger: 'bg-semantic-error'
}
const TEXT_SIZE: Record<Size, string> = {
  sm: 'text-[10px]',
  md: 'text-label',
  lg: 'text-caption'
}

const fillStyle = computed(() => ({ width: `${percent.value}%` }))
</script>

<template>
  <div class="flex items-center gap-2 w-full">
    <div
      class="flex-1 bg-brand-background rounded-pill overflow-hidden"
      :class="SIZE_TRACK[props.size]"
      role="progressbar"
      :aria-valuenow="props.value"
      :aria-valuemin="0"
      :aria-valuemax="props.max"
    >
      <div
        class="h-full rounded-pill transition-all duration-300 ease-out"
        :class="[SIZE_FILL[props.size], FILL_COLOR[props.color]]"
        :style="fillStyle"
      />
    </div>
    <span
      v-if="props.showLabel"
      class="font-medium text-text-primary whitespace-nowrap"
      :class="TEXT_SIZE[props.size]"
    >
      {{ Math.round(percent) }}%
    </span>
  </div>
</template>
