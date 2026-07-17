<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  title: string
  subtitle: string
  heroImageUrl?: string
  continueLabel?: string
  planLabel?: string
}

const props = withDefaults(defineProps<Props>(), {
  heroImageUrl: '',
  continueLabel: '继续学习',
  planLabel: '查看计划'
})

const emit = defineEmits<{
  (e: 'continue'): void
  (e: 'view-plan'): void
}>()

const hasImage = computed(() => !!props.heroImageUrl)
</script>

<template>
  <section
    class="relative h-hero rounded-2xl overflow-hidden border border-brand-border shadow-ambient"
    :class="hasImage
      ? 'bg-gradient-to-r from-brand-background to-brand-tintSoft'
      : 'bg-gradient-to-br from-brand to-brand-pressed'"
  >
    <div v-if="hasImage" class="absolute inset-0 z-0">
      <div
        class="w-full h-full bg-cover bg-right"
        :style="{ backgroundImage: `url(${heroImageUrl})` }"
      />
      <div class="absolute inset-0 bg-gradient-to-r from-brand-surface/90 via-brand-surface/70 to-transparent" />
    </div>

    <AppContainer class="relative z-10 h-full flex items-center py-6">
      <div class="flex flex-col gap-4 max-w-lg">
        <div>
          <h1
            class="text-h1"
            :class="hasImage ? 'text-text-primary' : 'text-text-inverse'"
          >
            {{ title }}
          </h1>
          <p
            class="text-body mt-1"
            :class="hasImage ? 'text-text-secondary' : 'text-text-inverse/80'"
          >
            {{ subtitle }}
          </p>
        </div>

        <div class="flex gap-4 mt-2">
          <BaseButton @click="emit('continue')">{{ continueLabel }}</BaseButton>
          <BaseButton variant="outline" @click="emit('view-plan')">
            {{ planLabel }}
          </BaseButton>
        </div>
      </div>
    </AppContainer>
  </section>
</template>
