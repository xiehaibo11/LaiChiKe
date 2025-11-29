import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import Login from '../views/Login.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'Login',
    component: Login
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue')
  },
  {
    path: '/merchants',
    name: 'Merchants',
    component: () => import('../views/MerchantList.vue')
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('../views/ProductList.vue')
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('../views/OrderList.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
