<template>
  <AppLayout>
    <main
      class="min-h-[calc(100vh-72px)] flex flex-col items-center justify-center px-margin_mobile bg-surface-bright"
    >
      <!-- State Switcher (Demo) -->
      <nav
        class="flex items-center gap-2 p-1 bg-surface-container-low rounded-full mb-12 border border-outline-variant/50 shadow-sm"
        aria-label="错误状态切换"
      >
        <button
          v-for="tab in tabs"
          :key="tab.key"
          type="button"
          class="px-5 py-2 rounded-full font-label text-label transition-all"
          :class="
            activeState === tab.key
              ? 'bg-surface-container-lowest shadow-sm font-bold text-on-surface'
              : 'text-on-surface-variant hover:text-on-surface'
          "
          @click="activeState = tab.key"
        >
          {{ tab.label }}
        </button>
      </nav>

      <!-- 1. 404 Page -->
      <section
        v-if="activeState === '404'"
        class="w-full max-w-content_max_width flex flex-col md:flex-row items-center justify-center gap-16 py-12"
      >
        <div
          class="flex-1 flex flex-col items-center md:items-start text-center md:text-left space-y-6 relative"
        >
          <span
            class="font-h1 text-[120px] font-extrabold text-primary leading-none tracking-tighter opacity-10 select-none absolute -top-10 -left-10 hidden md:block"
            aria-hidden="true"
            >404</span
          >
          <div
            class="bg-primary/10 text-primary px-4 py-1 rounded-full font-label text-label uppercase tracking-widest"
          >
            错误代码
          </div>
          <h1 class="font-h1 text-h1 text-on-surface">页面未找到</h1>
          <p class="font-body text-body text-on-surface-variant max-w-md">
            抱歉，您访问的页面不存在或已被移除。
          </p>
          <div class="flex flex-col sm:flex-row gap-4 pt-4 w-full sm:w-auto">
            <router-link
              to="/dashboard"
              class="h-12 px-8 bg-primary text-on-primary font-body rounded-[14px] hover:shadow-lg transition-all duration-300 flex items-center justify-center"
              >返回首页</router-link
            >
            <router-link
              to="/story-center"
              class="h-12 px-8 border border-primary text-primary font-body rounded-[14px] bg-surface-container-lowest hover:bg-primary/5 transition-all duration-300 flex items-center justify-center"
              >探索故事</router-link
            >
          </div>
        </div>
        <div class="flex-1 w-full max-w-[500px]">
          <div
            class="aspect-square bg-surface-container rounded-card overflow-hidden relative group"
          >
            <div
              class="absolute inset-0 bg-gradient-to-tr from-primary/5 to-transparent opacity-50"
            ></div>
            <img
              class="w-full h-full object-cover grayscale group-hover:grayscale-0 transition-all duration-700"
              alt="Sophisticated digital render"
              src="/story-placeholder.svg"
              v-img-error:generic
            />
            <div class="absolute inset-0 flex items-center justify-center">
              <span
                class="material-symbols-outlined text-[120px] text-primary/20"
                >search_off</span
              >
            </div>
          </div>
        </div>
      </section>

      <!-- 2. Empty State -->
      <section
        v-else-if="activeState === 'empty'"
        class="w-full max-w-lg flex flex-col items-center text-center space-y-8 py-12"
      >
        <div class="relative w-64 h-64 flex items-center justify-center">
          <div
            class="absolute inset-0 bg-primary/5 rounded-full scale-95 animate-pulse"
          ></div>
          <div
            class="w-48 h-48 bg-surface-container-lowest rounded-card shadow-xl border border-outline-variant/30 flex items-center justify-center rotate-3 transform transition-transform hover:rotate-0"
          >
            <span class="material-symbols-outlined text-primary text-6xl"
              >auto_stories</span
            >
          </div>
          <div
            class="absolute -bottom-2 -right-2 w-16 h-16 bg-primary/10 rounded-full flex items-center justify-center"
          >
            <span class="material-symbols-outlined text-primary">add</span>
          </div>
        </div>
        <div class="space-y-3">
          <h2 class="font-h2 text-h2 text-on-surface">暂无内容</h2>
          <p class="font-body text-body text-on-surface-variant">
            还没有收藏的故事，开始你的第一个探索吧。
          </p>
        </div>
        <router-link
          to="/story-center"
          class="h-12 px-10 bg-primary text-on-primary font-body rounded-[14px] hover:shadow-lg transition-all duration-300 flex items-center gap-2"
        >
          <span class="material-symbols-outlined text-[20px]">explore</span>
          探索故事
        </router-link>
      </section>

      <!-- 3. Network Error -->
      <section
        v-else-if="activeState === 'network'"
        class="w-full max-w-2xl bg-surface-container-lowest p-12 rounded-card shadow-ambient border border-outline-variant flex flex-col items-center text-center space-y-8"
      >
        <div
          class="w-20 h-20 rounded-full bg-primary/10 flex items-center justify-center"
        >
          <span class="material-symbols-outlined text-primary text-4xl"
            >wifi_off</span
          >
        </div>
        <div class="space-y-4">
          <h2 class="font-h2 text-h2 text-on-surface">连接失败</h2>
          <p class="font-body text-body text-on-surface-variant max-w-md">
            网络连接出现问题，请检查您的网络设置后重试。
          </p>
        </div>
        <div class="flex gap-4 w-full max-w-sm">
          <button
            type="button"
            class="flex-1 h-12 bg-primary text-on-primary font-body rounded-[14px] hover:shadow-lg transition-all duration-300"
            @click="handleRetry"
          >
            重试
          </button>
          <router-link
            to="/dashboard"
            class="flex-1 h-12 border border-outline text-on-surface-variant font-body rounded-[14px] hover:bg-surface-container-low transition-all duration-300 flex items-center justify-center"
            >返回首页</router-link
          >
        </div>
        <div class="pt-4 flex items-center gap-2 text-primary/60 font-caption">
          <span class="w-2 h-2 rounded-full bg-primary/40 animate-ping"></span>
          系统状态：运行正常
        </div>
      </section>
    </main>
  </AppLayout>
</template>

<script setup>
import { ref } from 'vue'
import AppLayout from '@/components/layout/AppLayout.vue'

const tabs = [
  { key: '404', label: '404页面未找到' },
  { key: 'empty', label: '暂无内容' },
  { key: 'network', label: '连接失败' },
]

const activeState = ref('404')

const handleRetry = () => {
  // In a real app, this would re-attempt the failed network request
  console.log('Retry connection requested')
}
</script>
