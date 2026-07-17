<script setup lang="ts">
/**
 * StudioNav — Studio (B-end) top navigation with 4 tabs.
 * Skeleton. Full markup replaces this once we build the Admin Dashboard page.
 */
defineProps<{
  active: 'dashboard' | 'content' | 'editor' | 'users'
}>()

const tabs = [
  { key: 'dashboard', label: 'Dashboard', to: '/admin/dashboard' },
  { key: 'content', label: 'Story Studio', to: '/admin/content' },
  { key: 'editor', label: 'Story Editor', to: '/admin/editor' },
  { key: 'users', label: 'User Management', to: '/admin/users' }
] as const
</script>

<template>
  <header
    class="sticky top-0 z-40 h-nav bg-brand-surface border-b border-brand-border flex items-center justify-between px-mobile md:px-desktop"
  >
    <div class="flex items-center gap-8">
      <span class="text-h3 font-bold text-brand">Lexical Spark Studio</span>
      <nav class="hidden md:flex items-center gap-2">
        <router-link
          v-for="t in tabs"
          :key="t.key"
          :to="t.to"
          class="px-4 py-2 rounded-md font-medium text-body transition-colors"
          :class="
            active === t.key
              ? 'bg-brand text-white'
              : 'text-text-secondary hover:bg-brand-background'
          "
        >
          {{ t.label }}
        </router-link>
      </nav>
    </div>
    <div class="flex items-center gap-4">
      <slot name="actions" />
    </div>
  </header>
</template>
