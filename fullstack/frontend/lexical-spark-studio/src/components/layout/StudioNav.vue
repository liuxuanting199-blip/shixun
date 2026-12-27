<template>
  <header
    class="fixed top-0 left-0 right-0 h-[64px] glass-nav z-50 border-b border-outline/60"
  >
    <div class="max-w-page_max_width mx-auto px-6 lg:px-10 h-full flex items-center justify-between">
      <div class="flex items-center gap-10">
        <router-link
          to="/dashboard"
          class="text-[20px] font-bold text-on-surface tracking-tight-heading hover:opacity-80 transition-opacity whitespace-nowrap"
          >Lexical Spark Studio</router-link
        >
        <nav class="hidden md:flex items-center gap-1">
          <router-link
            v-for="link in mainLinks"
            :key="link.to"
            :to="link.to"
            class="px-4 py-1.5 rounded-button font-medium text-sm transition-colors whitespace-nowrap"
            :class="
              isActive(link.to)
                ? 'bg-primary/10 text-primary'
                : 'text-on-surface-variant hover:text-on-surface hover:bg-surface-container-low'
            "
            >{{ link.label }}</router-link
          >
          <!-- More dropdown -->
          <div class="relative" ref="moreRef">
            <button
              @click="moreOpen = !moreOpen"
              class="px-4 py-1.5 rounded-button font-medium text-sm transition-colors flex items-center gap-1 whitespace-nowrap"
              :class="
                isMoreActive
                  ? 'bg-primary/10 text-primary'
                  : 'text-on-surface-variant hover:text-on-surface hover:bg-surface-container-low'
              "
            >
              更多
              <span class="material-symbols-outlined text-[16px]">expand_more</span>
            </button>
            <div
              v-if="moreOpen"
              class="absolute right-0 mt-2 w-56 bg-surface rounded-xl shadow-[0_8px_30px_rgba(0,0,0,0.12)] border border-outline/40 py-2 z-[60]"
              @click.stop
            >
              <router-link
                v-for="item in moreLinks"
                :key="item.to"
                :to="item.to"
                class="flex items-center gap-3 px-4 py-2.5 hover:bg-surface-container transition-colors text-sm"
                :class="
                  isActive(item.to)
                    ? 'text-primary font-semibold bg-primary/5'
                    : 'text-on-surface'
                "
                @click="moreOpen = false"
              >
                <span class="material-symbols-outlined text-[20px]">{{ item.icon }}</span>
                <div>
                  <div class="font-medium">{{ item.label }}</div>
                  <div class="text-[11px] text-on-surface-variant mt-0.5">{{ item.desc }}</div>
                </div>
              </router-link>
            </div>
          </div>
        </nav>
      </div>
      <div class="flex items-center gap-6">
        <div class="relative">
          <span
            class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-on-surface-variant text-[18px]"
            >search</span
          >
          <input
            class="pl-9 pr-4 py-1.5 bg-background/50 border-none rounded-button text-sm w-56 focus:ring-1 focus:ring-primary/40 focus:bg-white transition-all placeholder:text-on-surface-variant/60"
            placeholder="搜索资源..."
            type="text"
          />
        </div>
        <button
          class="material-symbols-outlined text-on-surface-variant hover:text-on-surface transition-colors text-[22px]"
          aria-label="通知"
        >
          notifications
        </button>
        <router-link
          to="/dashboard"
          class="h-8 w-8 rounded-full overflow-hidden border border-outline ring-2 ring-white hover:ring-primary transition-all"
        >
          <img
            alt="Admin avatar"
            class="h-full w-full object-cover"
            src="/avatar-placeholder.svg"
          />
        </router-link>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
const route = useRoute()

const mainLinks = [
  { to: '/dashboard', label: '控制面板' },
  { to: '/content', label: '内容库' },
  { to: '/editor', label: '编辑器' },
  { to: '/users', label: '用户管理' },
]

const moreLinks = [
  { to: '/content', label: '故事工坊', icon: 'auto_stories', desc: '内容库管理' },
  { to: '/editor/new', label: '新建故事', icon: 'edit_note', desc: '创建故事内容' },
]

const moreOpen = ref(false)
const moreRef = ref(null)

const morePaths = moreLinks.map((m) => m.to)
const isMoreActive = computed(() => morePaths.some((p) => route.path.startsWith(p)))

const isActive = (path) => {
  if (path === '/dashboard') return route.path === '/' || route.path === '/dashboard'
  if (path === '/editor') return route.path.startsWith('/editor')
  return route.path.startsWith(path)
}

const onClickOutside = (e) => {
  if (moreRef.value && !moreRef.value.contains(e.target)) moreOpen.value = false
}
onMounted(() => document.addEventListener('click', onClickOutside))
onBeforeUnmount(() => document.removeEventListener('click', onClickOutside))
</script>
