<template>
  <StudioLayout>
    <main class="mx-auto max-w-page_max_width px-6 pb-12 pt-8 lg:px-10">
      <header class="mb-8"><p class="mb-2 text-label font-semibold text-primary">系统权限</p><h1 class="text-[30px] font-bold tracking-tight text-on-surface">团队管理</h1><p class="mt-2 text-body text-on-surface-variant">后台多成员、角色分配与邀请记录需要独立的持久化权限模型。</p></header>
      <section class="max-w-3xl rounded-card border border-outline/35 bg-surface p-7 card-shadow"><span class="material-symbols-outlined rounded-2xl bg-accent-container p-3 text-accent text-[28px]">admin_panel_settings</span><h2 class="mt-5 text-h3 font-bold text-on-surface">尚未启用多成员管理</h2><p class="mt-3 max-w-2xl leading-7 text-body text-on-surface-variant">当前部署使用环境变量中的初始化超级管理员账号。项目尚未提供创建后台成员、授权或停用成员的后端接口，因此这里不会显示示例团队成员，也不会提供无法保存的“邀请”按钮。</p><div class="mt-6 rounded-xl bg-surface-container-low p-5 text-caption leading-6 text-on-surface-variant"><p class="font-bold text-on-surface">上线前建议</p><ul class="mt-2 list-disc space-y-1 pl-5"><li>增加管理员账号 CRUD、角色权限矩阵和邀请令牌。</li><li>将每次权限变更写入审计日志，并记录操作者、IP 与时间。</li><li>完成接口后再开放本页的管理操作。</li></ul></div></section>
    </main>
  </StudioLayout>
</template>
<script setup>import StudioLayout from '@/components/layout/StudioLayout.vue'</script>
