import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth.js'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '仪表盘', icon: 'DataAnalysis' } },
      { path: 'department', name: 'Department', component: () => import('@/views/Department.vue'), meta: { title: '科室管理', icon: 'OfficeBuilding' } },
      { path: 'doctor', name: 'Doctor', component: () => import('@/views/Doctor.vue'), meta: { title: '医生管理', icon: 'UserFilled' } },
      { path: 'schedule', name: 'Schedule', component: () => import('@/views/Schedule.vue'), meta: { title: '排班管理', icon: 'Calendar' } },
      { path: 'appointment', name: 'Appointment', component: () => import('@/views/Appointment.vue'), meta: { title: '预约管理', icon: 'List' } },
      { path: 'medical-record', name: 'MedicalRecord', component: () => import('@/views/MedicalRecord.vue'), meta: { title: '病历管理', icon: 'Document' } },
      { path: 'news', name: 'News', component: () => import('@/views/News.vue'), meta: { title: '资讯管理', icon: 'Reading' } },
      { path: 'user', name: 'User', component: () => import('@/views/User.vue'), meta: { title: '用户管理', icon: 'User' } },
      { path: 'feedback', name: 'Feedback', component: () => import('@/views/Feedback.vue'), meta: { title: '反馈管理', icon: 'ChatDotSquare' } },
      { path: 'hospital', name: 'HospitalInfo', component: () => import('@/views/HospitalInfo.vue'), meta: { title: '医院设置', icon: 'Setting' } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/Profile.vue'), meta: { title: '个人中心', icon: 'Avatar', hidden: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  if (to.path !== '/login' && !authStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && authStore.isLoggedIn) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
