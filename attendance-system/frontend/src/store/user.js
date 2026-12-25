import { defineStore } from 'pinia'

// 登录状态：token、用户信息、角色
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: Number(localStorage.getItem('userId') || 0),
    realName: localStorage.getItem('realName') || '',
    role: localStorage.getItem('role') || ''
  }),
  getters: {
    isLogin: (state) => !!state.token,
    canApprove: (state) => ['supervisor', 'hr'].includes(state.role),
    canManage: (state) => ['hr', 'admin'].includes(state.role)
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.userId = data.userId
      this.realName = data.realName
      this.role = data.role
      localStorage.setItem('token', data.token)
      localStorage.setItem('userId', data.userId)
      localStorage.setItem('realName', data.realName)
      localStorage.setItem('role', data.role)
    },
    logout() {
      this.$reset()
      localStorage.clear()
    }
  }
})
