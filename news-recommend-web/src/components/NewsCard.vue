<template>
  <div class="news-card" @click="$emit('click')">
    <div class="card-image-wrapper">
      <img :src="news.coverImage || getDefaultCover(news.id)" class="cover" loading="lazy" />
      <div class="image-overlay"></div>
      <div class="card-badges">
        <span class="badge-category" :class="'cat-' + getCategoryClass(news.categoryName)">
          {{ news.categoryName }}
        </span>
        <span v-if="news.sourceUrl" class="badge-rss">RSS</span>
      </div>
    </div>
    <div class="content">
      <h3 class="title">{{ news.title }}</h3>
      <p class="summary">{{ stripHtml(news.summary) }}</p>
      <div class="meta">
        <span class="meta-item">
          <el-icon :size="13"><User /></el-icon>
          {{ news.authorName || '匿名' }}
        </span>
        <span class="meta-item">
          <el-icon :size="13"><View /></el-icon>
          {{ formatCount(news.viewCount) }}
        </span>
        <span class="meta-item hot">
          <el-icon :size="13"><TrendCharts /></el-icon>
          {{ formatScore(news.hotScore) }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { User, View, TrendCharts } from '@element-plus/icons-vue'
import { formatCount, formatScore, stripHtml } from '../utils/formatters'
import { getDefaultCover } from '../constants/categories'

defineProps({
  news: { type: Object, required: true }
})

defineEmits(['click'])

const getCategoryClass = (name) => {
  const map = { '科技': 'tech', '财经': 'finance', '体育': 'sports', '娱乐': 'entertainment', '国际': 'world' }
  return map[name] || 'default'
}
</script>

<style scoped>
.news-card {
  cursor: pointer;
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  transition: transform var(--transition-base), box-shadow var(--transition-base);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.news-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-xl);
}

.card-image-wrapper {
  position: relative;
  overflow: hidden;
  aspect-ratio: 16 / 10;
}

.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.news-card:hover .cover {
  transform: scale(1.05);
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(28, 25, 23, 0.4) 0%, transparent 50%);
  opacity: 0;
  transition: opacity var(--transition-base);
}

.news-card:hover .image-overlay {
  opacity: 1;
}

.card-badges {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  gap: 6px;
  z-index: 2;
}

.badge-category {
  padding: 4px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
  font-weight: 600;
  backdrop-filter: blur(8px);
}

.badge-category.cat-tech { background: rgba(14, 165, 233, 0.9); color: white; }
.badge-category.cat-finance { background: rgba(245, 158, 11, 0.9); color: white; }
.badge-category.cat-sports { background: rgba(16, 185, 129, 0.9); color: white; }
.badge-category.cat-entertainment { background: rgba(236, 72, 153, 0.9); color: white; }
.badge-category.cat-world { background: rgba(99, 102, 241, 0.9); color: white; }
.badge-category.cat-default { background: rgba(120, 113, 108, 0.9); color: white; }

.badge-rss {
  padding: 4px 10px;
  border-radius: var(--radius-full);
  font-size: 11px;
  font-weight: 600;
  background: rgba(194, 65, 12, 0.9);
  color: white;
  backdrop-filter: blur(8px);
}

.content {
  padding: var(--space-md);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.5;
  margin-bottom: var(--space-sm);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color var(--transition-fast);
}

.news-card:hover .title {
  color: var(--accent-primary);
}

.summary {
  font-size: 13px;
  color: var(--text-muted);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: var(--space-md);
  flex: 1;
}

.meta {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  font-size: 12px;
  color: var(--text-muted);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--border-light);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-item.hot {
  color: var(--accent-primary);
  font-weight: 600;
}
</style>