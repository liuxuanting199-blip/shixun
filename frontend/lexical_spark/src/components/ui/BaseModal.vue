<script setup lang="ts">
import { watch, onUnmounted } from 'vue'

type Size = 'sm' | 'md' | 'lg' | 'xl' | 'full'

interface Props {
  modelValue: boolean
  title?: string
  size?: Size
  closeOnBackdrop?: boolean
  closeOnEscape?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  closeOnBackdrop: true,
  closeOnEscape: true
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void
  (e: 'close'): void
}>()

const close = () => {
  emit('update:modelValue', false)
  emit('close')
}

const onBackdropClick = () => {
  if (props.closeOnBackdrop) close()
}

const onKeydown = (ev: KeyboardEvent) => {
  if (ev.key === 'Escape' && props.closeOnEscape) close()
}

watch(
  () => props.modelValue,
  (open) => {
    if (typeof document === 'undefined') return
    if (open) document.addEventListener('keydown', onKeydown)
    else document.removeEventListener('keydown', onKeydown)
  }
)

onUnmounted(() => {
  if (typeof document !== 'undefined') document.removeEventListener('keydown', onKeydown)
})

const SIZE_DIALOG: Record<Size, string> = {
  sm: 'max-w-sm',
  md: 'max-w-md',
  lg: 'max-w-lg',
  xl: 'max-w-2xl',
  full: 'max-w-[95vw]'
}
</script>

<template>
  <Teleport to="body">
    <Transition
      enter-active-class="transition-opacity duration-200 ease-out"
      leave-active-class="transition-opacity duration-200 ease-in"
      enter-from-class="opacity-0"
      leave-to-class="opacity-0"
    >
      <div
        v-if="props.modelValue"
        class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-sm"
        role="dialog"
        aria-modal="true"
        @click.self="onBackdropClick"
      >
        <Transition
          enter-active-class="transition-all duration-200 ease-out"
          leave-active-class="transition-all duration-200 ease-in"
          enter-from-class="opacity-0 scale-95"
          leave-to-class="opacity-0 scale-95"
        >
          <div
            v-if="props.modelValue"
            :class="['relative w-full bg-brand-surface rounded-2xl shadow-ambient border border-brand-border max-h-[90vh] flex flex-col', SIZE_DIALOG[props.size]]"
          >
            <header
              v-if="props.title || $slots.header"
              class="flex items-center justify-between gap-4 px-6 py-4 border-b border-brand-border flex-shrink-0"
            >
              <h2 v-if="props.title" class="text-h3 text-text-primary font-semibold">
                {{ props.title }}
              </h2>
              <slot name="header" />
              <button
                type="button"
                class="ml-auto material-symbols-outlined text-text-secondary hover:text-text-primary"
                aria-label="close"
                @click="close"
              >
                close
              </button>
            </header>
            <div class="flex-1 overflow-y-auto px-6 py-4">
              <slot />
            </div>
            <footer
              v-if="$slots.footer"
              class="px-6 py-4 border-t border-brand-border flex-shrink-0"
            >
              <slot name="footer" />
            </footer>
          </div>
        </Transition>
      </div>
    </Transition>
  </Teleport>
</template>
