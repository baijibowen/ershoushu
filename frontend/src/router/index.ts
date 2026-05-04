import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: 'book/:id',
        name: 'BookDetail',
        component: () => import('@/views/BookDetail.vue')
      },
      {
        path: 'publish',
        name: 'PublishBook',
        component: () => import('@/views/PublishBook.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { requiresAuth: true },
        children: [
          {
            path: '',
            name: 'MyBooks',
            component: () => import('@/views/profile/MyBooks.vue')
          },
          {
            path: 'orders',
            name: 'MyOrders',
            component: () => import('@/views/profile/MyOrders.vue')
          },
          {
            path: 'donations',
            name: 'MyDonations',
            component: () => import('@/views/profile/MyDonations.vue')
          },
          {
            path: 'balance',
            name: 'MyBalance',
            component: () => import('@/views/profile/MyBalance.vue')
          },
          {
            path: 'info',
            name: 'MyInfo',
            component: () => import('@/views/profile/MyInfo.vue')
          },
          {
            path: 'messages',
            name: 'MyMessages',
            component: () => import('@/views/profile/MyMessages.vue')
          }
        ]
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue')
      },
      {
        path: 'books',
        name: 'AdminBooks',
        component: () => import('@/views/admin/Books.vue')
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/Orders.vue')
      },
      {
        path: 'balance',
        name: 'AdminBalance',
        component: () => import('@/views/admin/Balance.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const token = sessionStorage.getItem('token')

  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.requiresAdmin) {
    if (!userStore.user || userStore.user.role !== 'ROLE_ADMIN') {
      next({ name: 'Home' })
      return
    }
  }

  if ((to.name === 'Login' || to.name === 'Register') && token) {
    next({ name: 'Home' })
    return
  }

  next()
})

export default router
