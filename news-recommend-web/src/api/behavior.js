import request from '../utils/request'

export function recordBehavior(userId, newsId, behaviorType, duration = 0) {
  return request.post('/behavior/record', null, {
    params: { userId, newsId, behaviorType, duration }
  })
}

export function getUserBehaviors(userId) {
  return request.get(`/behavior/user/${userId}`)
}
