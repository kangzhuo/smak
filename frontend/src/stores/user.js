import { defineStore } from 'pinia'
import * as authApi from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({ token: uni.getStorageSync('token') || '', user: null }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token)
  },
  actions: {
    async login(payload) {
      const data = await authApi.login(payload)
      this.token = data.token
      this.user = data.user
      uni.setStorageSync('token', data.token)
    },
    async register(payload) {
      const data = await authApi.register(payload)
      this.token = data.token
      this.user = data.user
      uni.setStorageSync('token', data.token)
    },
    clear() {
      this.token = ''
      this.user = null
      uni.removeStorageSync('token')
    }
  }
})
