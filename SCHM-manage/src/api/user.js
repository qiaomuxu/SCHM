import request from './request'

export function getAllUsers() {
  return request.get('/users/all')
}

export function updateUserStatus(id, status) {
  return request.put(`/users/${id}/status`, { status })
}
