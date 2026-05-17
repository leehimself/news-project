import request from '../utils/request'

export function getAdminNewsList(params) {
  return request.get('/admin/news', { params })
}

export function createNews(data) {
  return request.post('/admin/news', data)
}

export function deleteAdminNews(id) {
  return request.delete(`/admin/news/${id}`)
}

export function batchDeleteNews(ids) {
  return request.delete('/admin/news/batch', { data: { ids } })
}

export function updateAdminNews(id, data) {
  return request.put(`/admin/news/${id}`, data)
}

export function updateNewsMetrics(id, data) {
  return request.put(`/admin/news/${id}/metrics`, data)
}

export function getAdminUserList(params) {
  return request.get('/admin/users', { params })
}

export function deleteAdminUser(id) {
  return request.delete(`/admin/users/${id}`)
}

export function batchDeleteUsers(ids) {
  return request.delete('/admin/users/batch', { data: { ids } })
}

export function getUserComments(userId, params) {
  return request.get(`/admin/users/${userId}/comments`, { params })
}

export function deleteUserComment(commentId) {
  return request.delete(`/admin/comments/${commentId}`)
}

export function batchDeleteComments(ids) {
  return request.delete('/admin/comments/batch', { data: { ids } })
}

export function getAdminOperationLogs(params) {
  return request.get('/admin/logs', { params })
}
