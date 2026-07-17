<script setup lang="ts">
/**
 * DefaultLayout — used by Dashboard / StoryCenter / Notebook / Profile / Settings.
 * TopNav + content area. Top nav bars from UI drafts are full-width with
 * Brand + nav links + search + actions.
 */
import TopNav from '@/components/layout/TopNav.vue'
</script>

<template>
  <div class="min-h-screen bg-brand-background">
    <TopNav>
      <template #nav>
        <router-link
          to="/dashboard"
          class="font-body text-body text-text-secondary hover:text-brand transition-colors"
          active-class="text-brand font-bold"
        >Dashboard</router-link>
        <router-link
          to="/story-center"
          class="font-body text-body text-text-secondary hover:text-brand transition-colors"
          active-class="text-brand font-bold"
        >Story Center</router-link>
        <router-link
          to="/profile"
          class="font-body text-body text-text-secondary hover:text-brand transition-colors"
          active-class="text-brand font-bold"
        >Profile</router-link>
      </template>
      <template #actions>
        <slot name="actions" />
      </template>
    </TopNav>

    <main class="max-w-container mx-auto px-mobile md:px-desktop py-gutter">
      <slot />
    </main>

    <slot name="footer" />
  </div>
</template>
