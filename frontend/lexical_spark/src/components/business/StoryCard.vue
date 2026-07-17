<script setup lang="ts">
import BaseCard from '../ui/BaseCard.vue'

interface Props {
  title: string
  chapterInfo?: string
  cover: string
  progress?: number
  showProgress?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  progress: 0,
  showProgress: true
})

const emit = defineEmits<{
  (e: 'click', ev: MouseEvent): void
}>()

const pct = Math.min(100, Math.max(0, props.progress))
</script>

<template>
  <BaseCard
    clickable
    hover
    padding="none"
    shadow="none"
    class="overflow-hidden group p-0"
    @click="emit('click', $event as MouseEvent)"
  >
    <div class="aspect-[3/4] bg-brand-background relative overflow-hidden">
      <img
        :src="props.cover"
        :alt="props.title"
        class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-105"
      />
      <div
        v-if="props.showProgress && pct > 0"
        class="absolute bottom-2 left-2 right-2 h-1 bg-brand-surface/50 rounded-pill overflow-hidden"
      >
        <div
          class="h-full bg-brand rounded-pill transition-all duration-300"
          :style="{ width: pct + '%' }"
        />
      </div>
    </div>
    <div class="p-4 space-y-1">
      <h4 class="font-medium text-text-primary text-caption truncate">{{ props.title }}</h4>
      <p v-if="props.chapterInfo" class="text-label text-text-secondary truncate">
        {{ props.chapterInfo }}
      </p>
    </div>
  </BaseCard>
</template>
