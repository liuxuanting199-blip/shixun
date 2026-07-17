<script setup lang="ts">
type Variant = 'filled' | 'outline'
type ButtonType = 'button' | 'submit' | 'reset'

interface Props {
  variant?: Variant
  type?: ButtonType
  disabled?: boolean
}

withDefaults(defineProps<Props>(), {
  variant: 'filled',
  type: 'button',
  disabled: false
})

const emit = defineEmits<{
  (e: 'click', ev: MouseEvent): void
}>()
</script>

<template>
  <button
    :type="type"
    :disabled="disabled"
    class="h-[48px] px-6 rounded-lg text-label transition-colors shadow-sm inline-flex items-center justify-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed"
    :class="variant === 'filled'
      ? 'bg-brand text-text-inverse hover:bg-brand-tint hover:text-brand-tintText'
      : 'bg-brand-surface text-brand border border-brand hover:bg-brand-tintSoft'"
    @click="(ev: MouseEvent) => emit('click', ev)"
  >
    <slot />
  </button>
</template>
