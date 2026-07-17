<script setup lang="ts">
/**
 * ErrorLayout — used by 404 / Empty / Network pages.
 * Center-aligned, full-bleed. No nav, no footer.
 */
</script>

<template>
  <div class="min-h-screen bg-brand-background flex items-center justify-center px-mobile">
    <slot />
  </div>
</template>
