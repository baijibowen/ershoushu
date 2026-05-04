import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi, type UserInfo } from '@/api'

export const useUserStore = defineStore('user', () => {
  const user = ref<UserInfo | null>(null)
  const token = ref<string>(sessionStorage.getItem('token') || '')

  async function fetchUser() {
    if (!token.value) return
    try {
      const res = await authApi.getMe()
      user.value = res.data
      sessionStorage.setItem('user', JSON.stringify(res.data))
    } catch {
      logout()
    }
  }

  function setUser(userInfo: UserInfo, tokenStr: string) {
    user.value = userInfo
    token.value = tokenStr
    sessionStorage.setItem('token', tokenStr)
    sessionStorage.setItem('user', JSON.stringify(userInfo))
  }

  function logout() {
    user.value = null
    token.value = ''
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('user')
  }

  function isAdmin() {
    return user.value?.role === 'ROLE_ADMIN'
  }

  function initFromStorage() {
    const savedUser = sessionStorage.getItem('user')
    if (savedUser && token.value) {
      try {
        user.value = JSON.parse(savedUser)
      } catch {
        logout()
      }
    }
  }

  initFromStorage()

  return { user, token, fetchUser, setUser, logout, isAdmin }
})
