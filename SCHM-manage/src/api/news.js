import request from './request'

export function getAllNews() {
  return request.get('/news/admin/all')
}

export function getNewsById(id) {
  return request.get(`/news/${id}`)
}

export function createNews(data) {
  return request.post('/news', data)
}

export function updateNews(id, data) {
  return request.put(`/news/${id}`, data)
}

export function publishNews(id) {
  return request.put(`/news/${id}/publish`)
}

export function unpublishNews(id) {
  return request.put(`/news/${id}/unpublish`)
}

export function deleteNews(id) {
  return request.delete(`/news/${id}`)
}

export function batchDeleteNews(ids) {
  return request.delete('/news/batch', { data: ids })
}

export function searchNews(keyword) {
  return request.get('/news/search', { params: { keyword } })
}
