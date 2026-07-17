<script setup lang="ts">
type Variant = 'text' | 'circle' | 'rect'

interface Props {
  variant?: Variant
  width?: string
  height?: string
  rounded?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'text',
  rounded: true
})

const VARIANT_CLASS: Record<Variant, string> = {
  text: 'h-3 rounded',
  circle: 'rounded-full',
  rect: 'rounded-md'
}
</script>

<template>
  <div
    class="bg-brand-background animate-pulse block"
    :class="[VARIANT_CLASS[props.variant], props.variant === 'text' && 'w-full', props.rounded && props.variant !== 'text' && 'rounded-md']"
    :style="{ width: props.width, height: props.height }"
  />
</template>
