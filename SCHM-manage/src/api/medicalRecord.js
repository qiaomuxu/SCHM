import request from './request'

export function getRecordByAppointment(appointmentId) {
  return request.get(`/medical-records/appointment/${appointmentId}`)
}

export function getRecordById(id) {
  return request.get(`/medical-records/${id}`)
}

export function createRecord(data) {
  return request.post('/medical-records', data)
}
