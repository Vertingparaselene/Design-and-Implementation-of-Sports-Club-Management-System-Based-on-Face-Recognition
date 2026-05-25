import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'members',
        name: 'MemberList',
        component: () => import('../views/MemberList.vue'),
        meta: { title: '会员管理' }
      },
      {
        path: 'members/:id',
        name: 'MemberDetail',
        component: () => import('../views/MemberDetail.vue'),
        meta: { title: '会员详情' }
      },
      {
        path: 'activities',
        name: 'ActivityList',
        component: () => import('../views/ActivityList.vue'),
        meta: { title: '活动管理' }
      },
      {
        path: 'venues',
        name: 'VenueList',
        component: () => import('../views/VenueList.vue'),
        meta: { title: '场馆管理' }
      },
      {
        path: 'recommend',
        name: 'Recommend',
        component: () => import('../views/Recommend.vue'),
        meta: { title: '智能推荐' }
      },
      {
        path: 'checkin',
        name: 'CheckIn',
        component: () => import('../views/CheckIn.vue'),
        meta: { title: '人脸签到' }
      },
      {
        path: 'face-register',
        name: 'FaceRegister',
        component: () => import('../views/FaceRegister.vue'),
        meta: { title: '人脸注册' }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('../views/UserManage.vue'),
        meta: { title: '用户管理', admin: true }
      },
      {
        path: 'admin/logs',
        name: 'OperationLogs',
        component: () => import('../views/OperationLogs.vue'),
        meta: { title: '操作日志', admin: true }
      },
      {
        path: 'admin/stats',
        name: 'AdminStats',
        component: () => import('../views/AdminStats.vue'),
        meta: { title: '数据统计', admin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Route guard: Check token and admin role
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  const isAdmin = (userInfo?.role || '').toUpperCase() === 'ADMIN'

  if (to.meta.public) {
    if (token && to.path === '/login') {
      next('/dashboard')
    } else {
      next()
    }
  } else if (to.meta.admin && !isAdmin) {
    next('/dashboard')
  } else {
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
