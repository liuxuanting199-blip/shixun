<template>
  <nav class="fixed inset-x-0 bottom-0 z-[70] border-t border-[#e8e2f3] bg-white/95 px-2 pb-[max(0.5rem,env(safe-area-inset-bottom))] pt-1.5 backdrop-blur-xl md:hidden" aria-label="主导航">
    <div class="mx-auto grid max-w-md grid-cols-4">
      <router-link
        v-for="item in mobileNavItems"
        :key="item.to"
        :to="item.to"
        class="flex min-h-11 flex-col items-center justify-center gap-0.5 rounded-xl text-[10px] font-semibold transition-colors"
        :class="isMobileNavActive(route.path, item.to) ? 'bg-[#f1edfc] text-[#6653b7]' : 'text-[#777084] hover:bg-[#f8f6fc]'"
      >
        <span class="material-symbols-outlined text-[20px]">{{ item.icon }}</span>
        <span>{{ item.label }}</span>
      </router-link>
    </div>
  </nav>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { isMobileNavActive, mobileNavItems } from '@/utils/mobileNavigation'

const route = useRoute()
</script>
