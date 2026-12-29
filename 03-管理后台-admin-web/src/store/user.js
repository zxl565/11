import { defineStore } from 'pinia'
import { loginApi } from '@/api/report'

const TOKEN_KEY = 'rms_token'
const USER_KEY = 'rms_user'
const ROLE_KEY = 'rms_role'
const AVATAR_KEY = 'rms_avatar'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    username: localStorage.getItem(USER_KEY) || '',
    role: localStorage.getItem(ROLE_KEY) || '',
    avatar: localStorage.getItem(AVATAR_KEY) || ''
  }),
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.role === 'ADMIN'
  },
  actions: {
    async login(form) {
      // 调用后端 POST /api/auth/login，返回 { token, username, role }
      const res = await loginApi(form)
      this.token = res.token
      this.username = res.username
      this.role = res.role
      this.avatar = ''
      // 持久化：刷新页面后路由守卫仍能判断登录状态
      localStorage.setItem(TOKEN_KEY, this.token)
      localStorage.setItem(USER_KEY, this.username)
      localStorage.setItem(ROLE_KEY, this.role)
      localStorage.removeItem(AVATAR_KEY)
      return res
    },
    setAvatar(url) {
      // 更新并持久化头像路径（M1 个人中心）
      this.avatar = url || ''
      if (this.avatar) localStorage.setItem(AVATAR_KEY, this.avatar)
      else localStorage.removeItem(AVATAR_KEY)
    },
    logout() {
      this.token = ''
      this.username = ''
      this.role = ''
      this.avatar = ''
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      localStorage.removeItem(ROLE_KEY)
      localStorage.removeItem(AVATAR_KEY)
    }
  }
})
