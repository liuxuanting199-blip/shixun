<script setup lang="ts">
/**
 * AdminLayout — used by Studio (B-end).
 * Sticky StudioNav with 4 tabs + content area.
 */
import StudioNav from '@/components/admin/StudioNav.vue'

defineProps<{
  active: 'dashboard' | 'content' | 'editor' | 'users'
}>()
</script>

<template>
  <div class="min-h-screen bg-brand-background">
    <StudioNav :active="active">
      <template #actions>
        <slot name="actions" />
      </template>
    </StudioNav>

    <main class="max-w-max mx-auto px-mobile md:px-desktop py-gutter">
      <slot />
    </main>
  </div>
</template>
