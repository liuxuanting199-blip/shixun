<script setup lang="ts">
/**
 * StepProgress — shared 4-step progress indicator
 * Reading → Listening → Speaking → Writing
 */
defineProps<{
  current: 1 | 2 | 3 | 4
}>()

const labels = ['Reading', 'Listening', 'Speaking', 'Writing'] as const
</script>

<template>
  <div class="flex items-center justify-center gap-3 py-4">
    <template v-for="(label, idx) in labels" :key="label">
      <div class="flex flex-col items-center gap-1">
        <div
          class="w-7 h-7 rounded-pill flex items-center justify-center text-label font-medium"
          :class="
            current > idx + 1
              ? 'bg-lexical-success text-white'
              : current === idx + 1
              ? 'bg-brand text-white shadow-focus'
              : 'bg-brand-background text-text-tertiary border border-brand-border'
          "
        >
          <span
            v-if="current > idx + 1"
            class="material-symbols-outlined text-[18px]"
          >check</span>
          <span v-else>{{ idx + 1 }}</span>
        </div>
        <span
          class="font-label text-label"
          :class="
            current >= idx + 1 ? 'text-text-primary font-bold' : 'text-text-secondary'
          "
        >{{ label }}</span>
      </div>
      <div
        v-if="idx < labels.length - 1"
        class="w-10 h-px"
        :class="current > idx + 1 ? 'bg-lexical-success' : 'bg-brand-border'"
      />
    </template>
  </div>
</template>
