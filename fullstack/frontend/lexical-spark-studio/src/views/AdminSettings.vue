<template>
  <StudioLayout>
    <main class="mx-auto max-w-page_max_width px-6 pb-12 pt-8 lg:px-10">
      <header class="mb-8"><p class="mb-2 text-label font-semibold text-primary">部署配置</p><h1 class="text-[30px] font-bold tracking-tight text-on-surface">后台设置</h1><p class="mt-2 text-body text-on-surface-variant">生产环境的密钥和服务配置由环境变量管理，不在浏览器中读取或编辑。</p></header>
      <section class="max-w-3xl rounded-card border border-outline/35 bg-surface p-7 card-shadow"><span class="material-symbols-outlined rounded-2xl bg-primary-fixed p-3 text-primary text-[28px]">tune</span><h2 class="mt-5 text-h3 font-bold text-on-surface">安全配置不在前端保存</h2><p class="mt-3 max-w-2xl leading-7 text-body text-on-surface-variant">原有设置页只是前端示例状态，没有后端保存接口。为避免把未生效的开关当成真实配置，本页不再展示或修改这些示例数据。</p><div class="mt-6 grid gap-3 sm:grid-cols-2"><router-link to="/ai-monitor" class="rounded-xl border border-outline/35 bg-surface-container-low px-5 py-4 transition-colors hover:bg-primary-fixed"><span class="text-caption font-bold text-primary">查看 AI 配置状态</span><p class="mt-1 text-[11px] text-on-surface-variant">仅显示脱敏后的实际运行配置。</p></router-link><div class="rounded-xl border border-outline/35 bg-surface-container-low px-5 py-4"><span class="text-caption font-bold text-on-surface">配置来源</span><p class="mt-1 text-[11px] text-on-surface-variant">`.env`、部署平台环境变量与服务端配置文件。</p></div></div><div class="mt-6 rounded-xl bg-accent-container p-5 text-caption leading-6 text-on-surface"><span class="font-bold">安全提示：</span>支付密钥、AI 密钥、数据库密码和 JWT 密钥不得经由管理端页面提交，也不应提交到 Git。</div></section>
    </main>
  </StudioLayout>
</template>
<script setup>import StudioLayout from '@/components/layout/StudioLayout.vue'</script>
