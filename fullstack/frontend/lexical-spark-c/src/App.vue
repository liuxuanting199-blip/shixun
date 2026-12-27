<template>
  <router-view v-slot="{ Component }">
    <transition name="fade" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
</template>

<script setup>
// Root app component - all routing handled by Vue Router
</script>

<style>
.fade-enter-active,
.fade-leave-active {
  transition: opacity .24s ease, transform .24s cubic-bezier(.2,.75,.25,1);
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(5px);
}
@media (prefers-reduced-motion: reduce) {
  .fade-enter-active, .fade-leave-active { transition: none; }
}
</style>
