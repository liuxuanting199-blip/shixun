<script setup lang="ts">
/**
 * LearnLayout — used by Reading / Listening / Speaking / Writing.
 * Sticky LearnHeader with chapter info + step progress + main area.
 */
import LearnHeader from '@/components/learn/LearnHeader.vue'
import StepProgress from '@/components/learn/StepProgress.vue'

defineProps<{
  currentStep: 1 | 2 | 3 | 4
  chapterTitle: string
}>()
</script>

<template>
  <div class="min-h-screen bg-brand-background">
    <LearnHeader>
      <template #title>
        <h1 class="font-section-title text-title text-text-primary">
          {{ chapterTitle }}
        </h1>
      </template>
      <template #badges>
        <slot name="badges" />
      </template>
    </LearnHeader>

    <StepProgress :current="currentStep" />

    <main class="max-w-container mx-auto px-mobile md:px-desktop pb-32">
      <slot />
    </main>
  </div>
</template>
