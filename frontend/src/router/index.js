import { createRouter, createWebHistory } from 'vue-router'

// 角色常量
const ADMIN = 'ADMIN'
const TEACHER = 'TEACHER'
const LEADER = 'CLUB_LEADER'
const STUDENT = 'STUDENT'
const ALL = [ADMIN, TEACHER, LEADER, STUDENT]

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '首页概览', roles: ALL }
      },
      // 系统管理 —— 仅管理员
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/system/UserManage.vue'),
        meta: { title: '用户管理', roles: [ADMIN] }
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: () => import('@/views/system/RoleManage.vue'),
        meta: { title: '角色管理', roles: [ADMIN] }
      },
      {
        path: 'menu',
        name: 'MenuManage',
        component: () => import('@/views/system/MenuManage.vue'),
        meta: { title: '菜单管理', roles: [ADMIN] }
      },
      {
        path: 'log',
        name: 'LogManage',
        component: () => import('@/views/system/LogManage.vue'),
        meta: { title: '操作日志', roles: [ADMIN] }
      },
      {
        path: 'student',
        name: 'StudentManage',
        component: () => import('@/views/system/StudentManage.vue'),
        meta: { title: '学生管理', roles: [ADMIN, TEACHER] }
      },
      // 社团管理 —— 管理员、老师、社团负责人
      {
        path: 'club',
        name: 'ClubManage',
        component: () => import('@/views/club/ClubManage.vue'),
        meta: { title: '社团管理', roles: [ADMIN, TEACHER, LEADER, STUDENT] }
      },
      {
        path: 'club-member',
        name: 'ClubMemberManage',
        component: () => import('@/views/club/ClubMemberManage.vue'),
        meta: { title: '社团成员管理', roles: [ADMIN, TEACHER, LEADER] }
      },
      // 活动管理
      {
        path: 'activity-type',
        name: 'ActivityTypeManage',
        component: () => import('@/views/activity/ActivityTypeManage.vue'),
        meta: { title: '活动类型管理', roles: [ADMIN, TEACHER] }
      },
      {
        path: 'activity',
        name: 'ActivityManage',
        component: () => import('@/views/activity/ActivityManage.vue'),
        meta: { title: '活动管理', roles: [ADMIN, TEACHER] }
      },
      {
        path: 'activity-apply',
        name: 'ActivityApply',
        component: () => import('@/views/activity/ActivityApply.vue'),
        meta: { title: '活动申请', roles: [ADMIN, TEACHER, LEADER] }
      },
      {
        path: 'activity-approve',
        name: 'ActivityApprove',
        component: () => import('@/views/activity/ActivityApprove.vue'),
        meta: { title: '活动审批', roles: [ADMIN, TEACHER] }
      },
      {
        path: 'activity-available',
        name: 'ActivityAvailable',
        component: () => import('@/views/activity/ActivityAvailable.vue'),
        meta: { title: '可报名活动', roles: [ADMIN, STUDENT] }
      },
      {
        path: 'my-activities',
        name: 'MyActivities',
        component: () => import('@/views/activity/MyActivities.vue'),
        meta: { title: '我的报名', roles: [ADMIN, STUDENT] }
      },
      {
        path: 'registration',
        name: 'RegistrationManage',
        component: () => import('@/views/activity/RegistrationManage.vue'),
        meta: { title: '报名管理', roles: [ADMIN, TEACHER, LEADER] }
      },
      // 签到
      {
        path: 'checkin',
        name: 'CheckinManage',
        component: () => import('@/views/checkin/CheckinManage.vue'),
        meta: { title: '签到管理', roles: [ADMIN, TEACHER, LEADER] }
      },
      {
        path: 'my-checkin',
        name: 'MyCheckin',
        component: () => import('@/views/checkin/MyCheckin.vue'),
        meta: { title: '我的签到', roles: [ADMIN, STUDENT] }
      },
      // 公告
      {
        path: 'announcement',
        name: 'AnnouncementManage',
        component: () => import('@/views/announcement/AnnouncementManage.vue'),
        meta: { title: '公告管理', roles: [ADMIN, TEACHER] }
      },
      {
        path: 'announcement-list',
        name: 'AnnouncementList',
        component: () => import('@/views/announcement/AnnouncementList.vue'),
        meta: { title: '公告列表', roles: ALL }
      },
      // 数据分析
      {
        path: 'data-analysis',
        name: 'DataAnalysis',
        component: () => import('@/views/analysis/DataAnalysis.vue'),
        meta: { title: '数据分析', roles: [ADMIN, TEACHER] }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { title: '个人中心', roles: ALL }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：登录检查 + 角色权限检查
router.beforeEach((to, from, next) => {
  document.title = (to.meta.title || '广科大社团活动管理系统') + ' - 广科大社团活动管理系统'
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  // 角色权限检查
  const roles = to.meta.roles
  if (roles && roles.length > 0) {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    // 兼容旧数据：优先 roleCode，降级用 roleName 映射
    let userRole = userInfo.roleCode || ''
    if (!userRole && userInfo.roleName) {
      const nameToCode = { '系统管理员': 'ADMIN', '社团管理中心老师': 'TEACHER', '社团负责人': 'CLUB_LEADER', '学生': 'STUDENT' }
      userRole = nameToCode[userInfo.roleName] || ''
    }
    if (userRole && !roles.includes(userRole)) {
      // 无权限且目标不是首页，才跳首页（避免死循环）
      if (to.path !== '/dashboard') {
        next('/dashboard')
        return
      }
    }
  }
  next()
})

export default router
