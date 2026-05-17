<template>
  <div class="news-card" @click="$emit('click')">
    <div class="card-image-wrapper grain-filter">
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
  overflow: hidden;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-editorial);
  box-shadow: var(--shadow-sm);
  transition: transform 0.5s cubic-bezier(0.23, 1, 0.32, 1), box-shadow 0.5s ease, background var(--transition-base);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.news-card:hover {
  background: var(--bg-secondary);
  transform: translateY(-8px) scale(1.01);
  box-shadow: 0 25px 50px -12px rgba(45, 58, 49, 0.12);
}

.card-image-wrapper {
  position: relative;
  overflow: hidden;
  aspect-ratio: 16 / 10;
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
}

.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  will-change: transform;
  transition: transform 0.7s cubic-bezier(0.23, 1, 0.32, 1);
}

.news-card:hover .cover {
  transform: scale(1.08);
}

.image-overlay { display: none; }

.card-badges {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  gap: 6px;
  z-index: 2;
}

.badge-category {
  padding: 2px 10px;
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  background: var(--bg-primary);
  border: 1px solid var(--border-medium);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
}

.badge-category.cat-tech { border-color: var(--cat-tech); color: var(--cat-tech); }
.badge-category.cat-finance { border-color: var(--cat-finance); color: var(--cat-finance); }
.badge-category.cat-sports { border-color: var(--cat-sports); color: var(--cat-sports); }
.badge-category.cat-entertainment { border-color: var(--cat-entertainment); color: var(--cat-entertainment); }
.badge-category.cat-world { border-color: var(--cat-world); color: var(--cat-world); }
.badge-category.cat-default { border-color: var(--text-muted); color: var(--text-muted); }

.badge-rss {
  padding: 2px 10px;
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  background: var(--bg-primary);
  border: 1px solid var(--accent-terracotta);
  border-radius: var(--radius-sm);
  color: var(--accent-terracotta);
}

.content {
  padding: var(--space-lg);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.title {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.4;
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
  color: var(--text-secondary);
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

@media (prefers-reduced-motion) {
  .cover { transition: none !important; }
}
</style>