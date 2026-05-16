import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(localStorage.getItem('userId') || '')
  const username = ref(localStorage.getItem('username') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.isAdmin === true)
  const avatar = computed(() => userInfo.value?.avatar || '')

  function setAuth(data) {
    token.value = data.token
    userId.value = String(data.user.id)
    username.value = data.user.username
    nickname.value = data.user.nickname || ''
    userInfo.value = data.user

    localStorage.setItem('token', data.token)
    localStorage.setItem('userId', String(data.user.id))
    localStorage.setItem('username', data.user.username)
    localStorage.setItem('nickname', data.user.nickname || '')
    localStorage.setItem('userInfo', JSON.stringify(data.user))
  }

  function updateUserInfo(info) {
    nickname.value = info.nickname || nickname.value
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('nickname', nickname.value)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  function clearAuth() {
    token.value = ''
    userId.value = ''
    username.value = ''
    nickname.value = ''
    userInfo.value = null

    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('nickname')
    localStorage.removeItem('userInfo')
  }

  function getAuthHeaders() {
    if (token.value) {
      return { Authorization: 'Bearer ' + token.value }
    }
    return {}
  }

  return {
    token, userId, username, nickname, userInfo,
    isLoggedIn, isAdmin, avatar,
    setAuth, updateUserInfo, clearAuth, getAuthHeaders
  }
})
