import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../utils/request'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const token = ref(localStorage.getItem('token') || '')
  const menus = ref([])

  // 登录
  async function login(loginForm) {
    const res = await request.post('/api/auth/login', loginForm)
    token.value = res.data.token
    userInfo.value = { ...(res.data.user || {}), token: res.data.token }
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return res
  }

  // 获取当前用户信息
  async function fetchUserInfo() {
    const res = await request.get('/api/user/current')
    userInfo.value = { ...userInfo.value, ...res.data }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return res
  }

  // 获取用户菜单
  async function fetchMenus() {
    const res = await request.get('/api/menu/user')
    menus.value = res.data || []
    return menus.value
  }

  // 更新头像
  function updateAvatar(avatar) {
    if (userInfo.value) {
      userInfo.value.avatar = avatar
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    }
  }

  // 登出
  function logout() {
    token.value = ''
    userInfo.value = null
    menus.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { userInfo, token, menus, login, fetchUserInfo, fetchMenus, updateAvatar, logout }
})
