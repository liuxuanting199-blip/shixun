<script setup lang="ts">
type Size = 'sm' | 'md' | 'lg'

interface Props {
  size?: Size
  text?: string
  center?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  center: true
})

const SIZE_DIM: Record<Size, string> = {
  sm: 'w-4 h-4 border-2',
  md: 'w-6 h-6 border-[3px]',
  lg: 'w-10 h-10 border-4'
}
const TEXT_SIZE: Record<Size, string> = {
  sm: 'text-label',
  md: 'text-caption',
  lg: 'text-body'
}
</script>

<template>
  <div
    :class="[
      'flex items-center gap-3',
      props.center && 'justify-center'
    ]"
    role="status"
    aria-live="polite"
  >
    <span
      class="rounded-full border-brand border-t-transparent animate-spin"
      :class="SIZE_DIM[props.size]"
    />
    <span
      v-if="props.text"
      class="text-text-secondary font-medium"
      :class="TEXT_SIZE[props.size]"
    >
      {{ props.text }}
    </span>
  </div>
</template>
