<script setup lang="ts">
interface Props {
  title?: string
  body: string
  ctaText?: string
  icon?: string
}

const props = withDefaults(defineProps<Props>(), {
  title: 'AI 建议',
  icon: 'auto_awesome'
})

const emit = defineEmits<{
  (e: 'action'): void
}>()
</script>

<template>
  <div class="bg-spark-surface rounded-2xl p-6 border border-spark-border relative overflow-hidden">
    <div class="absolute -right-4 -top-4 text-spark/10 pointer-events-none">
      <span class="material-symbols-outlined fill text-[100px] leading-none">psychology</span>
    </div>
    <div class="relative z-10 flex flex-col gap-3">
      <div class="flex items-center gap-2 text-spark">
        <span class="material-symbols-outlined fill text-[20px] leading-none">{{ props.icon }}</span>
        <span class="font-label text-label font-bold uppercase tracking-wide">{{ props.title }}</span>
      </div>
      <p class="text-body text-text-primary">{{ props.body }}</p>
      <button
        v-if="props.ctaText"
        type="button"
        class="self-start text-spark font-label text-label font-medium hover:underline flex items-center gap-1"
        @click="emit('action')"
      >
        {{ props.ctaText }}
        <span class="material-symbols-outlined text-[16px]">arrow_forward</span>
      </button>
    </div>
  </div>
</template>
