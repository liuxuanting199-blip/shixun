<script setup lang="ts">
import BaseButton from './BaseButton.vue'

interface Props {
  icon?: string
  title: string
  description?: string
  actionText?: string
}

const props = withDefaults(defineProps<Props>(), {
  icon: 'inbox'
})

const emit = defineEmits<{
  (e: 'action'): void
}>()
</script>

<template>
  <div class="flex flex-col items-center justify-center text-center py-12 px-6 gap-3">
    <div class="w-16 h-16 rounded-full bg-brand-background flex items-center justify-center text-text-secondary">
      <span class="material-symbols-outlined text-[32px]">{{ props.icon }}</span>
    </div>
    <h3 class="text-h3 text-text-primary font-semibold">{{ props.title }}</h3>
    <p v-if="props.description" class="text-body text-text-secondary max-w-md">
      {{ props.description }}
    </p>
    <BaseButton v-if="props.actionText" class="mt-2" @click="emit('action')">
      {{ props.actionText }}
    </BaseButton>
  </div>
</template>
