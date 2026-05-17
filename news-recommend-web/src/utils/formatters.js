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
  
  // Split into lines and filter out table-like data
  const lines = text.split('\n').filter(line => {
    const trimmed = line.trim()
    if (!trimmed) return false
    
    // Filter lines that look like table rows (contain multiple numbers/percentages)
    const numbers = trimmed.match(/\d+\.?\d*/g) || []
    const percentages = trimmed.match(/%/g) || []
    const totalIndicators = numbers.length + percentages.length
    
    // If a line has 3+ numbers/percentages, it's likely table data
    if (totalIndicators >= 3) return false
    
    // Filter lines that are just numbers or dates
    if (/^\d{4}-\d{2}-\d{2}/.test(trimmed)) return false
    if (/^\d+\.?\d*$/.test(trimmed)) return false
    
    return true
  })
  
  text = lines.join(' ').trim()
  
  // Limit to first 120 characters for card display
  if (text.length > 120) {
    text = text.substring(0, 120) + '...'
  }
  
  return text
}
