/**
 * Vue Router 4 — routes table.
 * 17 routes total: 11 C-end + 4 Admin + 3 errors + 1 diagnostic.
 *
 * Each route declares a layout via meta.layout.
 * Views are lazy-loaded.
 */

import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

export type LayoutName = 'default' | 'learn' | 'admin' | 'blank' | 'error'

declare module 'vue-router' {
  interface RouteMeta {
    title: string
    layout?: LayoutName
    requiresAuth?: boolean
    requiresAdmin?: boolean
  }
}

const routes: RouteRecordRaw[] = [
  // ============ C-end: Error states ============
  {
    path: '/error/404',
    name: 'Error404',
    component: () => import('@/views/errors/NotFound.vue'),
    meta: { title: 'Page not found', layout: 'error' }
  },
  {
    path: '/error/empty',
    name: 'ErrorEmpty',
    component: () => import('@/views/errors/Empty.vue'),
    meta: { title: 'Nothing here yet', layout: 'error' }
  },
  {
    path: '/error/network',
    name: 'ErrorNetwork',
    component: () => import('@/views/errors/Network.vue'),
    meta: { title: 'Connection failed', layout: 'error' }
  },
  // ============ C-end: Learning flow ============
  {
    path: '/learn/reading/:chapterId',
    name: 'Reading',
    component: () => import('@/views/c1-reading/Reading.vue'),
    meta: { title: 'Reading · Lexical Spark', layout: 'learn', requiresAuth: true }
  },
  {
    path: '/learn/listening/:chapterId',
    name: 'Listening',
    component: () => import('@/views/c6-listening/Listening.vue'),
    meta: { title: 'Listening · Lexical Spark', layout: 'learn', requiresAuth: true }
  },
  {
    path: '/learn/speaking/:chapterId',
    name: 'Speaking',
    component: () => import('@/views/c5-speaking/Speaking.vue'),
    meta: { title: 'Speaking · Lexical Spark', layout: 'learn', requiresAuth: true }
  },
  {
    path: '/learn/writing/:chapterId',
    name: 'Writing',
    component: () => import('@/views/c7-writing/Writing.vue'),
    meta: { title: 'Writing · Lexical Spark', layout: 'learn', requiresAuth: true }
  },
  // ============ C-end: Story & Library ============
  {
    path: '/story-center',
    name: 'StoryCenter',
    component: () => import('@/views/c3-story-center/StoryCenter.vue'),
    meta: { title: 'Story Center · Lexical Spark', layout: 'default', requiresAuth: true }
  },
  {
    path: '/notebook',
    name: 'Notebook',
    component: () => import('@/views/c4-notebook/Notebook.vue'),
    meta: { title: 'Vocabulary Notebook · Lexical Spark', layout: 'default', requiresAuth: true }
  },
  // ============ C-end: Personal ============
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/c2-dashboard/Dashboard.vue'),
    meta: { title: 'Dashboard · Lexical Spark', layout: 'default', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/c8-profile/Profile.vue'),
    meta: { title: 'Profile · Lexical Spark', layout: 'default', requiresAuth: true }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/c9-settings/Settings.vue'),
    meta: { title: 'Settings · Lexical Spark', layout: 'default', requiresAuth: true }
  },
  {
    path: '/diagnostic',
    name: 'Diagnostic',
    component: () => import('@/views/c-diagnostic/Diagnostic.vue'),
    meta: { title: 'Diagnostic · Lexical Spark', layout: 'blank', requiresAuth: true }
  },
  // ============ B-end: Studio (Admin) ============
  {
    path: '/admin',
    redirect: '/admin/dashboard'
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/admin/AdminDashboard.vue'),
    meta: { title: 'Dashboard · Studio', layout: 'admin', requiresAdmin: true }
  },
  {
    path: '/admin/content',
    name: 'AdminContent',
    component: () => import('@/views/admin/AdminContent.vue'),
    meta: { title: 'Story Studio · Studio', layout: 'admin', requiresAdmin: true }
  },
  {
    path: '/admin/editor/:storyId?',
    name: 'AdminEditor',
    component: () => import('@/views/admin/AdminEditor.vue'),
    meta: { title: 'Story Editor · Studio', layout: 'admin', requiresAdmin: true }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('@/views/admin/AdminUsers.vue'),
    meta: { title: 'User Management · Studio', layout: 'admin', requiresAdmin: true }
  },
  // ============ 404 fallback ============
  {
    path: '/:pathMatch(.*)*',
    redirect: '/error/404'
  }
]

export const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  if (to.meta?.title) {
    document.title = to.meta.title
  }
  next()
})
