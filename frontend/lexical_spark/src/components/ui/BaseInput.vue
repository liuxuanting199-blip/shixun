<script setup lang="ts">
import { computed } from 'vue'

type Size = 'sm' | 'md' | 'lg'

interface Props {
  modelValue: string | number
  type?: 'text' | 'email' | 'password' | 'url' | 'number' | 'tel' | 'search'
  label?: string
  placeholder?: string
  hint?: string
  error?: string
  disabled?: boolean
  readonly?: boolean
  size?: Size
  id?: string
}

const props = withDefaults(defineProps<Props>(), {
  type: 'text',
  size: 'md',
  disabled: false,
  readonly: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
  (e: 'blur', ev: FocusEvent): void
  (e: 'focus', ev: FocusEvent): void
}>()

const fallbackId = `ls-input-${Math.random().toString(36).slice(2, 9)}`
const inputId = computed(() => props.id ?? fallbackId)

const onInput = (ev: Event) => {
  emit('update:modelValue', (ev.target as HTMLInputElement).value)
}

const SIZE_CLASS: Record<Size, string> = {
  sm: 'h-9 px-3 text-caption rounded-md',
  md: 'h-11 px-3.5 text-body rounded-lg',
  lg: 'h-13 px-4 text-h3 rounded-lg'
}

const LABEL_SIZE: Record<Size, string> = {
  sm: 'text-label',
  md: 'text-caption',
  lg: 'text-body'
}
</script>

<template>
  <div class="flex flex-col gap-1.5 w-full">
    <label
      v-if="props.label"
      :for="inputId"
      class="font-medium text-text-primary"
      :class="LABEL_SIZE[props.size]"
    >
      {{ props.label }}
    </label>
    <input
      :id="inputId"
      :type="props.type"
      :value="props.modelValue"
      :placeholder="props.placeholder"
      :disabled="props.disabled"
      :readonly="props.readonly"
      class="w-full bg-brand-surface border text-text-primary placeholder:text-text-tertiary focus:outline-none focus:ring-2 transition-all"
      :class="[
        SIZE_CLASS[props.size],
        props.error ? 'border-semantic-error focus:border-semantic-error focus:ring-semantic-error/20' : 'border-brand-border focus:border-brand focus:ring-brand/20',
        props.disabled && 'opacity-60 cursor-not-allowed'
      ]"
      @input="onInput"
      @blur="emit('blur', $event)"
      @focus="emit('focus', $event)"
    />
    <p
      v-if="props.error || props.hint"
      class="text-caption"
      :class="props.error ? 'text-semantic-error' : 'text-text-tertiary'"
    >
      {{ props.error ?? props.hint }}
    </p>
  </div>
</template>
