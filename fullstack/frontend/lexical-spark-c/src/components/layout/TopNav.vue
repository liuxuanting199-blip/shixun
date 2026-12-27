<template>
  <header
    class="sticky top-0 w-full h-nav_height bg-surface/90 backdrop-blur-xl border-b border-outline-variant/70 shadow-[0_8px_22px_rgba(47,36,104,0.045)] z-50"
  >
    <div
      class="flex justify-between items-center h-full px-4 md:px-margin_desktop max-w-content_max_width mx-auto gap-3"
    >
      <!-- Brand -->
      <router-link
        to="/dashboard"
        class="shrink-0 font-h3 text-h3 font-bold text-primary hover:opacity-80 transition-opacity flex items-center gap-2 tracking-[-0.02em]"
      >
        <span class="w-7 h-7 rounded-full bg-gradient-to-br from-[#c2b4ff] to-[#7b68d4] border border-white shadow-[inset_2px_2px_5px_rgba(255,255,255,.7)]"></span>
        语镜 <span class="hidden xl:inline text-on-surface-variant font-medium">· 和小镜一起开口</span>
      </router-link>

      <!-- Desktop Navigation -->
      <nav class="hidden md:flex items-center gap-0.5 md:gap-2">
        <router-link
          v-for="link in navLinks"
          :key="link.to"
          :to="link.to"
          class="px-2 py-2 md:px-3 rounded-xl text-[12px] md:text-body font-medium text-on-surface-variant hover:text-primary hover:bg-primary-fixed/30 transition-all whitespace-nowrap"
          :class="
            isActive(link.to, link.exact)
              ? 'text-primary bg-primary-fixed/40 font-semibold'
              : ''
          "
          >{{ link.label }}</router-link
        >
      </nav>

      <!-- Actions -->
      <div class="flex items-center gap-1 md:gap-3">
        <router-link
          to="/search"
          class="hidden sm:flex p-2 text-on-surface-variant hover:text-primary hover:bg-surface-container-low rounded-full transition-all items-center justify-center"
          aria-label="搜索"
        >
          <span class="material-symbols-outlined">search</span>
        </router-link>
        <router-link
          v-if="isLoggedIn"
          to="/notifications"
          class="p-2 text-on-surface-variant hover:text-primary hover:bg-surface-container-low rounded-full transition-all flex items-center justify-center relative"
          aria-label="通知"
        >
          <span class="material-symbols-outlined">notifications</span>
          <span
            class="absolute top-1.5 right-1.5 w-2 h-2 bg-error rounded-full ring-2 ring-surface"
          ></span>
        </router-link>

        <!-- 已登录：显示头像 + 退出 -->
        <template v-if="isLoggedIn">
          <router-link
            to="/profile"
            class="hidden md:flex items-center gap-2 px-3 py-1.5 rounded-full bg-primary-fixed/30 hover:bg-primary-fixed/50 transition-colors"
          >
            <img
              v-if="currentUser.avatarUrl"
              :src="currentUser.avatarUrl"
              :alt="currentUser.username"
              class="w-7 h-7 rounded-full object-cover"
              v-img-error:avatar
            />
            <span v-else class="w-7 h-7 rounded-full bg-primary text-on-primary flex items-center justify-center text-xs font-bold">
              {{ (currentUser.username || 'U').charAt(0).toUpperCase() }}
            </span>
            <span class="text-sm font-medium text-on-surface hidden lg:inline">
              {{ currentUser.username }}
            </span>
          </router-link>
          <button
            type="button"
            class="hidden sm:block text-sm text-on-surface-variant hover:text-error transition-colors"
            @click="handleLogout"
          >
            退出
          </button>
          <button
            type="button"
            class="sm:hidden grid h-9 w-9 place-items-center rounded-full text-on-surface-variant hover:bg-error-container hover:text-error transition-colors"
            aria-label="退出登录"
            title="退出登录"
            @click="handleLogout"
          >
            <span class="material-symbols-outlined text-[19px]">logout</span>
          </button>
        </template>

        <!-- 未登录：显示登录/注册 -->
        <template v-else>
          <router-link
            to="/login"
            class="hidden md:inline-flex h-9 px-4 items-center rounded-full border border-primary text-primary font-medium text-sm hover:bg-primary-fixed/40 transition-colors"
          >
            登录
          </router-link>
          <router-link
            to="/register"
            class="hidden md:inline-flex h-9 px-4 items-center rounded-full bg-primary text-on-primary font-medium text-sm hover:opacity-90 transition-opacity"
          >
            注册
          </router-link>
          <router-link
            to="/login"
            class="md:hidden w-9 h-9 rounded-full bg-primary text-on-primary flex items-center justify-center"
            aria-label="登录"
          >
            <span class="material-symbols-outlined text-[18px]">login</span>
          </router-link>
          <router-link
            to="/register"
            class="md:hidden w-9 h-9 rounded-full border border-primary text-primary flex items-center justify-center"
            aria-label="注册"
          >
            <span class="material-symbols-outlined text-[18px]">person_add</span>
          </router-link>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
const route = useRoute()
const router = useRouter()
const userVersion = ref(0)

const navLinks = [
  { to: '/dashboard', label: '今天', exact: true },
  { to: '/story-center', label: '故事宇宙' },
  { to: '/notebook', label: '生词本' },
  { to: '/review', label: '单词复习' },
  { to: '/achievements', label: '成就' },
  { to: '/profile', label: '我的' },
]

const isActive = (path, exact) => {
  if (exact) return route.path === path
  return route.path === path || route.path.startsWith(path + '/')
}

const isLoggedIn = computed(() => !!localStorage.getItem('lexical_token'))
const currentUser = computed(() => {
  userVersion.value
  try { return JSON.parse(localStorage.getItem('lexical_user') || '{}') }
  catch { return {} }
})

const refreshUser = () => { userVersion.value += 1 }
onMounted(() => window.addEventListener('lexical-user-updated', refreshUser))
onBeforeUnmount(() => window.removeEventListener('lexical-user-updated', refreshUser))

const handleLogout = () => {
  localStorage.removeItem('lexical_token')
  localStorage.removeItem('lexical_user')
  router.push('/login')
}
</script>
