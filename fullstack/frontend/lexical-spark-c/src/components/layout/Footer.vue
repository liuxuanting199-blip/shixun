<template>
  <footer class="w-full border-t border-outline-variant/50 mt-auto pb-[calc(72px+env(safe-area-inset-bottom))] md:pb-0">
    <div
      class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop py-4"
    >
      <div class="flex flex-col items-center gap-2 text-center">
        <nav class="flex flex-wrap justify-center gap-x-8 gap-y-3" aria-label="页脚导航">
          <router-link
            to="/privacy"
            class="font-caption text-caption text-on-surface-variant hover:text-primary transition-colors"
            >隐私政策</router-link
          >
          <router-link
            to="/about"
            class="font-caption text-caption text-on-surface-variant hover:text-primary transition-colors"
            >关于语镜</router-link
          >
          <router-link
            to="/help"
            class="font-caption text-caption text-on-surface-variant hover:text-primary transition-colors"
            >帮助中心</router-link
          >
          <a
            href="mailto:demo@example.com"
            class="font-caption text-caption text-on-surface-variant hover:text-primary transition-colors"
            >联系我们</a
          >
        </nav>
        <div class="text-xs text-on-surface-variant">
          <div class="flex flex-wrap items-center justify-center gap-x-4 gap-y-2">
          </div>
        </div>
      </div>
    </div>
  </footer>
</template>
