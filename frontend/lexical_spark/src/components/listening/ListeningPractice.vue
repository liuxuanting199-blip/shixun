<script setup lang="ts">
import BaseCard from '@/components/ui/BaseCard.vue'

interface Props {
  activeTab: 'blind' | 'detail' | 'transcript' | 'shadow'
  transcript?: { id: string; text: string; translation?: string; startTime: number }[]
  isPlaying: boolean
}

const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'play-pause'): void
}>()

function formatTime(sec: number): string {
  const m = Math.floor(sec / 60)
  const s = Math.floor(sec % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}
</script>

<template>
  <BaseCard v-if="activeTab === 'transcript'" padding="md">
    <div class="flex flex-col gap-3">
      <div
        v-for="line in transcript"
        :key="line.id"
        class="flex gap-3"
      >
        <span class="text-caption text-text-tertiary font-mono w-12 flex-shrink-0 pt-0.5">
          {{ formatTime(line.startTime) }}
        </span>
        <div class="flex-1">
          <p class="text-body text-text-primary">{{ line.text }}</p>
          <p v-if="line.translation" class="text-caption text-text-secondary mt-0.5">{{ line.translation }}</p>
        </div>
      </div>
    </div>
  </BaseCard>

  <BaseCard v-else-if="activeTab === 'blind'" padding="md">
    <div class="flex flex-col items-center gap-4 py-8 text-center">
      <div class="w-20 h-20 rounded-full bg-brand-tintSoft flex items-center justify-center">
        <span class="material-symbols-outlined text-brand text-[40px]">graphic_eq</span>
      </div>
      <div>
        <h3 class="text-h3 text-text-primary font-semibold">盲听模式</h3>
        <p class="text-body text-text-secondary mt-1">专注听力，不看原文</p>
      </div>
      <button
        type="button"
        class="h-[48px] px-6 rounded-lg bg-brand text-text-inverse text-label font-medium shadow-sm inline-flex items-center justify-center gap-2 hover:bg-brand-tint transition-colors"
        @click="emit('play-pause')"
      >
        <span class="material-symbols-outlined text-[18px]">{{ isPlaying ? 'pause' : 'play_arrow' }}</span>
        {{ isPlaying ? '暂停' : '开始播放' }}
      </button>
    </div>
  </BaseCard>

  <BaseCard v-else-if="activeTab === 'detail'" padding="md">
    <div class="text-body text-text-secondary text-center py-8">
      音频详解功能开发中...
    </div>
  </BaseCard>

  <BaseCard v-else-if="activeTab === 'shadow'" padding="md">
    <div class="flex flex-col items-center gap-4 py-8 text-center">
      <div class="w-20 h-20 rounded-full bg-brand-tintSoft flex items-center justify-center">
        <span class="material-symbols-outlined text-brand text-[40px]">mic</span>
      </div>
      <div>
        <h3 class="text-h3 text-text-primary font-semibold">跟读练习</h3>
        <p class="text-body text-text-secondary mt-1">播放一句，跟读一句</p>
      </div>
      <button type="button" class="h-[48px] px-6 rounded-lg bg-brand text-text-inverse text-label font-medium shadow-sm inline-flex items-center justify-center gap-2 hover:bg-brand-tint transition-colors">
        <span class="material-symbols-outlined text-[18px]">mic</span>
        开始跟读
      </button>
    </div>
  </BaseCard>
</template>
