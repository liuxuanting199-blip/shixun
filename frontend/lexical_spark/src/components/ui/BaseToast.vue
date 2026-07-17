<script setup lang="ts">
import { watch, onUnmounted } from 'vue'

type Variant = 'success' | 'warning' | 'danger' | 'info'
type Position = 'top-right' | 'top-left' | 'top-center' | 'bottom-right' | 'bottom-left' | 'bottom-center'

interface Props {
  modelValue: boolean
  variant?: Variant
  title: string
  description?: string
  duration?: number
  position?: Position
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'info',
  duration: 3000,
  position: 'top-right'
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void
  (e: 'close'): void
}>()

let timer: ReturnType<typeof setTimeout> | null = null
watch(
  () => props.modelValue,
  (open) => {
    if (timer) {
      clearTimeout(timer)
      timer = null
    }
    if (open && props.duration > 0) {
      timer = setTimeout(() => {
        emit('update:modelValue', false)
        emit('close')
      }, props.duration)
    }
  }
)
onUnmounted(() => {
  if (timer) clearTimeout(timer)
})

const VARIANT_STYLE: Record<Variant, string> = {
  success: 'bg-semantic-successBg border-semantic-success text-semantic-success',
  warning: 'bg-semantic-warningBg border-semantic-warning text-semantic-warning',
  danger: 'bg-semantic-errorBg border-semantic-error text-semantic-error',
  info: 'bg-brand-tintSoft border-brand text-brand'
}
const VARIANT_ICON: Record<Variant, string> = {
  success: 'check_circle',
  warning: 'warning',
  danger: 'error',
  info: 'info'
}
const POSITION_CLASS: Record<Position, string> = {
  'top-right': 'top-6 right-6',
  'top-left': 'top-6 left-6',
  'top-center': 'top-6 left-1/2 -translate-x-1/2',
  'bottom-right': 'bottom-6 right-6',
  'bottom-left': 'bottom-6 left-6',
  'bottom-center': 'bottom-6 left-1/2 -translate-x-1/2'
}
</script>

<template>
  <Teleport to="body">
    <Transition
      enter-active-class="transition-all duration-200 ease-out"
      leave-active-class="transition-all duration-200 ease-in"
      enter-from-class="opacity-0 translate-y-[-10px]"
      leave-to-class="opacity-0 translate-y-[-10px]"
    >
      <div
        v-if="props.modelValue"
        class="fixed z-[60] min-w-[300px] max-w-md px-4 py-3 rounded-xl border shadow-ambient flex items-start gap-3"
        :class="[VARIANT_STYLE[props.variant], POSITION_CLASS[props.position]]"
        role="alert"
      >
        <span class="material-symbols-outlined text-[24px] flex-shrink-0">{{ VARIANT_ICON[props.variant] }}</span>
        <div class="flex-1 min-w-0">
          <h4 class="text-body font-semibold text-text-primary">{{ props.title }}</h4>
          <p v-if="props.description" class="text-caption text-text-secondary mt-0.5">{{ props.description }}</p>
        </div>
        <button
          type="button"
          class="material-symbols-outlined text-text-secondary hover:text-text-primary text-[20px] flex-shrink-0"
          aria-label="dismiss"
          @click="emit('update:modelValue', false); emit('close')"
        >close</button>
      </div>
    </Transition>
  </Teleport>
</template>
