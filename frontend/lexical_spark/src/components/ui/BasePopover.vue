<script setup lang="ts">
type Placement = 'top' | 'bottom' | 'left' | 'right'

interface Props {
  modelValue: boolean
  placement?: Placement
}

const props = withDefaults(defineProps<Props>(), {
  placement: 'bottom'
})

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void
}>()

const close = () => emit('update:modelValue', false)

const PLACEMENT_CLASS: Record<Placement, string> = {
  top: 'mb-2 bottom-full',
  bottom: 'mt-2 top-full',
  left: 'mr-2 right-full',
  right: 'ml-2 left-full'
}

const PLACEMENT_ALIGN: Record<Placement, string> = {
  top: 'left-0',
  bottom: 'left-0',
  left: 'top-0',
  right: 'top-0'
}
</script>

<template>
  <Teleport to="body">
    <div
      v-if="props.modelValue"
      class="fixed z-40"
      role="dialog"
      @click="close"
    >
      <div
        class="relative inline-block"
        @click.stop
      >
        <div
          class="absolute bg-brand-surface rounded-xl shadow-ambient border border-brand-border"
          :class="[PLACEMENT_CLASS[props.placement], PLACEMENT_ALIGN[props.placement]]"
        >
          <slot />
        </div>
      </div>
    </div>
  </Teleport>
</template>
