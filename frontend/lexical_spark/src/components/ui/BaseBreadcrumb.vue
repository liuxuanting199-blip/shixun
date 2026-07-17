<script setup lang="ts">
import { computed } from 'vue'
import type { RouteLocationRaw } from 'vue-router'

export interface BreadcrumbItem {
  label: string
  to?: RouteLocationRaw
  href?: string
}

interface Props {
  items: BreadcrumbItem[]
  separator?: string
}

const props = withDefaults(defineProps<Props>(), {
  separator: 'chevron_right'
})

const items = computed(() => props.items)
const lastIndex = computed(() => items.value.length - 1)
</script>

<template>
  <nav
    aria-label="breadcrumb"
    class="flex items-center flex-wrap gap-1.5 text-caption"
  >
    <template v-for="(item, idx) in items" :key="idx">
      <router-link
        v-if="item.to"
        :to="item.to"
        class="text-text-secondary hover:text-brand transition-colors"
      >
        {{ item.label }}
      </router-link>
      <a
        v-else-if="item.href"
        :href="item.href"
        class="text-text-secondary hover:text-brand transition-colors"
      >
        {{ item.label }}
      </a>
      <span
        v-else
        class="font-medium text-text-primary"
      >
        {{ item.label }}
      </span>
      <span
        v-if="idx < lastIndex"
        class="material-symbols-outlined text-text-tertiary text-[18px]"
      >
        {{ props.separator }}
      </span>
    </template>
  </nav>
</template>
