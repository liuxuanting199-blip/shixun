import { createRouter, createWebHistory } from 'vue-router'

// B-end (Studio) routes for Lexical Spark admin
const routes = [
  {
    path: '/login',
    name: 'studio-login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '管理员登录 · Lexical Spark Studio', public: true },
  },
  {
    path: '/',
    redirect: '/dashboard',
  },
  {
    path: '/dashboard',
    name: 'studio-dashboard',
    component: () => import('@/views/StudioDashboard.vue'),
    meta: { title: '控制面板 · Lexical Spark Studio' },
  },
  {
    path: '/content',
    name: 'content-library',
    component: () => import('@/views/ContentLibrary.vue'),
    meta: { title: '故事工坊 · Lexical Spark Studio' },
  },
  {
    path: '/content/manage',
    redirect: '/content',
  },
  {
    path: '/user-story-submissions',
    name: 'user-story-submissions',
    component: () => import('@/views/UserStorySubmissions.vue'),
    meta: { title: '用户故事投稿审核 · 语镜 Studio' },
  },
  {
    path: '/editor/new',
    name: 'story-create',
    component: () => import('@/views/StoryEditor.vue'),
    meta: { title: '新建故事 · Lexical Spark Studio' },
  },
  {
    path: '/editor/:storyId',
    name: 'story-editor',
    component: () => import('@/views/StoryEditor.vue'),
    meta: { title: '故事编辑器 · Lexical Spark Studio' },
  },
  {
    path: '/editor',
    redirect: '/editor/new',
  },
  {
    path: '/editor/:storyId/chapter/:chapterId',
    redirect: to => ({ path: `/editor/${to.params.storyId}`, query: { chapter: to.params.chapterId } }),
  },
  {
    path: '/users',
    name: 'user-management',
    component: () => import('@/views/UserManagement.vue'),
    meta: { title: '用户管理 · Lexical Spark Studio' },
  },
  {
    path: '/users/:userId',
    name: 'user-detail',
    component: () => import('@/views/UserDetail.vue'),
    meta: { title: '用户详情 · Lexical Spark Studio' },
  },
  {
    path: '/memberships',
    name: 'membership-management',
    component: () => import('@/views/MembershipManagement.vue'),
    meta: { title: '会员管理 · Lexical Spark Studio' },
  },
  {
    path: '/stats',
    name: 'data-stats',
    component: () => import('@/views/DataStats.vue'),
    meta: { title: '数据统计 · Lexical Spark Studio' },
  },
  {
    path: '/ai-monitor',
    name: 'ai-monitor',
    component: () => import('@/views/AIMonitor.vue'),
    meta: { title: 'AI 监控 · Lexical Spark Studio' },
  },
  {
    path: '/audit-log',
    name: 'audit-log',
    component: () => import('@/views/AuditLog.vue'),
    meta: { title: '审计日志 · Lexical Spark Studio' },
  },
  {
    path: '/team',
    name: 'team-management',
    component: () => import('@/views/TeamManagement.vue'),
    meta: { title: '团队管理 · Lexical Spark Studio' },
  },
  {
    path: '/settings',
    name: 'admin-settings',
    component: () => import('@/views/AdminSettings.vue'),
    meta: { title: '系统设置 · Lexical Spark Studio' },
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
  },
]

const router = createRouter({
  history: createWebHistory('/admin/'),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  },
})

router.beforeEach((to, from, next) => {
  if (to.meta?.title) document.title = to.meta.title
  if (to.meta?.public) {
    next()
    return
  }
  const token = localStorage.getItem('admin_token')
  if (!token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  next()
})

export default router
