import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../pages/Login/LoginPage.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    component: () => import('../components/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('../pages/Home/HomePage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'realtime-fund',
        name: 'RealTimeFund',
        component: () => import('../pages/RealTimeFund/RealTimeFundPage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'funds',
        name: 'Funds',
        component: () => import('../pages/Funds/FundsPage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'funds/:code',
        name: 'FundDetail',
        component: () => import('../pages/FundDetail/FundDetailPage.vue'),
        props: true,
        meta: { requiresAuth: true },
      },
      {
        path: 'rankings',
        name: 'Rankings',
        component: () => import('../pages/Rankings/RankingsPage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'holdings',
        name: 'Holdings',
        component: () => import('../pages/Holdings/HoldingsPage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'analytics',
        name: 'Analytics',
        component: () => import('../pages/Analytics/AnalyticsPage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'prediction',
        name: 'Prediction',
        component: () => import('../pages/Prediction/PredictionPage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'notification',
        name: 'Notification',
        component: () => import('../pages/Notification/NotificationPage.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('../pages/Settings/SettingsPage.vue'),
        meta: { requiresAuth: true },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()

  if (to.meta.public) {
    if (authStore.isAuthenticated && to.name === 'Login') {
      next({ name: 'Home' })
    } else {
      next()
    }
    return
  }

  if (to.meta.requiresAuth !== false && !authStore.isAuthenticated) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  next()
})

export default router
