import request from '../utils/request'

export function login(data) {
  return request.post('/user/login', data)
}

export function register(data) {
  return request.post('/user/register', data)
}

export function getUserInfo(id) {
  return request.get(`/user/${id}`)
}

export function updateUserInfo(data) {
  return request.put('/user', data)
}

export function updatePassword(data) {
  return request.put('/user/password', data)
}

export function updateUsername(data) {
  return request.put('/user/username', data)
}

export function uploadAvatar(formData) {
  return request.post('/user/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
