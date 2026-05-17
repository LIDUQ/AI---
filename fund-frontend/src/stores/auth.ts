import { defineStore } from 'pinia'
import { ref, computed, watchEffect } from 'vue'
import { login as loginApi, type AuthResponse } from '../api/modules/account'

const TOKEN_KEY = 'FUND_AUTH_TOKEN'
const DARK_KEY = 'FUND_DARK_MODE'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
  const user = ref<AuthResponse | null>(null)
  const isDarkMode = ref<boolean>(localStorage.getItem(DARK_KEY) === '1')

  const isAuthenticated = computed(() => !!token.value)

  function setToken(newToken: string | null) {
    token.value = newToken
    if (newToken) {
      localStorage.setItem(TOKEN_KEY, newToken)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }
  }

  async function login(username: string, password: string) {
    const data = await loginApi({ username, password })
    setToken(data.token)
    user.value = data
  }

  function mockLogin() {
    const mock: AuthResponse = {
      userId: 0,
      username: 'mock',
      displayName: '模拟用户',
      token: 'mock-token',
    }
    user.value = mock
    setToken(mock.token)
  }

  function logout() {
    user.value = null
    setToken(null)
  }

  function setDarkMode(enabled: boolean) {
    isDarkMode.value = enabled
    localStorage.setItem(DARK_KEY, enabled ? '1' : '0')
  }

  watchEffect(() => {
    if (isDarkMode.value) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  })

  return {
    token,
    user,
    isDarkMode,
    isAuthenticated,
    setToken,
    login,
    mockLogin,
    logout,
    setDarkMode,
  }
})
