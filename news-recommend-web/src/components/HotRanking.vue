<template>
  <div class="hot-ranking">
    <div class="ranking-header">
      <div class="header-left">
        <el-icon class="fire-icon"><TrendCharts /></el-icon>
        <span class="title">热门榜单</span>
        <el-tag size="small" type="danger" effect="dark">实时更新</el-tag>
      </div>
      <el-button text type="primary" @click="$emit('refresh')">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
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
          <el-icon v-if="index < 3" class="crown-icon">
            <Medal />
          </el-icon>
        </div>
        
        <div class="news-info">
          <div class="news-title">{{ news.title }}</div>
          <div class="news-meta">
            <span class="meta-item">
              <el-icon><View /></el-icon>
              {{ formatNumber(news.viewCount) }}
            </span>
            <span class="meta-item">
              <el-icon><ChatDotRound /></el-icon>
              {{ formatNumber(news.commentCount) }}
            </span>
            <span class="meta-item hot-score">
              <el-icon><TrendCharts /></el-icon>
              热度 {{ formatScore(news.hotScore) }}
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
import { TrendCharts, Refresh, View, ChatDotRound, CaretTop, Medal } from '@element-plus/icons-vue'

const props = defineProps({
  newsList: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['click', 'refresh'])

const topFiveNews = computed(() => {
  return props.newsList.slice(0, 5)
})

const getRankClass = (index) => {
  if (index === 0) return 'rank-first'
  if (index === 1) return 'rank-second'
  if (index === 2) return 'rank-third'
  return ''
}

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

const formatScore = (score) => {
  if (!score) return '0'
  if (score >= 1000) {
    return (score / 1000).toFixed(1) + 'k'
  }
  return Math.round(score).toString()
}

const handleClick = (news) => {
  emit('click', news.id)
}
</script>

<style scoped>
.hot-ranking {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.fire-icon {
  font-size: 24px;
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.ranking-header .el-button {
  color: #fff;
}

.ranking-list {
  padding: 0;
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 14px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.ranking-item:hover {
  background: linear-gradient(90deg, #fff5f5 0%, #fff 100%);
}

.ranking-item.top-three {
  background: linear-gradient(90deg, #fffbf0 0%, #fff 100%);
}

.ranking-item:last-child {
  border-bottom: none;
}

.rank-badge {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  margin-right: 14px;
  position: relative;
  background: #e8e8e8;
  color: #666;
  font-weight: 600;
  flex-shrink: 0;
}

.rank-badge.rank-first {
  background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 215, 0, 0.5);
  transform: scale(1.05);
}

.rank-badge.rank-second {
  background: linear-gradient(135deg, #c0c0c0 0%, #a8a8a8 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(192, 192, 192, 0.5);
  transform: scale(1.02);
}

.rank-badge.rank-third {
  background: linear-gradient(135deg, #cd7f32 0%, #b87333 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(205, 127, 50, 0.5);
  transform: scale(1.02);
}

.rank-number {
  font-size: 18px;
  font-weight: 700;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

.crown-icon {
  position: absolute;
  top: -10px;
  right: -10px;
  font-size: 18px;
  color: #ffd700;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}

.news-info {
  flex: 1;
  min-width: 0;
}

.news-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6px;
}

.ranking-item:hover .news-title {
  color: #409eff;
}

.news-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 12px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-item.hot-score {
  color: #f56c6c;
  font-weight: 500;
}

.trend-indicator {
  margin-left: 10px;
}

.trend-up {
  color: #67c23a;
  font-size: 18px;
  animation: bounce 1s ease infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
}

.empty-state {
  padding: 40px 0;
}

@media (max-width: 768px) {
  .hot-ranking {
    border-radius: 8px;
  }

  .ranking-header {
    padding: 12px 16px;
  }

  .title {
    font-size: 16px;
  }

  .ranking-item {
    padding: 12px 16px;
  }

  .rank-badge {
    width: 36px;
    height: 36px;
    border-radius: 8px;
    margin-right: 12px;
  }

  .rank-number {
    font-size: 16px;
  }

  .crown-icon {
    top: -8px;
    right: -8px;
    font-size: 16px;
  }

  .news-title {
    font-size: 14px;
  }

  .news-meta {
    gap: 12px;
    font-size: 11px;
  }
}

@media (max-width: 480px) {
  .ranking-header {
    padding: 10px 12px;
  }

  .title {
    font-size: 14px;
  }

  .ranking-item {
    padding: 10px 12px;
  }

  .rank-badge {
    width: 32px;
    height: 32px;
    margin-right: 10px;
  }

  .rank-number {
    font-size: 14px;
  }

  .crown-icon {
    top: -6px;
    right: -6px;
    font-size: 14px;
  }

  .news-title {
    font-size: 13px;
  }

  .news-meta {
    gap: 10px;
    font-size: 10px;
  }
}
</style>
