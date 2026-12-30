import { defineStore } from 'pinia'
import { login as apiLogin, getMe } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    username: localStorage.getItem('username') || '',
    nickname: localStorage.getItem('nickname') || '',
    roles: [],
    permissions: []
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    hasPermission: (state) => (perm) => state.permissions.includes(perm)
  },
  actions: {
    async login(loginForm) {
      const res = await apiLogin(loginForm)
      this.token = res.data.token
      this.username = res.data.username
      this.nickname = res.data.nickname
      this.roles = res.data.roles || []
      this.permissions = res.data.permissions || []
      localStorage.setItem('token', this.token)
      localStorage.setItem('username', this.username)
      localStorage.setItem('nickname', this.nickname || '')
      return res
    },
    async fetchMe() {
      const res = await getMe()
      this.roles = res.data.roles || []
      this.permissions = res.data.permissions || []
      return res
    },
    logout() {
      this.token = ''
      this.username = ''
      this.nickname = ''
      this.roles = []
      this.permissions = []
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('nickname')
    }
  }
})
