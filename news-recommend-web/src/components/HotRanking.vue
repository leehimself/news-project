<template>
  <div class="hot-ranking">
    <div class="ranking-header">
      <div class="header-left">
        <div class="fire-icon-wrapper">
          <el-icon class="fire-icon"><TrendCharts /></el-icon>
        </div>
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
  background: var(--bg-elevated);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-md);
  overflow: hidden;
}

.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-lg) var(--space-xl);
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-light);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.fire-icon-wrapper {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--accent-primary), var(--accent-light));
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(194, 65, 12, 0.4);
}

.fire-icon {
  font-size: 20px;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.15); }
}

.title {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
}

.live-badge {
  padding: 2px 8px;
  border-radius: var(--radius-full);
  background: var(--accent-primary);
  font-size: 11px;
  font-weight: 600;
  animation: pulse 2s ease-in-out infinite;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  border-radius: var(--radius-full);
  border: 1px solid var(--border-light);
  background: var(--bg-elevated);
  color: var(--text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-fast);
}
.refresh-btn:hover {
  background: var(--accent-bg);
  color: var(--accent-primary);
  border-color: var(--accent-soft);
}

.ranking-list {
  padding: var(--space-sm);
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: var(--space-md) var(--space-lg);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  gap: var(--space-md);
}

.ranking-item:hover {
  background: var(--bg-secondary);
}

.ranking-item.top-three {
  background: linear-gradient(90deg, var(--accent-bg), transparent);
}

.rank-badge {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-md);
  background: var(--bg-secondary);
  color: var(--text-muted);
  font-weight: 700;
  flex-shrink: 0;
  position: relative;
  font-size: 16px;
}

.rank-badge.rank-first {
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  color: white;
  box-shadow: 0 4px 12px rgba(251, 191, 36, 0.4);
  transform: scale(1.05);
}

.rank-badge.rank-second {
  background: linear-gradient(135deg, #e5e7eb, #9ca3af);
  color: white;
  box-shadow: 0 4px 12px rgba(156, 163, 175, 0.3);
}

.rank-badge.rank-third {
  background: linear-gradient(135deg, #fdba74, #ea580c);
  color: white;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
}

.crown-icon {
  position: absolute;
  top: -10px;
  right: -10px;
  font-size: 18px;
  color: #fbbf24;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.2));
}

.news-info {
  flex: 1;
  min-width: 0;
}

.news-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6px;
  line-height: 1.4;
}

.ranking-item:hover .news-title {
  color: var(--accent-primary);
}

.news-meta {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  font-size: 12px;
  color: var(--text-muted);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-item.hot-score {
  color: var(--accent-primary);
  font-weight: 600;
}

.trend-up {
  color: #10b981;
  font-size: 18px;
  animation: bounce 1.2s ease infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
}

.empty-state {
  padding: var(--space-3xl) 0;
}

@media (max-width: 768px) {
  .ranking-header { padding: var(--space-md) var(--space-lg); }
  .title { font-size: 16px; }
  .ranking-item { padding: var(--space-sm) var(--space-md); }
}
</style>