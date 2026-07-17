<script setup lang="ts">
/**
 * PagePlaceholder — temporary shell shown while a page is not yet built.
 * Each page replaces this once its real components land.
 */
import { useRoute } from 'vue-router'

const route = useRoute()
</script>

<template>
  <section class="bg-brand-surface rounded-2xl border border-brand-border shadow-card p-12">
    <div class="flex flex-col items-center text-center gap-4">
      <div class="w-16 h-16 rounded-pill bg-brand text-white flex items-center justify-center shadow-card">
        <span class="material-symbols-outlined text-[28px]">hourglass_empty</span>
      </div>
      <h2 class="text-h3 font-bold text-text-primary">
        {{ route.meta?.title || route.name }}
      </h2>
      <p class="font-body text-body text-text-secondary max-w-md">
        Skeleton placeholder. UI will be built page by page after this scaffold
        is approved. Source of truth: the HTML drafts in
        <code class="font-mono text-caption bg-brand-background px-2 py-1 rounded">
          ../../lexical_spark_*/
        </code>
      </p>

      <div class="flex flex-wrap gap-2 justify-center mt-4">
        <span class="px-3 py-1 rounded-pill bg-brand-surface text-brand text-label font-medium">
          {{ route.path }}
        </span>
        <span class="px-3 py-1 rounded-pill bg-brand-background text-text-secondary text-label font-medium">
          layout: {{ route.meta?.layout || 'default' }}
        </span>
      </div>

      <slot />
    </div>
  </section>
</template>
