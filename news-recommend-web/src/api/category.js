import request from '../utils/request'

export function getCategoryList() {
  return request.get('/category/list')
}

export function getCategoryById(id) {
  return request.get(`/category/${id}`)
}
