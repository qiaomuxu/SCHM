import request from './request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function getUserInfo() {
  return request.get('/auth/userinfo')
}

export function updatePassword(data) {
  return request.put('/auth/password', data)
}

export function updateUserInfo(data) {
  return request.put('/auth/userinfo', data)
}
