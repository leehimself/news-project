import request from '../utils/request'

// 添加收藏
export function addFavorite(data) {
  return request.post('/favorite', data)
}

// 取消收藏
export function removeFavorite(params) {
  return request.delete('/favorite', { params })
}

// 检查是否已收藏
export function checkFavorite(params) {
  return request.get('/favorite/check', { params })
}

// 获取用户收藏列表
export function getUserFavorites(userId, page = 1, pageSize = 10) {
  return request.get(`/favorite/user/${userId}`, {
    params: { page, pageSize }
  })
}

// 获取用户收藏数量
export function getFavoriteCount(userId) {
  return request.get(`/favorite/count/${userId}`)
}
