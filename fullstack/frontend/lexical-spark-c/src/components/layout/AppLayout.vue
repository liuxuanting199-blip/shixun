<template>
  <div class="user-shell min-h-screen flex flex-col bg-background text-on-surface font-body">
    <TopNav />
    <main class="flex-grow w-full pb-[calc(88px+env(safe-area-inset-bottom))] md:pb-0">
      <slot />
    </main>
    <Footer v-if="!immersiveLearningRoute" />
    <FloatingAssistant v-if="!immersiveLearningRoute" :story-chapter="storyChapter" />
    <MobileBottomNav />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import TopNav from './TopNav.vue'
import MobileBottomNav from './MobileBottomNav.vue'
import Footer from './Footer.vue'
import FloatingAssistant from '@/components/FloatingAssistant.vue'
import { isImmersiveLearningRoute } from '@/utils/mobileLearningShell'

const route = useRoute()
defineProps({ storyChapter: Object })
const immersiveLearningRoute = computed(() => isImmersiveLearningRoute(route.path))
</script>
