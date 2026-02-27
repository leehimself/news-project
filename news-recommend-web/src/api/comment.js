import request from '../utils/request'

// 添加评论
export function addComment(data) {
  return request.post('/comment', data)
}

// 删除评论
export function deleteComment(id, userId) {
  return request.delete(`/comment/${id}`, {
    params: { userId }
  })
}

// 获取新闻评论列表
export function getNewsComments(newsId, userId, page = 1, pageSize = 10) {
  return request.get(`/comment/news/${newsId}`, {
    params: { userId, page, pageSize }
  })
}

// 点赞评论
export function likeComment(data) {
  return request.post('/comment/like', data)
}

// 取消点赞
export function unlikeComment(data) {
  return request.post('/comment/unlike', data)
}

// 获取评论数量
export function getCommentCount(newsId) {
  return request.get(`/comment/count/${newsId}`)
}
