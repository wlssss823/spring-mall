import { createRouter, createWebHistory } from 'vue-router'
import Home from '../components/Home.vue'
import authService from '../services/authService'
import { ElMessage } from 'element-plus'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/',
      name: 'home',
      component: Home,
      meta: { requiresAuth: false },
      children: [
        // 普通用户可访问的路由
        {
          path: '',
          name: 'shop',
          component: () => import('../views/ShopView.vue'),
          meta: { requiresAuth: false, requiresAdmin: false }
        },
        {
          path: '/shop',
          name: 'shop-alias',
          component: () => import('../views/ShopView.vue'),
          meta: { requiresAuth: false, requiresAdmin: false }
        },
        {
          path: '/cart',
          name: 'cart',
          component: () => import('../views/CartView.vue'),
          meta: { requiresAuth: true, requiresAdmin: false }
        },
        {
          path: '/user-center',
          name: 'user-center',
          component: () => import('../views/UserCenterView.vue'),
          meta: { requiresAuth: true, requiresAdmin: false }
        },
        // 需要管理员权限的路由
        {
          path: '/employee',
          name: 'employee',
          component: () => import('../views/EmployeeViews.vue'),
          meta: { requiresAuth: true, requiresAdmin: true }
        },
        {
          path: '/product',
          name: 'product',
          component: () => import('../views/ProductViews.vue'),
          meta: { requiresAuth: true, requiresAdmin: true }
        },
        {
          path: '/category',
          name: 'category',
          component: () => import('../views/CategoryViews.vue'),
          meta: { requiresAuth: true, requiresAdmin: true }
        },
        {
          path: '/carousel',
          name: 'carousel',
          component: () => import('../views/CarouselView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true }
        },
      ]
    },
    // 默认重定向到商城首页
    {
      path: '/:pathMatch(.*)*',
      redirect: '/shop'
    }
  ]
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 检查路由是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth === true)) {
    // 首先检查本地是否有登录信息
    if (authService.isAuthenticated()) {
      // 本地有登录信息，检查是否需要管理员权限
      if (to.matched.some(record => record.meta.requiresAdmin === true)) {
        // 需要管理员权限，检查用户是否为管理员
        if (authService.isAdmin()) {
          // 是管理员，继续访问
          next()
        } else {
          // 不是管理员，重定向到商城首页
          ElMessage.error('您没有权限访问该页面')
          next({ name: 'shop' })
        }
      } else {
        // 不需要管理员权限，继续访问
        next()
      }
    } else {
      // 本地没有登录信息，尝试从后端验证登录状态
      try {
        const isLoggedIn = await authService.checkLoginStatus()
        if (isLoggedIn) {
          // 后端验证已登录，重新检查路由权限
          if (to.matched.some(record => record.meta.requiresAdmin === true)) {
            if (authService.isAdmin()) {
              next()
            } else {
              ElMessage.error('您没有权限访问该页面')
              next({ name: 'shop' })
            }
          } else {
            next()
          }
        } else {
          // 后端验证未登录，重定向到登录页
          next({ name: 'login' })
        }
      } catch (error) {
        console.error('验证登录状态失败:', error)
        // 验证失败，重定向到登录页
        next({ name: 'login' })
      }
    }
  } else {
    // 不需要认证，直接访问
    next()
  }
})

export default router
