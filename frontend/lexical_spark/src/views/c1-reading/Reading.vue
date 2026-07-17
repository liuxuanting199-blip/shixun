<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import LearnLayout from '@/layouts/LearnLayout.vue'
import BaseLoading from '@/components/ui/BaseLoading.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import type { Chapter, InteractiveWord } from '@/types/story'
import { fetchChapter } from '@/services/reading'

const route = useRoute()
const router = useRouter()
const chapterId = String(route.params.chapterId)

const chapter = ref<Chapter | null>(null)
const loading = ref(true)
const highlightedWord = ref<InteractiveWord | null>(null)

onMounted(async () => {
  chapter.value = await fetchChapter(chapterId)
  loading.value = false
})

function handleWordClick(wordId: string) {
  const word = chapter.value?.interactiveWords.find(w => w.id === wordId)
  highlightedWord.value = word ?? null
}

function handleNext() {
  router.push(`/listening/${chapterId}`)
}

const wordMap = computed(() => {
  const map = new Map<string, InteractiveWord>()
  chapter.value?.interactiveWords.forEach(w => map.set(w.id, w))
  return map
})
</script>

<template>
  <LearnLayout :current-step="1" :chapter-title="chapter ? `${String(chapter.order).padStart(2, '0')} · ${chapter.title}` : '加载中...'">
    <template #badges>
      <BaseBadge v-if="chapter" variant="muted" icon="schedule">{{ Math.ceil((chapter.audio?.duration ?? 2700) / 60) }} 分钟</BaseBadge>
    </template>

    <BaseLoading v-if="loading" />

    <div v-else-if="chapter" class="flex flex-col gap-6 max-w-2xl">
      <BaseCard
        v-for="(para, pIdx) in chapter.paragraphs"
        :key="pIdx"
        padding="md"
        class="leading-relaxed"
      >
        <p class="text-body text-text-primary">{{ para.enText }}</p>
        <p v-if="para.zhText" class="text-body text-text-secondary mt-2">{{ para.zhText }}</p>
        <div class="flex flex-wrap gap-1 mt-3">
          <button
            v-for="wordId in para.interactiveWordIds"
            :key="wordId"
            type="button"
            class="px-2 py-0.5 rounded-pill text-caption font-medium transition-colors"
            :class="highlightedWord?.id === wordId
              ? 'bg-brand text-text-inverse'
              : 'bg-brand-tintSoft text-brand hover:bg-brand hover:text-text-inverse'"
            @click="handleWordClick(wordId)"
          >
            {{ wordMap.get(wordId)?.word }}
          </button>
        </div>
      </BaseCard>

      <BaseCard v-if="highlightedWord" padding="md">
        <div class="flex items-start justify-between gap-4">
          <div>
            <h3 class="text-h3 font-semibold text-text-primary">{{ highlightedWord.word }}</h3>
            <p class="text-caption text-text-secondary mt-0.5">{{ highlightedWord.phonetic }}</p>
          </div>
          <BaseBadge :variant="highlightedWord.pos.startsWith('v') ? 'success' : 'info'">
            {{ highlightedWord.pos }}
          </BaseBadge>
        </div>
        <p class="text-body text-text-primary mt-3">{{ highlightedWord.meaning }}</p>
        <p v-if="highlightedWord.example" class="text-caption text-text-secondary mt-2 italic">
          {{ highlightedWord.example }}
        </p>
      </BaseCard>

      <div class="flex justify-end">
        <button
          type="button"
          class="h-[48px] px-6 rounded-lg bg-brand text-text-inverse text-label font-medium shadow-sm inline-flex items-center justify-center gap-2 hover:bg-brand-tint transition-colors"
          @click="handleNext"
        >
          继续听力
          <span class="material-symbols-outlined text-[18px]">arrow_forward</span>
        </button>
      </div>
    </div>
  </LearnLayout>
</template>
