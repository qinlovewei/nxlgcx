import { createRouter, createWebHistory } from 'vue-router'
import { getLoginRole, getToken } from '../store/auth'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('../views/LoginView.vue') },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    children: [
      { path: 'student/dashboard', component: () => import('../views/student/StudentDashboard.vue') },
      { path: 'student/activities', component: () => import('../views/student/StudentRegistrationPage.vue') },
      { path: 'student/registrations', component: () => import('../views/student/StudentRegistrationPage.vue') },
      { path: 'student/projects', component: () => import('../views/student/StudentProjectApplyView.vue') },
      { path: 'student/my-projects', component: () => import('../views/student/StudentMyProjectsView.vue') },
      { path: 'student/notices', component: () => import('../views/student/StudentNoticesView.vue') },

      { path: 'teacher/dashboard', component: () => import('../views/SimplePage.vue'), props: { title: '教师首页', desc: '欢迎进入教师工作台。' } },
      { path: 'teacher/registrations', component: () => import('../views/SimplePage.vue'), props: { title: '待审核报名' } },
      { path: 'teacher/projects', component: () => import('../views/SimplePage.vue'), props: { title: '待审核项目' } },

      { path: 'admin/dashboard', component: () => import('../views/SimplePage.vue'), props: { title: '管理员首页', desc: '欢迎进入管理员工作台。' } },
      { path: 'admin/activities', component: () => import('../views/SimplePage.vue'), props: { title: '活动管理' } },
      { path: 'admin/statistics', component: () => import('../views/SimplePage.vue'), props: { title: '统计分析' } },
      { path: 'admin/audit-logs', component: () => import('../views/SimplePage.vue'), props: { title: '审计日志' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

function roleHome(role) {
  if (role === 'STUDENT') return '/student/dashboard'
  if (role === 'TEACHER') return '/teacher/dashboard'
  if (role === 'ADMIN') return '/admin/dashboard'
  return '/login'
}

router.beforeEach((to, _from, next) => {
  const token = getToken()
  const role = getLoginRole()

  if (to.path === '/login') {
    if (token) return next(roleHome(role))
    return next()
  }

  if (!token) return next('/login')

  if (to.path === '/') return next(roleHome(role))

  const seg = to.path.split('/')[1]
  if ((role === 'STUDENT' && seg !== 'student') ||
      (role === 'TEACHER' && seg !== 'teacher') ||
      (role === 'ADMIN' && seg !== 'admin')) {
    return next(roleHome(role))
  }

  next()
})

export default router
