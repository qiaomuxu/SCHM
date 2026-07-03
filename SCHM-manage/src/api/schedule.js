import request from './request'

export function getAllSchedules(doctorId, date) {
  return request.get('/schedules/all', { params: { doctorId, date } })
}

export function getSchedulesByDate(date) {
  return request.get(`/schedules/date/${date}`)
}

export function getSchedulesByDoctorAndDate(doctorId, date) {
  return request.get(`/schedules/doctor/${doctorId}`, { params: { date } })
}

export function getSchedulesByDoctorAndDateRange(doctorId, startDate, endDate) {
  return request.get(`/schedules/doctor/${doctorId}/range`, { params: { startDate, endDate } })
}

export function createSchedule(data) {
  return request.post('/schedules', data)
}

export function batchCreateSchedules(data) {
  return request.post('/schedules/batch', data)
}

export function updateSchedule(id, data) {
  return request.put(`/schedules/${id}`, data)
}

export function deleteSchedule(id) {
  return request.delete(`/schedules/${id}`)
}

export function batchDeleteSchedules(ids) {
  return request.delete('/schedules/batch', { data: ids })
}

export function clearSchedule(doctorId, date) {
  return request.delete(`/schedules/doctor/${doctorId}/date/${date}`)
}
