<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import LearnLayout from '@/layouts/LearnLayout.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseTabs from '@/components/ui/BaseTabs.vue'
import BaseProgress from '@/components/ui/BaseProgress.vue'
import ListeningPractice from '@/components/listening/ListeningPractice.vue'
import type { Chapter, TranscriptLine } from '@/types/story'
import { fetchListeningChapter } from '@/services/listening'

const route = useRoute()
const router = useRouter()
const chapterId = String(route.params.chapterId)

const chapter = ref<Chapter | null>(null)
const transcript = ref<TranscriptLine[]>([])
const loading = ref(true)
const isPlaying = ref(false)
const currentTime = ref(0)
const activeTab = ref<'blind' | 'detail' | 'transcript' | 'shadow'>('transcript')
const audioSpeed = ref<'0.75x' | '1.0x' | '1.25x' | '1.5x'>('1.0x')

const speeds = ['0.75x', '1.0x', '1.25x', '1.5x'] as const
const tabs = [
  { id: 'blind', label: '盲听' },
  { id: 'detail', label: '详解' },
  { id: 'transcript', label: '原文' },
  { id: 'shadow', label: '跟读' }
]

onMounted(async () => {
  const result = await fetchListeningChapter(chapterId)
  chapter.value = result.chapter
  transcript.value = result.transcript
  loading.value = false
})

const duration = computed(() => chapter.value?.audio?.duration ?? 180)
const progress = computed(() => duration.value ? (currentTime.value / duration.value) * 100 : 0)
const waveformBars = computed(() => chapter.value?.audio?.waveform ?? [])

function formatTime(sec: number): string {
  return `${Math.floor(sec / 60)}:${Math.floor(sec % 60).toString().padStart(2, '0')}`
}

function handlePlayPause() { isPlaying.value = !isPlaying.value }

function handleSeek(barIndex: number) {
  currentTime.value = (barIndex / waveformBars.value.length) * duration.value
}

function handleNext() { router.push(`/speaking/${chapterId}`) }

function handleTabChange(tab: { id: string | number }) {
  activeTab.value = tab.id as typeof activeTab.value
}
</script>

<template>
  <LearnLayout :current-step="2" :chapter-title="chapter ? `${String(chapter.order).padStart(2, '0')} · ${chapter.title}` : '加载中...'">
    <template #badges>
      <BaseBadge v-if="chapter" variant="muted" icon="schedule">{{ Math.ceil(duration / 60) }} 分钟</BaseBadge>
    </template>

    <BaseLoading v-if="loading" />

    <div v-else-if="chapter" class="flex flex-col gap-6 max-w-2xl">
      <BaseCard padding="md">
        <div class="flex flex-col gap-4">
          <div class="flex items-center gap-3">
            <button
              type="button"
              class="w-12 h-12 rounded-full bg-brand text-text-inverse flex items-center justify-center shadow-card hover:bg-brand-tint transition-colors"
              @click="handlePlayPause"
            >
              <span class="material-symbols-outlined text-[24px]">{{ isPlaying ? 'pause' : 'play_arrow' }}</span>
            </button>
            <div class="flex-1 flex flex-col gap-1">
              <BaseProgress :value="progress" size="md" />
              <div class="flex justify-between text-caption text-text-secondary">
                <span>{{ formatTime(currentTime) }}</span>
                <span>{{ formatTime(duration) }}</span>
              </div>
            </div>
          </div>

          <div class="flex items-center justify-between">
            <div class="flex gap-1">
              <button
                v-for="speed in speeds"
                :key="speed"
                type="button"
                class="px-3 py-1 rounded-pill text-caption font-medium transition-colors"
                :class="audioSpeed === speed ? 'bg-brand text-text-inverse' : 'bg-brand-background text-text-secondary hover:bg-brand-tintSoft'"
                @click="audioSpeed = speed"
              >
                {{ speed }}
              </button>
            </div>
            <div class="flex gap-2">
              <button type="button" class="w-8 h-8 rounded-pill flex items-center justify-center bg-brand-background text-text-secondary hover:bg-brand-tintSoft transition-colors">
                <span class="material-symbols-outlined text-[18px]">replay_5</span>
              </button>
              <button type="button" class="w-8 h-8 rounded-pill flex items-center justify-center bg-brand-background text-text-secondary hover:bg-brand-tintSoft transition-colors">
                <span class="material-symbols-outlined text-[18px]">forward_5</span>
              </button>
            </div>
          </div>

          <div class="flex items-center gap-1 h-12">
            <div
              v-for="(bar, idx) in waveformBars"
              :key="idx"
              class="flex-1 rounded-pill transition-all cursor-pointer"
              :class="(idx / waveformBars.length) * 100 < progress ? 'bg-brand' : 'bg-brand-border'"
              :style="{ height: `${bar}%`, minHeight: '4px' }"
              @click="handleSeek(idx)"
            />
          </div>
        </div>
      </BaseCard>

      <BaseTabs v-model="activeTab" :tabs="tabs" variant="segmented" @change="handleTabChange" />
      <ListeningPractice :active-tab="activeTab" :transcript="transcript" :is-playing="isPlaying" @play-pause="handlePlayPause" />

      <div class="flex justify-end">
        <button
          type="button"
          class="h-[48px] px-6 rounded-lg bg-brand text-text-inverse text-label font-medium shadow-sm inline-flex items-center justify-center gap-2 hover:bg-brand-tint transition-colors"
          @click="handleNext"
        >
          继续口语
          <span class="material-symbols-outlined text-[18px]">arrow_forward</span>
        </button>
      </div>
    </div>
  </LearnLayout>
</template>
