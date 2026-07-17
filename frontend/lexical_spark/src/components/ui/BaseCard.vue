<script setup lang="ts">
import { useSlots, computed } from 'vue'

type Padding = 'none' | 'sm' | 'md' | 'lg'
type Radius = 'sm' | 'md' | 'lg' | 'full'
type Shadow = 'none' | 'sm' | 'md' | 'lg'
type CardTag = 'article' | 'section' | 'div'

const PADDING_MAP: Record<Padding, string> = {
  none: 'p-0',
  sm: 'p-4',
  md: 'p-6',
  lg: 'p-8'
}

const RADIUS_MAP: Record<Radius, string> = {
  sm: 'rounded-lg',
  md: 'rounded-xl',
  lg: 'rounded-2xl',
  full: 'rounded-full'
}

const SHADOW_MAP: Record<Shadow, string> = {
  none: '',
  sm: 'shadow-sm',
  md: 'shadow-ambient',
  lg: 'shadow-lg'
}

interface Props {
  padding?: Padding
  radius?: Radius
  shadow?: Shadow
  border?: boolean
  hover?: boolean
  clickable?: boolean
  loading?: boolean
  disabled?: boolean
  headerDivider?: boolean
  tag?: CardTag
}

const props = withDefaults(defineProps<Props>(), {
  padding: 'lg',
  radius: 'lg',
  shadow: 'md',
  border: true,
  hover: false,
  clickable: false,
  loading: false,
  disabled: false,
  headerDivider: false,
  tag: 'article'
})

const emit = defineEmits<{
  (e: 'click', ev: MouseEvent | KeyboardEvent): void
}>()

const slots = useSlots()
const hasHeader = computed(() => !!slots.header)
const hasActions = computed(() => !!slots.actions)
const hasFooter = computed(() => !!slots.footer)
const hasBody = computed(() => !!slots.body)
const hasDefault = computed(() => !!slots.default)

const rootClass = computed(() => [
  'bg-brand-surface',
  RADIUS_MAP[props.radius],
  PADDING_MAP[props.padding],
  SHADOW_MAP[props.shadow],
  props.border && 'border border-brand-border',
  'transition-all duration-200 ease-out',
  props.hover && !props.disabled && !props.loading && 'hover:shadow-lg',
  props.clickable && !props.disabled && !props.loading && 'cursor-pointer',
  props.disabled && 'opacity-50 cursor-not-allowed pointer-events-none'
])

const headerClass = computed(() => [
  'flex items-start gap-4 mb-6',
  props.headerDivider && 'pb-4 border-b border-brand-border'
])

const ariaAttributes = computed(() => {
  if (props.disabled) return { 'aria-disabled': 'true' }
  if (props.loading) return { 'aria-busy': 'true' }
  if (props.clickable) return { role: 'button', tabindex: 0 }
  return {}
})

function handleClick(ev: MouseEvent | KeyboardEvent) {
  if (props.disabled || props.loading) return
  emit('click', ev)
}

function handleKeydown(ev: KeyboardEvent) {
  if (!props.clickable) return
  if (ev.key === 'Enter' || ev.key === ' ') {
    ev.preventDefault()
    handleClick(ev)
  }
}
</script>

<template>
  <component
    :is="props.tag"
    :class="rootClass"
    v-bind="ariaAttributes"
    @click="handleClick"
    @keydown="handleKeydown"
  >
    <header
      v-if="(hasHeader || hasActions) && !props.loading"
      :class="headerClass"
    >
      <div v-if="hasHeader" class="flex-1 min-w-0">
        <slot name="header" />
      </div>
      <div v-if="hasActions" class="flex-shrink-0">
        <slot name="actions" />
      </div>
    </header>

    <div v-if="props.loading" class="space-y-3">
      <div class="h-4 bg-brand-background rounded-pill animate-pulse w-[80%]" />
      <div class="h-4 bg-brand-background rounded-pill animate-pulse w-[60%]" />
      <div class="h-4 bg-brand-background rounded-pill animate-pulse w-[70%]" />
    </div>
    <template v-else>
      <slot name="body">
        <slot />
      </slot>
    </template>

    <div
      v-if="hasFooter && !props.loading"
      class="mt-6 pt-6 border-t border-brand-border"
    >
      <slot name="footer" />
    </div>
  </component>
</template>
