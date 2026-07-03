import request from './request'

export function getDepartments() {
  return request.get('/departments')
}

export function getDepartment(id) {
  return request.get(`/departments/${id}`)
}

export function createDepartment(data) {
  return request.post('/departments', data)
}

export function updateDepartment(id, data) {
  return request.put(`/departments/${id}`, data)
}

export function deleteDepartment(id) {
  return request.delete(`/departments/${id}`)
}

export function batchDeleteDepartments(ids) {
  return request.delete('/departments/batch', { data: ids })
}
