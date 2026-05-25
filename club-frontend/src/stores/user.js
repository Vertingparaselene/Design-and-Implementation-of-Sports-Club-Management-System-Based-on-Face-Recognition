import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo as getUserInfoApi } from '../api/auth'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userName: (state) => state.userInfo?.realName || state.userInfo?.name || state.userInfo?.username || '用户',
    userRole: (state) => state.userInfo?.role || '',
    isAdmin: (state) => (state.userInfo?.role || '').toUpperCase() === 'ADMIN',
    isCoach: (state) => (state.userInfo?.role || '').toUpperCase() === 'COACH'
  },

  actions: {
    async login(credentials) {
      try {
        const data = await loginApi(credentials)
        this.token = data.token
        this.userInfo = data.user || data.userInfo || data
        localStorage.setItem('token', this.token)
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        return { success: true }
      } catch (error) {
        console.error('登录失败:', error)
        return { success: false, message: error.message }
      }
    },

    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      ElMessage.success('已退出登录')
    },

    async fetchUserInfo() {
      try {
        const data = await getUserInfoApi()
        this.userInfo = data
        localStorage.setItem('userInfo', JSON.stringify(data))
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    }
  }
})
