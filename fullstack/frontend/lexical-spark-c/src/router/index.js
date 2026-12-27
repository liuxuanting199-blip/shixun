import { createRouter, createWebHistory } from 'vue-router'

// C-end (User) routes for Lexical Spark
const routes = [
  // Keep the browser entry URL stable while always showing the welcome guide.
  { path: '/', redirect: '/welcome' },
  { path: '/welcome', name: 'welcome', component: () => import('@/views/Welcome.vue'), meta: { title: '语镜 Spark · 沉浸式英语学习' } },
  { path: '/membership', name: 'membership', component: () => import('@/views/Membership.vue'), meta: { title: '会员中心 · Lexical Spark', requiresAuth: true } },
  // Auth (unified page: login + register toggle)
  { path: '/login', name: 'login', component: () => import('@/views/Auth.vue'), meta: { title: '登录 · Lexical Spark' } },
  { path: '/register', name: 'register', component: () => import('@/views/Auth.vue'), meta: { title: '注册 · Lexical Spark' } },
  { path: '/auth', redirect: '/login' },
  { path: '/onboarding', name: 'onboarding', component: () => import('@/views/Onboarding.vue'), meta: { title: '欢迎 · Lexical Spark' } },
  { path: '/story-create', name: 'story-create', component: () => import('@/views/StoryStudio.vue'), meta: { title: '小镜故事工坊 · 语镜', requiresAuth: true } },
  { path: '/my-stories', name: 'my-stories', component: () => import('@/views/MyStories.vue'), meta: { title: '我的故事库 · 语镜', requiresAuth: true } },
  { path: '/ai-story/:storyRunId', name: 'ai-story-run', component: () => import('@/views/InteractiveStory.vue'), meta: { title: '互动故事 · 语镜', requiresAuth: true } },

  // Main (with AppLayout)
  {
    path: '/dashboard',
    name: 'dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { title: '仪表盘 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/story-center',
    name: 'story-center',
    component: () => import('@/views/StoryCenter.vue'),
    meta: { title: '故事中心 · Lexical Spark' },
  },
  {
    path: '/library',
    name: 'library',
    component: () => import('@/views/Library.vue'),
    meta: { title: '全部故事 · Lexical Spark' },
  },
  {
    path: '/story/:storyId',
    name: 'story-detail',
    component: () => import('@/views/StoryDetail.vue'),
    meta: { title: '故事详情 · Lexical Spark' },
  },
  {
    path: '/reading/:storyId/:chapterId',
    name: 'reading',
    component: () => import('@/views/Reading.vue'),
    meta: { title: '章节学习 · Lexical Spark' },
  },
  {
    // 兼容旧链接 /reading/:chapterId - 跳到故事中心让用户重新选择
    path: '/reading/:chapterId',
    redirect: '/story-center',
  },
  {
    path: '/notebook',
    name: 'notebook',
    component: () => import('@/views/Notebook.vue'),
    meta: { title: '生词本 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/review',
    name: 'review',
    component: () => import('@/views/Review.vue'),
    meta: { title: '生词复习 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/writing/:storyId?/:chapterId?',
    name: 'writing',
    component: () => import('@/views/Writing.vue'),
    meta: { title: '写作工坊 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '成长中心 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/profile/edit',
    name: 'profile-edit',
    component: () => import('@/views/ProfileEdit.vue'),
    meta: { title: '编辑资料 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/profile/:userId',
    name: 'profile-public',
    redirect: '/profile',
  },
  {
    path: '/achievements',
    name: 'achievements',
    component: () => import('@/views/Achievements.vue'),
    meta: { title: '我的成就 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/listening/:storyId?/:chapterId?',
    name: 'listening',
    component: () => import('@/views/Listening.vue'),
    meta: { title: '听力训练 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/speaking/:storyId?/:chapterId?',
    name: 'speaking',
    component: () => import('@/views/Speaking.vue'),
    meta: { title: '口语工作室 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/diagnostic',
    name: 'diagnostic',
    component: () => import('@/views/Diagnostic.vue'),
    meta: { title: '能力诊断 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/diagnostic/result',
    name: 'diagnostic-result',
    component: () => import('@/views/DiagnosticResult.vue'),
    meta: { title: '诊断结果 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/notifications',
    name: 'notifications',
    component: () => import('@/views/Notifications.vue'),
    meta: { title: '通知中心 · Lexical Spark', requiresAuth: true },
  },
  {
    path: '/search',
    name: 'search',
    component: () => import('@/views/Search.vue'),
    meta: { title: '搜索 · Lexical Spark' },
  },
  {
    path: '/error',
    name: 'error',
    component: () => import('@/views/ErrorStates.vue'),
    meta: { title: '页面错误 · Lexical Spark' },
  },
  {
    path: '/reminder',
    name: 'reminder',
    redirect: '/dashboard',
  },
  {
    path: '/about',
    name: 'about',
    component: () => import('@/views/About.vue'),
    meta: { title: '关于语镜 · Lexical Spark' },
  },
  {
    path: '/help',
    name: 'help',
    component: () => import('@/views/Help.vue'),
    meta: { title: '帮助中心 · Lexical Spark' },
  },
  {
    path: '/privacy',
    name: 'privacy',
    component: () => import('@/views/Privacy.vue'),
    meta: { title: '隐私政策 · Lexical Spark' },
  },
  {
    // Forgot-password flow. Re-uses Auth.vue for now.
    path: '/forgot-password',
    name: 'forgot-password',
    component: () => import('@/views/Auth.vue'),
    meta: { title: '找回密码 · Lexical Spark' },
  },
  {
    // 管理端与用户端共用同一站点：统一登录页识别管理员身份后会落到 /admin/。
    path: '/admin/login',
    name: 'admin-login',
    beforeEnter() {
      const adminBase = import.meta.env.VITE_ADMIN_BASE_URL || '/admin/'
      window.location.href = adminBase.endsWith('/') ? `${adminBase}login` : `${adminBase}/login`
    },
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/error',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  },
})

router.beforeEach((to, from, next) => {
  if (to.meta?.title) document.title = to.meta.title
  const hasToken = Boolean(localStorage.getItem('lexical_token'))
  if (to.meta?.requiresAuth && !hasToken) {
    next({ name: 'login', query: { redirect: to.fullPath } })
    return
  }
  next()
})

export default router
