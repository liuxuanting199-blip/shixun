<template>
  <AppLayout>
    <main class="flex-grow w-full">
      <!-- Hero -->
      <section class="relative overflow-hidden bg-gradient-to-br from-primary-fixed via-surface to-[#EDE9FE] pt-24 md:pt-32 pb-20 md:pb-24 px-margin_mobile md:px-margin_desktop">
        <div class="absolute top-10 right-10 w-72 h-72 bg-primary/20 rounded-full blur-3xl opacity-50"></div>
        <div class="absolute bottom-10 left-10 w-64 h-64 bg-secondary/20 rounded-full blur-3xl opacity-50"></div>

        <div class="max-w-content_max_width mx-auto relative z-10 text-center">
          <!-- App Icon -->
          <div class="inline-flex w-20 h-20 rounded-3xl bg-gradient-to-br from-primary to-secondary items-center justify-center mb-6 shadow-[0_12px_32px_rgba(38,80,207,0.35)]">
            <span class="material-symbols-outlined text-white text-[44px]">auto_stories</span>
          </div>

          <h1 class="font-h1 text-h1-mobile md:text-h1 text-on-surface mb-3">语镜 Lexical Spark</h1>
          <p class="font-body text-body md:text-section-title text-on-surface-variant mb-6">像读一本精装书一样学英语</p>
          <span class="inline-block px-3 py-1.5 bg-surface-container-lowest border border-outline-variant/40 rounded-full font-label text-label text-on-surface-variant">
            Version 1.0.0
          </span>
        </div>
      </section>

      <!-- Stats -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop -mt-12 relative z-20">
        <div class="bg-surface-container-lowest rounded-[24px] shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] grid grid-cols-3 divide-x divide-outline-variant/20">
          <div class="py-6 md:py-8 text-center">
            <p class="font-h2 text-h2 text-primary">12万+</p>
            <p class="font-caption text-caption text-on-surface-variant mt-1">注册用户</p>
          </div>
          <div class="py-6 md:py-8 text-center">
            <p class="font-h2 text-h2 text-secondary">1000+</p>
            <p class="font-caption text-caption text-on-surface-variant mt-1">剧情章节</p>
          </div>
          <div class="py-6 md:py-8 text-center">
            <p class="font-h2 text-h2 text-[#B45309]">12条</p>
            <p class="font-caption text-caption text-on-surface-variant mt-1">故事剧情线</p>
          </div>
        </div>
      </section>

      <!-- App Preview -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="relative max-w-[320px] mx-auto">
          <div class="aspect-[320/600] rounded-[40px] bg-gradient-to-br from-primary via-secondary to-[#7C3AED] p-3 shadow-[0_24px_60px_rgba(38,80,207,0.35)]">
            <div class="w-full h-full rounded-[32px] bg-surface-container-lowest overflow-hidden p-6 flex flex-col gap-4">
              <div class="flex items-center justify-between">
                <div>
                  <p class="font-caption text-caption text-on-surface-variant">现在学习</p>
                  <p class="font-h3 text-h3 text-on-surface">Chapter 05</p>
                </div>
                <div class="w-10 h-10 rounded-full bg-primary-fixed flex items-center justify-center">
                  <span class="material-symbols-outlined text-primary">play_arrow</span>
                </div>
              </div>
              <div class="w-full h-32 rounded-2xl bg-gradient-to-br from-primary-fixed to-[#EDE9FE] flex items-center justify-center">
                <span class="text-6xl">📚</span>
              </div>
              <div class="space-y-2">
                <p class="font-body text-body text-on-surface font-semibold">Business Interview</p>
                <p class="font-caption text-caption text-on-surface-variant">Emily 的求职故事</p>
                <div class="h-1.5 bg-surface-variant rounded-full overflow-hidden">
                  <div class="h-full w-3/4 bg-primary rounded-full"></div>
                </div>
                <p class="font-caption text-caption text-primary">72% 完成</p>
              </div>
              <div class="grid grid-cols-3 gap-2 mt-auto">
                <div class="aspect-square rounded-xl bg-primary-fixed flex flex-col items-center justify-center">
                  <span class="material-symbols-outlined text-primary text-[20px]">menu_book</span>
                  <span class="font-label text-label text-primary mt-0.5">生词</span>
                </div>
                <div class="aspect-square rounded-xl bg-[#FEF3C7] flex flex-col items-center justify-center">
                  <span class="material-symbols-outlined text-[#B45309] text-[20px]">mic</span>
                  <span class="font-label text-label text-[#B45309] mt-0.5">口语</span>
                </div>
                <div class="aspect-square rounded-xl bg-[#EDE9FE] flex flex-col items-center justify-center">
                  <span class="material-symbols-outlined text-secondary text-[20px]">edit</span>
                  <span class="font-label text-label text-secondary mt-0.5">写作</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Product Story -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="bg-gradient-to-br from-primary to-secondary rounded-[24px] p-8 md:p-12 shadow-[0_8px_30px_rgba(38,80,207,0.2)] text-white relative overflow-hidden">
          <div class="absolute top-0 right-0 w-64 h-64 bg-white/10 rounded-full blur-3xl"></div>
          <div class="relative z-10 max-w-2xl">
            <span class="font-label text-label uppercase tracking-wider opacity-80">产品故事</span>
            <h2 class="font-h2 text-h2 md:text-[32px] md:leading-tight mt-3 mb-4">为什么是语镜?</h2>
            <p class="font-body text-body md:text-section-title leading-relaxed opacity-95">
              我们相信语言学习的本质不是背单词,而是理解一个世界。语镜把英语学习藏进一个个引人入胜的故事里——商务谈判、咖啡店闲聊、悬疑推理、亚洲旅行。
              每读完一章,你不仅多认识了几个单词,更看见了一种文化的思维方式。
            </p>
            <p class="font-body text-body md:text-section-title leading-relaxed opacity-95 mt-4">
              这不是另一个背单词 App,这是一面语镜。
            </p>
          </div>
        </div>
      </section>

      <!-- Core Features -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="text-center mb-10">
          <span class="font-label text-label uppercase text-on-surface-variant tracking-wider">核心特色</span>
          <h2 class="font-h2 text-h2 md:text-[32px] md:leading-tight text-on-surface mt-2">为什么选择语镜</h2>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div class="bg-surface-container-lowest rounded-[24px] p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] hover:shadow-[0_12px_40px_rgba(0,0,0,0.08)] transition-shadow">
            <div class="w-14 h-14 rounded-2xl bg-primary-fixed flex items-center justify-center mb-5">
              <span class="material-symbols-outlined text-primary text-[28px]">auto_stories</span>
            </div>
            <h3 class="font-h3 text-h3 text-on-surface mb-3">沉浸式剧情学习</h3>
            <p class="font-body text-body text-on-surface-variant leading-relaxed">
              12 条剧情线,1000+ 章节,从求职面试到悬疑推理,在故事里自然吸收语言。
            </p>
          </div>

          <div class="bg-surface-container-lowest rounded-[24px] p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] hover:shadow-[0_12px_40px_rgba(0,0,0,0.08)] transition-shadow">
            <div class="w-14 h-14 rounded-2xl bg-[#EDE9FE] flex items-center justify-center mb-5">
              <span class="material-symbols-outlined text-secondary text-[28px]">psychology</span>
            </div>
            <h3 class="font-h3 text-h3 text-on-surface mb-3">AI 智能陪练</h3>
            <p class="font-body text-body text-on-surface-variant leading-relaxed">
              口语评分、写作批改、智能问答,7x24 小时专属 AI 老师陪你打磨每一个表达。
            </p>
          </div>

          <div class="bg-surface-container-lowest rounded-[24px] p-8 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] hover:shadow-[0_12px_40px_rgba(0,0,0,0.08)] transition-shadow">
            <div class="w-14 h-14 rounded-2xl bg-[#FEF3C7] flex items-center justify-center mb-5">
              <span class="material-symbols-outlined text-[#B45309] text-[28px]">target</span>
            </div>
            <h3 class="font-h3 text-h3 text-on-surface mb-3">个性化推荐</h3>
            <p class="font-body text-body text-on-surface-variant leading-relaxed">
              根据你的水平和兴趣智能匹配内容,从 A2 到 B2 阶梯式成长,告别盲目刷题。
            </p>
          </div>
        </div>
      </section>

      <!-- Team -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="text-center mb-10">
          <span class="font-label text-label uppercase text-on-surface-variant tracking-wider">团队介绍</span>
          <h2 class="font-h2 text-h2 md:text-[32px] md:leading-tight text-on-surface mt-2">遇见语镜的造梦者</h2>
        </div>
        <div class="grid grid-cols-2 md:grid-cols-4 gap-6">
          <div
            v-for="member in team"
            :key="member.name"
            class="bg-surface-container-lowest rounded-[24px] p-6 text-center shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC]"
          >
            <div class="w-20 h-20 rounded-full mx-auto mb-4 bg-gradient-to-br flex items-center justify-center text-white font-h3 text-h3" :class="member.gradient">
              {{ member.name.slice(0, 1) }}
            </div>
            <p class="font-body text-body font-semibold text-on-surface">{{ member.name }}</p>
            <p class="font-caption text-caption text-on-surface-variant mt-1">{{ member.role }}</p>
            <p class="font-caption text-caption text-primary mt-2">{{ member.bio }}</p>
          </div>
        </div>
      </section>

      <!-- Join Us CTA -->
      <section class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-20 md:mt-24">
        <div class="bg-surface-container-lowest rounded-[24px] p-8 md:p-12 shadow-[0_8px_30px_rgba(0,0,0,0.06)] border border-[#ECECEC] text-center relative overflow-hidden">
          <div class="absolute top-0 left-1/2 -translate-x-1/2 w-96 h-96 bg-primary-fixed rounded-full blur-3xl opacity-40"></div>
          <div class="relative z-10">
            <h2 class="font-h2 text-h2 md:text-[32px] md:leading-tight text-on-surface mb-3">成为语镜的早期用户</h2>
            <p class="font-body text-body md:text-section-title text-on-surface-variant mb-8 max-w-xl mx-auto">
              我们正在寻找热爱语言、相信故事的伙伴。无论你是产品控、内容创作者还是单纯的英语爱好者,都欢迎加入。
            </p>
            <div class="flex flex-col sm:flex-row gap-4 justify-center">
              <router-link
                to="/help"
                class="px-6 py-3 bg-primary text-on-primary rounded-full font-label text-label hover:bg-primary-fixed-dim transition-colors shadow-lg shadow-primary/30 inline-flex items-center justify-center gap-2"
              >
                <span class="material-symbols-outlined text-[18px]">help</span>
                查看帮助
              </router-link>
              <router-link
                to="/dashboard"
                class="px-6 py-3 bg-surface-container-lowest border border-primary text-primary rounded-full font-label text-label hover:bg-primary-fixed transition-colors inline-flex items-center justify-center gap-2"
              >
                <span class="material-symbols-outlined text-[18px]">school</span>
                立即体验
              </router-link>
            </div>
          </div>
        </div>
      </section>

      <!-- Footer Info -->
      <footer class="max-w-content_max_width mx-auto px-margin_mobile md:px-margin_desktop mt-16 pb-12">
        <div class="border-t border-outline-variant/30 pt-8">
          <div class="flex flex-wrap items-center justify-center gap-4 mb-6">
            <a
              v-for="social in socials"
              :key="social.name"
              :href="social.href"
              :aria-label="social.name"
              class="w-11 h-11 rounded-full bg-surface-container-lowest border border-outline-variant/30 flex items-center justify-center text-on-surface-variant hover:border-primary hover:text-primary transition-colors"
            >
              <span class="material-symbols-outlined text-[20px]">{{ social.icon }}</span>
            </a>
          </div>
          <div class="text-center space-y-1">
            <p class="font-caption text-caption text-on-surface-variant">
              <router-link to="/privacy" class="hover:text-primary">数据处理说明</router-link>
              <span class="mx-2">·</span>
              <router-link to="/help" class="hover:text-primary">帮助中心</router-link>
            </p>
            <p class="font-caption text-caption text-on-surface-variant">
              本地开发版本 · 正式上线前需补充主体备案与公安备案信息
            </p>
            <p class="font-caption text-caption text-on-surface-variant">
              © 2026 Lexical Spark. All rights reserved.
            </p>
          </div>
        </div>
      </footer>
    </main>
  </AppLayout>
</template>

<script setup>
import AppLayout from '@/components/layout/AppLayout.vue'

const team = [
  { name: '产品', role: '学习体验', bio: '负责学习路径与会员体验设计', gradient: 'from-primary to-secondary' },
  { name: '内容', role: '内容治理', bio: '负责语料授权、校验与版本管理', gradient: 'from-[#B45309] to-[#F59E0B]' },
  { name: 'AI', role: '智能能力', bio: '负责 RAG、评测与模型安全', gradient: 'from-secondary to-[#7C3AED]' },
  { name: '工程', role: '平台研发', bio: '负责双栈服务、数据与交付质量', gradient: 'from-[#0EA5E9] to-primary' },
]

const socials = []
</script>
