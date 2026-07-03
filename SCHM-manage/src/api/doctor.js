import request from './request'

export function getDoctors() {
  return request.get('/doctors')
}

export function getDoctor(id) {
  return request.get(`/doctors/${id}`)
}

export function getDoctorsByDepartment(departmentId) {
  return request.get(`/doctors/department/${departmentId}`)
}

export function createDoctor(data) {
  return request.post('/doctors', data)
}

export function updateDoctor(id, data) {
  return request.put(`/doctors/${id}`, data)
}

export function deleteDoctor(id) {
  return request.delete(`/doctors/${id}`)
}

export function batchDeleteDoctors(ids) {
  return request.delete('/doctors/batch', { data: ids })
}

export function enableDoctor(id) {
  return request.put(`/doctors/${id}/enable`)
}

export function disableDoctor(id) {
  return request.put(`/doctors/${id}/disable`)
}
