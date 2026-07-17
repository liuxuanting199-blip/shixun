<script setup lang="ts">
/**
 * LearnHeader — sticky header on Reading/Listening/Speaking/Writing pages.
 * Back arrow + chapter title + B1/商务/45分钟 badges.
 * Skeleton. Full markup replaces this once we build the Reading page.
 */
import { useRouter } from 'vue-router'
const router = useRouter()
function back() {
  router.back()
}
</script>

<template>
  <header
    class="sticky top-0 z-40 h-nav bg-brand-surface border-b border-brand-border flex items-center justify-between px-mobile md:px-desktop"
  >
    <div class="flex items-center gap-4">
      <button
        class="w-10 h-10 rounded-pill flex items-center justify-center hover:bg-brand-background text-text-secondary transition-colors"
        aria-label="back"
        @click="back"
      >
        <span class="material-symbols-outlined">arrow_back</span>
      </button>
      <slot name="title" />
    </div>
    <div class="flex items-center gap-2">
      <slot name="badges" />
    </div>
  </header>
</template>
