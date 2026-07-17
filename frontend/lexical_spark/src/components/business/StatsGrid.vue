<script setup lang="ts">
type Columns = 2 | 3 | 4

interface Props {
  columns?: Columns
}

const props = withDefaults(defineProps<Props>(), {
  columns: 2
})
</script>

<template>
  <div
    class="grid gap-4"
    :class="{
      'grid-cols-2': props.columns === 2,
      'grid-cols-3': props.columns === 3,
      'grid-cols-4': props.columns === 4
    }"
  >
    <slot />
  </div>
</template>
