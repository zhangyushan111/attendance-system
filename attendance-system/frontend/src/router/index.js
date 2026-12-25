import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '../store/user'

// 路由表：roles 为可访问该页面的角色，未登录或角色不匹配时拦截
const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/checkin',
    children: [
      { path: 'checkin', component: () => import('../views/CheckIn.vue'), meta: { title: '刷脸打卡', roles: ['employee', 'supervisor', 'hr', 'admin'] } },
      { path: 'face', component: () => import('../views/FaceRegister.vue'), meta: { title: '人脸录入', roles: ['employee', 'supervisor', 'hr', 'admin'] } },
      { path: 'records', component: () => import('../views/MyRecords.vue'), meta: { title: '我的考勤', roles: ['employee', 'supervisor', 'hr', 'admin'] } },
      { path: 'leave', component: () => import('../views/Leave.vue'), meta: { title: '请假与加班', roles: ['employee', 'supervisor', 'hr', 'admin'] } },
      { path: 'approve', component: () => import('../views/Approve.vue'), meta: { title: '审批中心', roles: ['supervisor', 'hr'] } },
      { path: 'report', component: () => import('../views/Report.vue'), meta: { title: '考勤报表', roles: ['supervisor', 'hr', 'admin'] } },
      { path: 'manage', component: () => import('../views/Manage.vue'), meta: { title: '员工与组织', roles: ['hr', 'admin'] } }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.public) return true
  if (!store.isLogin) return '/login'
  if (to.meta.roles && !to.meta.roles.includes(store.role)) return '/checkin'
  return true
})

export default router
