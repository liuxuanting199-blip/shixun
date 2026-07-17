<script setup lang="ts">
interface Props {
  modelValue: boolean
  label?: string
  disabled?: boolean
  indeterminate?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  disabled: false,
  indeterminate: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void
  (e: 'change', val: boolean): void
}>()

function toggle() {
  if (props.disabled) return
  emit('update:modelValue', !props.modelValue)
  emit('change', !props.modelValue)
}
</script>

<template>
  <label
    class="inline-flex items-center gap-3 select-none"
    :class="props.disabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'"
  >
    <button
      type="button"
      role="checkbox"
      :aria-checked="props.indeterminate ? 'mixed' : props.modelValue"
      :disabled="props.disabled"
      class="w-5 h-5 rounded border-2 flex items-center justify-center transition-all duration-200"
      :class="[
        props.modelValue || props.indeterminate
          ? 'bg-brand border-brand'
          : 'bg-brand-surface border-brand-border'
      ]"
      @click="toggle"
    >
      <span
        v-if="props.modelValue"
        class="material-symbols-outlined text-text-inverse text-[16px] leading-none"
      >check</span>
      <span
        v-else-if="props.indeterminate"
        class="block w-2.5 h-0.5 bg-text-inverse rounded-full"
      />
    </button>
    <span v-if="props.label" class="text-body text-text-primary">{{ props.label }}</span>
  </label>
</template>
