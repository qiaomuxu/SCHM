import request from './request'

export function getAllAppointments(status, date) {
  return request.get('/appointments', { params: { status, date } })
}

export function getAppointmentsByStatus(status) {
  return request.get(`/appointments/status/${status}`)
}

export function getAppointmentsByDepartment(departmentId) {
  return request.get(`/appointments/department/${departmentId}`)
}

export function getAppointmentsByDate(date) {
  return request.get(`/appointments/date/${date}`)
}

export function getRecentAppointments() {
  return request.get('/appointments/recent')
}

export function getAppointmentById(id) {
  return request.get(`/appointments/${id}`)
}

export function confirmAppointment(id) {
  return request.put(`/appointments/${id}/confirm`)
}

export function rejectAppointment(id) {
  return request.put(`/appointments/${id}/reject`)
}

export function treatAppointment(id) {
  return request.put(`/appointments/${id}/treat`)
}

export function cancelAppointment(id) {
  return request.put(`/appointments/${id}/cancel`)
}

export function createAppointmentRecord(id, data) {
  return request.post(`/appointments/${id}/record`, data)
}
