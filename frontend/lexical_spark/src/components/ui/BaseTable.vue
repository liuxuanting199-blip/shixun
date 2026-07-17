<script setup lang="ts">
import { computed } from 'vue'
import type { Component } from 'vue'

export interface TableColumn {
  key: string
  label: string
  width?: string
  align?: 'left' | 'center' | 'right'
  sortable?: boolean
}

type Row = Record<string, unknown>

interface Props {
  columns: TableColumn[]
  data: Row[]
  loading?: boolean
  emptyText?: string
  rowKey?: string
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  emptyText: '暂无数据',
  rowKey: 'id'
})

const emit = defineEmits<{
  (e: 'row-click', row: Row, index: number): void
  (e: 'sort', column: TableColumn): void
}>()

const ALIGN_CLASS: Record<NonNullable<TableColumn['align']>, string> = {
  left: 'text-left',
  center: 'text-center',
  right: 'text-right'
}

const cols = computed(() => props.columns)
const rows = computed(() => props.data)
</script>

<template>
  <div class="bg-brand-surface rounded-2xl border border-brand-border overflow-hidden">
    <div class="overflow-x-auto">
      <table class="w-full border-collapse">
        <thead class="bg-brand-background">
          <tr class="border-b border-brand-border">
            <th
              v-for="col in cols"
              :key="col.key"
              :style="col.width ? { width: col.width } : undefined"
              class="px-4 py-3 text-caption font-medium text-text-secondary whitespace-nowrap"
              :class="[ALIGN_CLASS[col.align ?? 'left'], col.sortable && 'cursor-pointer select-none hover:text-text-primary']"
              @click="col.sortable && emit('sort', col)"
            >
              {{ col.label }}
              <span
                v-if="col.sortable"
                class="material-symbols-outlined text-[14px] ml-1 align-middle"
              >unfold_more</span>
            </th>
          </tr>
        </thead>
        <tbody class="divide-y divide-brand-border">
          <tr
            v-for="(row, idx) in rows"
            :key="String((row as Row)[props.rowKey] ?? idx)"
            class="hover:bg-brand-background transition-colors"
          >
            <td
              v-for="col in cols"
              :key="col.key"
              class="px-4 py-3 text-body text-text-primary whitespace-nowrap"
              :class="ALIGN_CLASS[col.align ?? 'left']"
            >
              <slot
                :name="`cell-${col.key}`"
                :row="row"
                :index="idx"
              >
                {{ (row as Row)[col.key] }}
              </slot>
            </td>
          </tr>
          <tr v-if="!loading && rows.length === 0">
            <td
              :colspan="cols.length"
              class="px-4 py-12 text-center text-caption text-text-secondary"
            >
              {{ props.emptyText }}
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
