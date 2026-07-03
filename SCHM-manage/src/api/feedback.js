import request from './request'

export function getAllFeedback() {
  return request.get('/feedback/admin/all')
}

export function processFeedback(id) {
  return request.put(`/feedback/${id}/process`)
}
