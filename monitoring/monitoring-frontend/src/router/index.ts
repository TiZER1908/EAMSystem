import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

import AppLayout from '@/components/layout/AppLayout.vue'

const MainView = () => import('@/views/MainView.vue')
const MonitoringView = () => import('@/views/analytics/MonitoringView.vue')
const AdminUsersView = () => import('@/views/admin/AdminUsersView.vue')
const SettingsView = () => import('@/views/profile/SettingsView.vue')
const LoginView = () => import('@/views/auth/LoginView.vue')
const NotFoundView = () => import('@/views/error/NotFoundView.vue')
const AdminUserCreateView = () => import('@/views/admin/AdminUserCreateView.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { requiresAuth: false },
  },

  {
    path: '/',
    component: AppLayout,
    redirect: '/',
    meta: { requiresAuth: true },
    children: [
      {
        path: '/',
        name: 'main',
        component: MainView,
        meta: { title: 'Главная страница', roles: ['ADMIN', 'MASTER', 'TECHNICIAN', 'REQUESTER'] },
      },
      {
        path: 'monitoring',
        name: 'monitoring',
        component: MonitoringView,
        meta: { title: 'Мониторинг', roles: ['ADMIN'] },
      },
      {
        path: 'admin/users',
        name: 'admin-users',
        component: AdminUsersView,
        meta: { title: 'Пользователи', roles: ['ADMIN'] },
      },
      {
        path: 'admin/users/new',
        name: 'admin-user-create',
        component: AdminUserCreateView,
        meta: { title: 'Новый пользователь', roles: ['ADMIN'] },
      },
      {
        path: 'settings',
        name: 'settings',
        component: SettingsView,
        meta: { title: 'Настройки', roles: ['ADMIN', 'MASTER', 'TECHNICIAN', 'REQUESTER'] },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: NotFoundView,
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  const isAuthenticated = authStore.isAuthenticated

  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/monitoring-ui/login')
  } else if (to.path === '/monitoring-ui/login' && isAuthenticated) {
    next('/monitoring-ui')
  } else {
    next()
  }
})

router.afterEach((to) => {
  const title = (to.meta.title as string) ?? 'EAM System'
  document.title = `${title} | EAM System`
})

export default router
