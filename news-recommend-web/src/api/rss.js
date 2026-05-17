import request from '../utils/request'

export function triggerRssFetch() {
  return request.post('/rss/trigger')
}
