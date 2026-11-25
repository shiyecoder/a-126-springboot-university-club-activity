<template>
  <el-container class="layout-container" :class="{ 'student-layout': isStudent }">
    <!-- 侧边栏 -->
    <el-aside v-if="!isStudent" :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo-wrap">
        <img src="@/assets/logo.svg" class="logo-img" v-if="!isCollapse" />
        <span v-if="!isCollapse" class="logo-text">社团活动管理</span>
        <el-icon v-else style="font-size:24px;color:#fff"><HomeFilled /></el-icon>
      </div>
      <el-scrollbar class="aside-scrollbar">
        <el-menu
          :default-active="currentPath"
          :collapse="isCollapse"
          background-color="#001529"
          text-color="#ffffffa6"
          active-text-color="#ffffff"
          router
          :collapse-transition="false"
        >
          <template v-for="menu in filteredMenus" :key="menu.id">
            <!-- 有子菜单 -->
            <el-sub-menu v-if="menu.children && menu.children.length" :index="menu.path || String(menu.id)">
              <template #title>
                <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in filterChildren(menu.children)"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="child.icon || 'Document'" /></el-icon>
                <span>{{ child.menuName }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 无子菜单 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧内容区 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="layout-header">
        <div class="header-inner" :class="{ 'student-header-inner': isStudent }">
          <div class="header-left">
            <el-icon v-if="!isStudent" class="collapse-btn" @click="isCollapse = !isCollapse">
              <Fold v-if="!isCollapse" /><Expand v-else />
            </el-icon>
            <div v-if="isStudent" class="student-brand">
              <img src="@/assets/logo.svg" class="logo-img" />
              <span>广科大社团活动</span>
            </div>
            <el-breadcrumb v-else separator="/">
              <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-if="$route.meta.title && $route.path !== '/dashboard'">{{ $route.meta.title }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <el-menu
            v-if="isStudent"
            mode="horizontal"
            :default-active="currentPath"
            router
            class="student-top-menu"
          >
            <template v-for="item in studentMenuItems" :key="item.key">
              <el-sub-menu v-if="item.children && item.children.length" :index="item.index">
                <template #title>{{ item.label }}</template>
                <el-menu-item v-for="child in item.children" :key="child.id" :index="child.path">
                  {{ displayMenuName(child) }}
                </el-menu-item>
              </el-sub-menu>
              <el-menu-item v-else :index="item.index">
                {{ item.label }}
              </el-menu-item>
            </template>
          </el-menu>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :src="avatarUrl" />
                <span class="username">{{ userStore.userInfo?.name || userStore.userInfo?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <!-- 主内容 -->
      <el-main class="layout-main" :class="{ 'student-main': isStudent }">
        <div class="main-content-wrapper">
          <router-view />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)
const isStudent = computed(() => userStore.userInfo?.roleName === '学生' || userStore.userInfo?.roleCode === 'STUDENT')

const currentPath = computed(() => route.path)

const avatarUrl = computed(() => {
  return userStore.userInfo?.avatar || ''
})

// 隐藏"菜单管理"在菜单列表中（但保留路由可访问）
const filteredMenus = computed(() => {
  return userStore.menus.filter(m => m.menuName !== '菜单管理')
})

function filterChildren(children) {
  // 在子菜单中也隐藏"分配菜单"相关的
  return children.filter(c => c.menuName !== '菜单管理')
}

// 学生端菜单：将只有一个子项的父菜单展平为顶级菜单项
const studentMenuItems = computed(() => {
  return filteredMenus.value.map(menu => {
    const children = filterChildren(menu.children || [])
    if (children.length === 1) {
      // 展平：直接显示子项
      return { key: children[0].id, index: children[0].path, label: displayMenuName(children[0]), children: null }
    }
    if (children.length === 0) {
      return { key: menu.id, index: menu.path, label: displayMenuName(menu), children: null }
    }
    return { key: menu.id, index: menu.path || String(menu.id), label: displayMenuName(menu), children }
  })
})

function displayMenuName(menu) {
  if (!isStudent.value) {
    return menu.menuName
  }
  const aliasMap = {
    '首页概览': '首页',
    '系统首页': '首页',
    '社团管理': '社团活动',
    '活动管理': '活动广场',
    '签到管理': '签到服务',
    '公告管理': '公告中心',
    '公告列表': '校园公告',
    '社团列表': '社团广场'
  }
  return aliasMap[menu.menuName] || menu.menuName.replace('管理', '').replace('列表', '')
}

function handleCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}

onMounted(async () => {
  if (userStore.token) {
    try {
      await userStore.fetchMenus()
      await userStore.fetchUserInfo()
    } catch (e) {
      console.error(e)
    }
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.layout-aside {
  background: #001529;
  overflow: hidden;
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
}
.aside-scrollbar {
  height: calc(100vh - 64px);
}
.logo-wrap {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.logo-img {
  width: 32px;
  height: 32px;
}
.logo-text {
  font-size: 16px;
  font-weight: bold;
  color: #fff;
  white-space: nowrap;
}
.layout-header {
  background: #fff;
  box-shadow: 0 1px 10px rgba(0, 0, 0, 0.05);
  padding: 0;
  height: 64px;
}
.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 100%;
  padding: 0 24px;
  box-sizing: border-box;
}
.student-header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.student-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 700;
  color: #1d4ed8;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}
.collapse-btn:hover {
  color: var(--primary-color);
}
.header-right {
  display: flex;
  align-items: center;
}
.student-top-menu {
  flex: 1;
  justify-content: center;
  border-bottom: none;
  margin: 0 24px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.username {
  font-size: 14px;
  color: #303133;
}
.layout-main {
  background: var(--bg-color);
  padding: 24px;
  overflow-y: auto;
}
.student-main {
  background: #f5f7fa; /* 统一浅色背景 */
}
.student-main .main-content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
}

.student-layout .layout-header {
  position: sticky;
  top: 0;
  z-index: 10;
}

/* 菜单样式 */
.el-menu {
  border-right: none;
}
.student-layout .el-menu--horizontal {
  border-bottom: none;
}
.student-layout .el-menu--horizontal > .el-menu-item {
  height: 64px;
  line-height: 64px;
  font-size: 15px;
  font-weight: 500;
  padding: 0 24px;
  color: #4b5563;
}
.student-layout .el-menu--horizontal > .el-menu-item.is-active {
  color: #1d4ed8 !important;
  background-color: transparent !important;
  border-bottom: 3px solid #1d4ed8;
}
.student-layout .el-menu--horizontal > .el-menu-item:not(.is-active):hover {
  color: #1d4ed8 !important;
  background-color: #f3f4f6 !important;
}

@media (max-width: 980px) {
  .student-top-menu {
    display: none;
  }
}
</style>
