export function formatCount(num) {
  if (!num) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

export function formatScore(score) {
  if (!score) return '0'
  if (score >= 1000) {
    return (score / 1000).toFixed(1) + 'k'
  }
  return Math.round(score).toString()
}

export function formatDate(date) {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

export function getCategoryTagType(name) {
  const types = { '科技': 'primary', '财经': 'warning', '体育': 'success', '娱乐': 'danger', '国际': 'info' }
  return types[name] || ''
}

export function getAvatarUrl(avatar) {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `${import.meta.env.VITE_UPLOADS_BASE_URL || ''}${avatar}`
}

export function stripHtml(html) {
  if (!html) return ''
  let text = html.replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim()
  // Remove lines that look like table data (contain multiple numbers/percentages)
  const lines = text.split('\n').filter(line => {
    const numCount = (line.match(/\d+\.?\d*/g) || []).length
    const pctCount = (line.match(/%/g) || []).length
    return numCount + pctCount < 3 // Filter out table-like lines
  })
  text = lines.join(' ').trim()
  // Limit to first 150 characters
  if (text.length > 150) {
    text = text.substring(0, 150) + '...'
  }
  return text
}
