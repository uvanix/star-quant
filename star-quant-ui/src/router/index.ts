import {createRouter, createWebHashHistory, type RouteRecordRaw} from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'index',
    component: () => import('@/views/index.vue'),
    meta: {title: 'index'},
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: {title: 'dashboard'}
      },
      {
        path: '/product',
        name: 'product',
        component: () => import('@/views/gateway/product.vue'),
        meta: {title: 'product'}
      },
      {
        path: '/gateway',
        name: 'gateway',
        component: () => import('@/views/gateway/index.vue'),
        meta: {title: 'gateway'}
      },
      {
        path: '/trading',
        name: 'trading',
        component: () => import('@/views/gateway/trade.vue'),
        meta: {title: 'trading'}
      },
      {
        path: '/playback',
        name: 'playback',
        component: () => import('@/views/playback/index.vue'),
        meta: {title: 'playback'}
      },
      {
        path: '/logger',
        name: 'logger',
        component: () => import('@/views/logger/index.vue'),
        meta: {title: 'logger'}
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes: routes,
  // 刷新时，滚动条位置还原
  scrollBehavior: () => ({left: 0, top: 0})
})

export default router
