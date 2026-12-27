<template><nav class="mobile-nav lg:hidden" aria-label="主导航"><router-link v-for="item in links" :key="item.to" :to="item.to" class="mobile-nav-item"><span class="material-symbols-outlined">{{ item.icon }}</span><span>{{ item.label }}</span></router-link></nav></template>
<script setup>
const links = [{ to: '/dashboard', label: '今天', icon: 'home' },{ to: '/story-center', label: '故事宇宙', icon: 'auto_stories' },{ to: '/review', label: '成长', icon: 'flare' },{ to: '/profile', label: '我的', icon: 'face' }]
</script>
<style scoped>
.mobile-nav{position:fixed;z-index:60;left:50%;bottom:max(12px,env(safe-area-inset-bottom));display:grid;grid-template-columns:repeat(4,1fr);width:min(calc(100% - 24px),500px);padding:7px;border:1px solid #e7e1fb;background:#fffdfdf2;border-radius:22px;box-shadow:0 15px 34px #4d3e7c20;backdrop-filter:blur(18px);transform:translateX(-50%)}.mobile-nav-item{display:grid;place-items:center;gap:2px;min-height:49px;border-radius:16px;color:#888097;font-size:10px;font-weight:650;transition:.2s}.mobile-nav-item .material-symbols-outlined{font-size:20px}.mobile-nav-item.router-link-active{color:#5c4cb2;background:#f0ecff}.mobile-nav-item.router-link-active .material-symbols-outlined{font-variation-settings:'FILL' 1}
</style>
