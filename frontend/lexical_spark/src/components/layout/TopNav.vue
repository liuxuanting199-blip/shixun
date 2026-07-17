<script setup lang="ts">
/**
 * TopNav — C-end default layout navigation.
 * Skeleton. Page-by-page builds will replace this with full markup
 * matching the UI drafts (see lexical_spark_2/3/8/9 HTML files).
 */
</script>

<template>
  <header
    class="sticky top-0 z-40 h-nav bg-brand-surface border-b border-brand-border"
  >
    <div class="max-w-container mx-auto h-full px-mobile md:px-desktop flex items-center justify-between">
      <!-- Brand -->
      <router-link to="/" class="text-h3 font-bold text-brand">
        Lexical Spark
      </router-link>

      <!-- Slot for page-specific nav variant -->
      <nav class="hidden md:flex items-center gap-8">
        <slot name="nav" />
      </nav>

      <!-- Right slot (search / avatar / notifications) -->
      <div class="flex items-center gap-4">
        <slot name="actions" />
      </div>
    </div>
  </header>
</template>
