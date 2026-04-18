import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { userInfo, login, register, logout } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(getToken() || '')
  const userInfo = ref(null)
  const isLoading = ref(false)

  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const nickname = computed(() => userInfo.value?.nickname || username.value)

  // Actions
  /**
   * 用户登录
   */
  async function loginAction(loginData) {
    try {
      isLoading.value = true
      const res = await login(loginData)
      if (res.code === 200 && res.data) {
        token.value = res.data.token
        setToken(res.data.token)
        userInfo.value = res.data
        return { success: true, data: res.data }
      }
      return { success: false, message: res.message || '登录失败' }
    } catch (error) {
      return { success: false, message: error.message || '登录失败' }
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 用户注册
   */
  async function registerAction(registerData) {
    try {
      isLoading.value = true
      const res = await register(registerData)
      if (res.code === 200 && res.data) {
        token.value = res.data.token
        setToken(res.data.token)
        userInfo.value = res.data
        return { success: true, data: res.data }
      }
      return { success: false, message: res.message || '注册失败' }
    } catch (error) {
      return { success: false, message: error.message || '注册失败' }
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 获取用户信息
   */
  async function fetchUserInfo() {
    if (!token.value) return null
    
    try {
      const res = await userInfo()
      if (res.code === 200) {
        userInfo.value = res.data
        return res.data
      }
      return null
    } catch (error) {
      console.error('获取用户信息失败', error)
      return null
    }
  }

  /**
   * 退出登录
   */
  async function logoutAction() {
    try {
      await logout()
    } catch (error) {
      console.error('退出登录失败', error)
    } finally {
      token.value = ''
      userInfo.value = null
      removeToken()
    }
  }

  return {
    // State
    token,
    userInfo,
    isLoading,
    // Getters
    isLoggedIn,
    username,
    nickname,
    // Actions
    loginAction,
    registerAction,
    fetchUserInfo,
    logoutAction
  }
})
