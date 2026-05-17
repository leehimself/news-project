<template>
  <div class="hot-ranking">
    <div class="ranking-header">
      <div class="header-left">
        <span class="gold-line"></span>
        <span class="title">热门榜单</span>
        <span class="live-badge">实时</span>
      </div>
      <button class="refresh-btn" @click="$emit('refresh')">
        <el-icon><Refresh /></el-icon>
        刷新
      </button>
    </div>
    
    <div class="ranking-list" v-if="topFiveNews.length > 0">
      <div 
        v-for="(news, index) in topFiveNews" 
        :key="news.id" 
        class="ranking-item"
        :class="{ 'top-three': index < 3 }"
        @click="handleClick(news)"
      >
        <div class="rank-badge" :class="getRankClass(index)">
          <span class="rank-number">{{ index + 1 }}</span>
          <el-icon v-if="index < 3" class="crown-icon"><Medal /></el-icon>
        </div>
        
        <div class="news-info">
          <div class="news-title">{{ news.title }}</div>
          <div class="news-meta">
            <span class="meta-item">
              <el-icon><View /></el-icon>
              {{ formatNumber(news.viewCount) }}
            </span>
            <span class="meta-item hot-score">
              <el-icon><TrendCharts /></el-icon>
              {{ formatScore(news.hotScore) }}
            </span>
          </div>
        </div>
        
        <div class="trend-indicator" v-if="index < 3">
          <el-icon class="trend-up"><CaretTop /></el-icon>
        </div>
      </div>
    </div>
    
    <div v-else class="empty-state">
      <el-empty description="暂无热门新闻" />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { TrendCharts, Refresh, View, CaretTop, Medal } from '@element-plus/icons-vue'

const props = defineProps({
  newsList: { type: Array, default: () => [] }
})

const emit = defineEmits(['click', 'refresh'])

const topFiveNews = computed(() => props.newsList.slice(0, 5))

const getRankClass = (index) => {
  if (index === 0) return 'rank-first'
  if (index === 1) return 'rank-second'
  if (index === 2) return 'rank-third'
  return ''
}

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num.toString()
}

const formatScore = (score) => {
  if (!score) return '0'
  if (score >= 1000) return (score / 1000).toFixed(1) + 'k'
  return Math.round(score).toString()
}

const handleClick = (news) => { emit('click', news.id) }
</script>

<style scoped>
.hot-ranking {
  background: transparent;
  border: none;
  border-left: 1px solid var(--border-light);
  box-shadow: none;
  overflow: visible;
  padding-left: var(--space-lg);
}

.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 0 var(--space-md) 0;
  background: transparent;
  border-bottom: 1px solid var(--border-light);
  margin-bottom: var(--space-md);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.gold-line {
  width: 16px;
  height: 1px;
  background: var(--accent-primary);
  display: block;
}

.title {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}

.live-badge {
  padding: 2px 8px;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.15em;
  text-transform: uppercase;
  border: 1px solid var(--accent-primary);
  color: var(--accent-primary);
  background: transparent;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border: 1px solid var(--border-medium);
  background: transparent;
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: all var(--transition-fast);
}
.refresh-btn:hover {
  border-color: var(--accent-primary);
  color: var(--accent-primary);
}

.ranking-list {
  padding: 0;
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: var(--space-sm) 0;
  cursor: pointer;
  transition: all var(--transition-fast);
  gap: var(--space-sm);
  border-bottom: 1px solid var(--border-light);
}
.ranking-item:last-child { border-bottom: none; }

.ranking-item:hover { background: transparent; }
.ranking-item:hover .news-title { color: var(--accent-primary); }

.ranking-item.top-three {
  background: transparent;
}

.rank-badge {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  color: var(--text-muted);
  font-weight: 700;
  flex-shrink: 0;
  font-size: 13px;
  border: 1px solid var(--border-medium);
}

.rank-badge.rank-first {
  border-color: var(--accent-primary);
  color: var(--accent-primary);
  background: transparent;
  box-shadow: none;
  transform: none;
}

.rank-badge.rank-second,
.rank-badge.rank-third {
  border-color: var(--border-medium);
}

.crown-icon {
  display: none;
}

.news-info {
  flex: 1;
  min-width: 0;
}

.news-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
  line-height: 1.4;
}

.news-meta {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  font-size: 11px;
  color: var(--text-muted);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 3px;
}

.meta-item.hot-score {
  color: var(--accent-primary);
  font-weight: 600;
}

.trend-indicator { display: none; }

.empty-state {
  padding: var(--space-2xl) 0;
}

@media (max-width: 768px) {
  .hot-ranking { border-left: none; padding-left: 0; }
  .ranking-header { padding: var(--space-md) 0; }
  .title { font-size: 14px; }
  .ranking-item { padding: var(--space-xs) 0; }
}

/* Remove old animation keyframes if present */
</style>