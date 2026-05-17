import { describe, it, expect, beforeEach } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '../stores/auth.js'

describe('auth store', () => {
  beforeEach(() => {
    localStorage.clear()
    setActivePinia(createPinia())
  })

  it('initializes with null token and userInfo', () => {
    const store = useAuthStore()
    expect(store.token).toBe('')
    expect(store.userInfo).toBeNull()
  })

  it('setAuth sets token and userInfo', () => {
    const store = useAuthStore()
    const data = {
      token: 'test-token',
      user: { id: 1, username: 'testuser', nickname: 'Test User', isAdmin: false },
    }
    store.setAuth(data)
    expect(store.token).toBe('test-token')
    expect(store.userInfo).toEqual(data.user)
    expect(localStorage.getItem('token')).toBe('test-token')
  })

  it('clearAuth removes from localStorage and resets state', () => {
    const store = useAuthStore()
    const data = {
      token: 'test-token',
      user: { id: 1, username: 'testuser', nickname: 'Test User', isAdmin: false },
    }
    store.setAuth(data)
    store.clearAuth()
    expect(store.token).toBe('')
    expect(store.userInfo).toBeNull()
    expect(localStorage.getItem('token')).toBeNull()
  })

  it('isAdmin computed property returns true for admin user', () => {
    const store = useAuthStore()
    expect(store.isAdmin).toBe(false)
    store.setAuth({
      token: 'admin-token',
      user: { id: 2, username: 'admin', nickname: 'Admin', isAdmin: true },
    })
    expect(store.isAdmin).toBe(true)
  })
})
