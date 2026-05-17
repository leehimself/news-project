import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/',          name: 'Root',       redirect: '/home' },
  { path: '/home',      name: 'Home',       component: () => import('../views/Home.vue'),       meta: { requiresAuth: true } },
  { path: '/news/:id',  name: 'NewsDetail', component: () => import('../views/NewsDetail.vue'), meta: { requiresAuth: true } },
  { path: '/login',     name: 'LoginPage',  component: () => import('../views/Login.vue') },
  { path: '/register',  name: 'Register',   component: () => import('../views/Register.vue') },
  { path: '/categories', name: 'Categories', component: () => import('../views/Categories.vue'), meta: { requiresAuth: true } },
  { path: '/category/:id', name: 'Category', component: () => import('../views/Category.vue'), meta: { requiresAuth: true } },
  { path: '/search',    name: 'Search',     component: () => import('../views/Search.vue'),     meta: { requiresAuth: true } },
  { path: '/profile',   name: 'Profile',    component: () => import('../views/Profile.vue'),    meta: { requiresAuth: true } },
  { path: '/favorites', name: 'Favorites',  component: () => import('../views/Favorites.vue'),  meta: { requiresAuth: true } },
  { path: '/publish',   name: 'NewsPublish', component: () => import('../views/NewsPublish.vue'), meta: { requiresAuth: true } },
  { path: '/admin',            name: 'Admin',      component: () => import('../views/Admin.vue'),      meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/admin/news/upload', name: 'NewsUpload', component: () => import('../views/admin/NewsUpload.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: () => import('../views/NotFound.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, behavior: 'smooth' }
    return { top: 0, behavior: 'smooth' }
  }
})

// Prefetch data for common routes
router.beforeResolve((to, from, next) => {
  // Preload likely next routes
  if (to.name === 'Home') {
    import('../views/NewsDetail.vue')
  }
  next()
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  let isAdmin = false
  try {
    const info = JSON.parse(localStorage.getItem('userInfo') || '{}')
    isAdmin = info.isAdmin === true
  } catch (e) {
    // ignore parse error
  }

  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && !isAdmin) {
    next('/home')
    return
  }

  if (token && (to.path === '/' || to.path === '/login')) {
    next('/home')
    return
  }

  next()
})

export default router
