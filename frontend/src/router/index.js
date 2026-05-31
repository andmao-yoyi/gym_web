import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '../store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    component: () => import('../views/front/FrontLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/front/Home.vue') },
      { path: 'coaches', name: 'front-coaches', component: () => import('../views/front/Coaches.vue') },
      { path: 'coach/:id', name: 'front-coach-detail', component: () => import('../views/front/CoachDetail.vue') },
      { path: 'equipments', name: 'front-equipments', component: () => import('../views/front/Equipments.vue') },
      { path: 'courses', name: 'front-courses', component: () => import('../views/front/Courses.vue') },
      { path: 'products', name: 'front-products', component: () => import('../views/front/Products.vue') },
      { path: 'product/:id', name: 'front-product-detail', component: () => import('../views/front/ProductDetail.vue') },
      { path: 'news', name: 'front-news', component: () => import('../views/front/NewsList.vue') },
      { path: 'news/:id', name: 'front-news-detail', component: () => import('../views/front/NewsDetail.vue') },
      { path: 'cart', name: 'front-cart', component: () => import('../views/front/Cart.vue'), meta: { requireUser: true } },
      { path: 'profile', name: 'front-profile', component: () => import('../views/front/Profile.vue'), meta: { requireUser: true } }
    ]
  },
  { path: '/login', name: 'login', component: () => import('../views/login/Login.vue') },
  { path: '/register', name: 'register', component: () => import('../views/login/Register.vue') },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requireAdmin: true },
    children: [
      { path: '', redirect: 'dashboard' },
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'profile', component: () => import('../views/admin/Profile.vue') },
      { path: 'users', component: () => import('../views/admin/Users.vue') },
      { path: 'coaches', component: () => import('../views/admin/Coaches.vue') },
      { path: 'messages', component: () => import('../views/admin/Messages.vue') },
      { path: 'ratings', component: () => import('../views/admin/Ratings.vue') },
      { path: 'equipments', component: () => import('../views/admin/Equipments.vue') },
      { path: 'rentals', component: () => import('../views/admin/Rentals.vue') },
      { path: 'courses', component: () => import('../views/admin/Courses.vue') },
      { path: 'selections', component: () => import('../views/admin/Selections.vue') },
      { path: 'appointments', component: () => import('../views/admin/Appointments.vue') },
      { path: 'cancels', component: () => import('../views/admin/Cancels.vue') },
      { path: 'schedules', component: () => import('../views/admin/Schedules.vue') },
      { path: 'product-types', component: () => import('../views/admin/ProductTypes.vue') },
      { path: 'products', component: () => import('../views/admin/Products.vue') },
      { path: 'orders', component: () => import('../views/admin/Orders.vue') },
      { path: 'news', component: () => import('../views/admin/News.vue') }
    ]
  },
  {
    path: '/coach',
    component: () => import('../views/coach/CoachLayout.vue'),
    meta: { requireCoach: true },
    children: [
      { path: '', redirect: 'dashboard' },
      { path: 'dashboard', component: () => import('../views/coach/Dashboard.vue') },
      { path: 'profile', component: () => import('../views/coach/Profile.vue') },
      { path: 'messages', component: () => import('../views/admin/Messages.vue') },
      { path: 'ratings', component: () => import('../views/admin/Ratings.vue') },
      { path: 'courses', component: () => import('../views/admin/Courses.vue') },
      { path: 'selections', component: () => import('../views/admin/Selections.vue') },
      { path: 'appointments', component: () => import('../views/admin/Appointments.vue') },
      { path: 'cancels', component: () => import('../views/admin/Cancels.vue') },
      { path: 'schedules', component: () => import('../views/admin/Schedules.vue') }
    ]
  }
]

const router = new VueRouter({ mode: 'history', routes })

router.beforeEach((to, from, next) => {
  const user = store.state.user
  if (to.meta.requireAdmin && (!user || user.role !== 'admin')) return next('/login')
  if (to.meta.requireCoach && (!user || user.role !== 'coach')) return next('/login')
  if (to.meta.requireUser && (!user || user.role !== 'user')) return next('/login')
  next()
})

export default router
