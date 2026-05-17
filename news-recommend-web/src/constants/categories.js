export const CATEGORIES = {
  '科技': { tag: 'primary', icon: 'Monitor' },
  '财经': { tag: 'warning', icon: 'Money' },
  '体育': { tag: 'success', icon: 'Football' },
  '娱乐': { tag: 'danger', icon: 'Film' },
  '国际': { tag: 'info', icon: 'Promotion' }
}

export const getDefaultCover = (id) => `https://picsum.photos/800/400?random=${id || 1}`
