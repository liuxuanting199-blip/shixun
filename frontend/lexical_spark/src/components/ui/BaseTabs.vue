<script setup lang="ts">
type Variant = 'underline' | 'pill' | 'segmented'
type Size = 'sm' | 'md' | 'lg'

export interface Tab {
  id: string | number
  label: string
  icon?: string
  count?: number
  disabled?: boolean
}

interface Props {
  modelValue: string | number
  tabs: Tab[]
  variant?: Variant
  size?: Size
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'underline',
  size: 'md'
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: string | number): void
  (e: 'change', tab: Tab): void
}>()

const onSelect = (tab: Tab) => {
  if (tab.disabled) return
  emit('update:modelValue', tab.id)
  emit('change', tab)
}

const SIZE_TAB: Record<Size, string> = {
  sm: 'px-3 h-9 text-label gap-1.5',
  md: 'px-4 h-11 text-body gap-2',
  lg: 'px-5 h-13 text-h3 gap-2.5'
}
const SIZE_ICON: Record<Size, string> = {
  sm: 'text-[16px]',
  md: 'text-[18px]',
  lg: 'text-[22px]'
}

function tabClass(tab: Tab) {
  const base = [
    'inline-flex items-center justify-center font-medium whitespace-nowrap transition-all duration-200',
    SIZE_TAB[props.size]
  ]
  if (props.variant === 'underline') {
    if (props.modelValue === tab.id) {
      return [...base, 'text-brand border-b-2 border-brand']
    }
    return [...base, 'text-text-secondary hover:text-text-primary border-b-2 border-transparent']
  }
  if (props.variant === 'pill') {
    if (props.modelValue === tab.id) {
      return [...base, 'rounded-pill bg-brand text-text-inverse shadow-card']
    }
    return [...base, 'rounded-pill text-text-secondary hover:bg-brand-background hover:text-text-primary']
  }
  // segmented
  if (props.modelValue === tab.id) {
    return [...base, 'rounded-md bg-brand-surface text-brand shadow-sm']
  }
  return [...base, 'rounded-md text-text-secondary hover:text-text-primary']
}
</script>

<template>
  <div
    role="tablist"
    :class="[
      'inline-flex',
      props.variant === 'underline' ? 'border-b border-brand-border' : 'gap-1'
    ]"
  >
    <button
      v-for="tab in props.tabs"
      :key="String(tab.id)"
      type="button"
      role="tab"
      :aria-selected="props.modelValue === tab.id"
      :disabled="tab.disabled"
      :class="tabClass(tab)"
      @click="onSelect(tab)"
    >
      <span v-if="tab.icon" class="material-symbols-outlined" :class="SIZE_ICON[props.size]">
        {{ tab.icon }}
      </span>
      <span>{{ tab.label }}</span>
      <span
        v-if="tab.count !== undefined"
        class="px-2 py-0.5 text-label rounded-full"
        :class="props.modelValue === tab.id ? 'bg-brand-surface/30 text-text-inverse' : 'bg-brand-background text-text-secondary'"
      >
        {{ tab.count }}
      </span>
    </button>
  </div>
</template>
