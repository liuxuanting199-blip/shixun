<script setup lang="ts">
type Placement = 'top' | 'bottom' | 'left' | 'right'

interface Props {
  text: string
  placement?: Placement
}

const props = withDefaults(defineProps<Props>(), {
  placement: 'top'
})

const ARROW_CLASS: Record<Placement, string> = {
  top: 'top-full left-1/2 -translate-x-1/2 border-l border-b border-brand-border',
  bottom: 'bottom-full left-1/2 -translate-x-1/2 border-r border-t border-brand-border',
  left: 'left-full top-1/2 -translate-y-1/2 border-r border-b border-brand-border',
  right: 'right-full top-1/2 -translate-y-1/2 border-l border-t border-brand-border'
}

const TOOLTIP_CLASS: Record<Placement, string> = {
  top: 'bottom-full left-1/2 -translate-x-1/2 mb-2',
  bottom: 'top-full left-1/2 -translate-x-1/2 mt-2',
  left: 'right-full top-1/2 -translate-y-1/2 mr-2',
  right: 'left-full top-1/2 -translate-y-1/2 ml-2'
}
</script>

<template>
  <span class="relative inline-flex group">
    <slot />
    <span
      role="tooltip"
      class="pointer-events-none absolute z-50 px-2.5 py-1 text-label font-medium text-text-primary whitespace-nowrap bg-brand-surface border border-brand-border rounded-md shadow-ambient opacity-0 invisible group-hover:opacity-100 group-hover:visible group-focus-within:opacity-100 group-focus-within:visible transition-opacity duration-150"
      :class="TOOLTIP_CLASS[props.placement]"
    >
      {{ props.text }}
      <span
        class="absolute w-2 h-2 bg-brand-surface rotate-45"
        :class="ARROW_CLASS[props.placement]"
      />
    </span>
  </span>
</template>
