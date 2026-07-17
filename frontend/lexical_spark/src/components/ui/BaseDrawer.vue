<script setup lang="ts">
import { watch, onUnmounted } from 'vue'

type Width = 'sm' | 'md' | 'lg' | 'xl'
type Position = 'right' | 'left'

interface Props {
  modelValue: boolean
  title?: string
  width?: Width
  position?: Position
  closeOnBackdrop?: boolean
  closeOnEscape?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  width: 'md',
  position: 'right',
  closeOnBackdrop: true,
  closeOnEscape: true
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void
  (e: 'close'): void
}>()

function close() {
  emit('update:modelValue', false)
  emit('close')
}

function onBackdrop() {
  if (props.closeOnBackdrop) close()
}

function onKey(ev: KeyboardEvent) {
  if (ev.key === 'Escape' && props.closeOnEscape) close()
}

watch(
  () => props.modelValue,
  (open) => {
    if (typeof document === 'undefined') return
    if (open) document.addEventListener('keydown', onKey)
    else document.removeEventListener('keydown', onKey)
  }
)
onUnmounted(() => {
  if (typeof document !== 'undefined') document.removeEventListener('keydown', onKey)
})

const WIDTH: Record<Width, string> = {
  sm: 'max-w-sm',
  md: 'max-w-md',
  lg: 'max-w-lg',
  xl: 'max-w-2xl'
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
        class="fixed inset-0 z-50 bg-black/40 backdrop-blur-sm"
        @click.self="onBackdrop"
      >
        <Transition
          enter-active-class="transition-transform duration-300 ease-out"
          leave-active-class="transition-transform duration-200 ease-in"
          :enter-from-class="props.position === 'right' ? 'translate-x-full' : '-translate-x-full'"
          :leave-to-class="props.position === 'right' ? 'translate-x-full' : '-translate-x-full'"
        >
          <div
            v-if="props.modelValue"
            role="dialog"
            aria-modal="true"
            class="absolute top-0 bottom-0 w-full bg-brand-surface shadow-ambient flex flex-col"
            :class="[
              props.position === 'right' ? 'right-0' : 'left-0',
              WIDTH[props.width]
            ]"
          >
            <header
              v-if="props.title || $slots.header"
              class="flex items-center justify-between gap-3 px-6 py-4 border-b border-brand-border flex-shrink-0"
            >
              <h2 v-if="props.title" class="text-h3 text-text-primary font-semibold">{{ props.title }}</h2>
              <slot name="header" />
              <button
                type="button"
                class="ml-auto material-symbols-outlined text-text-secondary hover:text-text-primary"
                aria-label="close"
                @click="close"
              >close</button>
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
