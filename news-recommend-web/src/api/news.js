import request from '../utils/request'

export function getNewsList() {
  return request.get('/news/list')
}

export function getNewsById(id) {
  return request.get(`/news/${id}`)
}

export function getHotNews(limit = 10) {
  return request.get('/news/hot', { params: { limit } })
}

export function getRecommendNews(userId, limit = 10) {
  return request.get('/news/recommend', { params: { userId, limit } })
}

export function getItemBasedRecommend(userId, limit = 6) {
  return request.get('/news/recommend/item-based', { params: { userId, limit } })
}

export function searchNews(keyword) {
  return request.get('/news/search', { params: { keyword } })
}

export function getNewsByCategory(categoryId) {
  return request.get(`/news/category/${categoryId}`)
}

export function likeNews(id) {
  return request.post(`/news/${id}/like`)
}

export function collectNews(id) {
  return request.post(`/news/${id}/collect`)
}

export function shareNews(id) {
  return request.post(`/news/${id}/share`)
}

export function createNews(data) {
  return request.post('/news', data)
}
