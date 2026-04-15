import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const KEY = 'heima_dianping_token'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(KEY) || '')
  const profile = ref(null)
  const isLogin = computed(() => !!token.value)

  function setAuth(newToken, user) {
    token.value = newToken || ''
    profile.value = user || null
    if (newToken) localStorage.setItem(KEY, newToken)
    else localStorage.removeItem(KEY)
  }

  function logout() {
    setAuth('', null)
  }

  return { token, profile, isLogin, setAuth, logout }
})
