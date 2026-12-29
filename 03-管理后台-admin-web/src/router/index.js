import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

/**
 * 路由表
 * /report 为嵌套路由父级（填报数据相关页面），meta.requiresAuth 标记需要登录
 */
const routes = [
  {
    path: '/',
    redirect: '/report/list'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '用户登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'report',
        name: 'Report',
        component: () => import('@/views/ReportLayout.vue'),
        redirect: '/report/list',
        children: [
          {
            path: 'list',
            name: 'ReportList',
            component: () => import('@/views/ReportListView.vue'),
            meta: { title: '填报数据' }
          },
          {
            path: 'stats',
            name: 'ReportStats',
            component: () => import('@/views/StatsChartView.vue'),
            meta: { title: '统计面板' }
          },
          {
            path: 'trend',
            name: 'ReportTrend',
            component: () => import('@/views/ReportChartView.vue'),
            meta: { title: '月度趋势' }
          },
          {
            path: 'detail/:id',
            name: 'ReportDetail',
            component: () => import('@/views/ReportDetailView.vue'),
            props: true,
            meta: { title: '填报详情' }
          }
        ]
      },
      {
        path: 'about',
        name: 'About',
        component: () => import('@/views/AboutView.vue'),
        meta: { title: '关于系统' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/ProfileView.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'operlog',
        name: 'OperLog',
        component: () => import('@/views/OperLogView.vue'),
        meta: { title: '操作日志', requiresAdmin: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFoundView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 全局前置守卫：未登录拦截到登录页，并携带原目标地址
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 填报数据统计系统` : '填报数据统计系统'

  if (to.meta.requiresAuth && !userStore.isLogin) {
    ElMessage.warning('请先登录')
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  if (to.path === '/login' && userStore.isLogin) {
    next('/report/list')
    return
  }
  // 管理员页面权限校验（M8 操作日志页仅 ADMIN 可访问）
  if (to.meta.requiresAdmin && userStore.role !== 'ADMIN') {
    ElMessage.warning('无权限访问该页面')
    next('/report/list')
    return
  }
  next()
})

export default router
