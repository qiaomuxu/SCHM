import request from './request'

export function getHospitalInfo() {
  return request.get('/hospital')
}

export function updateHospitalInfo(data) {
  return request.put('/hospital', data)
}
