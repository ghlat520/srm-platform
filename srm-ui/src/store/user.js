import { defineStore } from 'pinia'
import { login as apiLogin, logout as apiLogout } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'

const USER_INFO_KEY = 'srm_user_info'

function saveUserData(userInfo, permissions, roles) {
  localStorage.setItem(USER_INFO_KEY, JSON.stringify({ userInfo, permissions, roles }))
}

function loadUserData() {
  try {
    const raw = localStorage.getItem(USER_INFO_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

function clearUserData() {
  localStorage.removeItem(USER_INFO_KEY)
}

export const useUserStore = defineStore('user', {
  state: () => {
    const saved = loadUserData()
    return {
      token: getToken() || '',
      userInfo: saved?.userInfo || null,
      permissions: saved?.permissions || [],
      roles: saved?.roles || []
    }
  },

  getters: {
    isLoggedIn: (state) => !!state.token,
    hasPermission: (state) => (perm) => {
      if (state.roles.some(r => r.toLowerCase() === 'admin')) return true
      return state.permissions.includes(perm)
    }
  },

  actions: {
    async login(credentials) {
      const res = await apiLogin(credentials)
      this.token = res.data.token
      setToken(res.data.token)
      if (res.data.userInfo) {
        this.userInfo = res.data.userInfo
        this.permissions = res.data.permissions || []
        this.roles = res.data.userInfo.roles || []
        saveUserData(this.userInfo, this.permissions, this.roles)
      }
      return res
    },

    async fetchProfile() {
      // User info restored from localStorage or login response
      if (this.userInfo) return this.userInfo
      return null
    },

    async logout() {
      try {
        await apiLogout()
      } finally {
        this.token = ''
        this.userInfo = null
        this.permissions = []
        this.roles = []
        removeToken()
        clearUserData()
      }
    },

    resetState() {
      this.token = ''
      this.userInfo = null
      this.permissions = []
      this.roles = []
      removeToken()
      clearUserData()
    }
  }
})
