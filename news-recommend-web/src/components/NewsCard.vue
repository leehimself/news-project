<template>
  <el-card class="news-card" shadow="hover" @click="$emit('click')">
    <img :src="news.coverImage || defaultCover" class="cover" />
    <div class="content">
      <el-tag size="small" :type="getTagType(news.categoryName)">{{ news.categoryName }}</el-tag>
      <h3 class="title">{{ news.title }}</h3>
      <p class="summary">{{ news.summary }}</p>
      <div class="meta">
        <span><el-icon><User /></el-icon> {{ news.authorName || '匿名' }}</span>
        <span><el-icon><View /></el-icon> {{ news.viewCount }}</span>
        <span><el-icon><ChatDotRound /></el-icon> {{ news.commentCount }}</span>
        <span class="hot-score">
          <el-icon><TrendCharts /></el-icon>
          热度 {{ formatScore(news.hotScore) }}
        </span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { User, View, ChatDotRound, TrendCharts } from '@element-plus/icons-vue'

defineProps({
  news: {
    type: Object,
    required: true
  }
})

defineEmits(['click'])

const defaultCover = 'https://picsum.photos/400/200?random=' + Math.random()

const getTagType = (name) => {
  const types = {
    '科技': 'primary',
    '财经': 'warning',
    '体育': 'success',
    '娱乐': 'danger',
    '国际': 'info'
  }
  return types[name] || ''
}

const formatScore = (score) => {
  if (!score) return '0'
  if (score >= 1000) {
    return (score / 1000).toFixed(1) + 'k'
  }
  return Math.round(score).toString()
}
</script>

<style scoped>
.news-card {
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.news-card:hover {
  transform: translateY(-5px);
}

.cover {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 4px 4px 0 0;
}

.content {
  padding: 10px 0;
}

.title {
  font-size: 16px;
  margin: 10px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.summary {
  font-size: 14px;
  color: #909399;
  line-height: 1.5;
  height: 42px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.meta {
  display: flex;
  gap: 15px;
  margin-top: 10px;
  font-size: 12px;
  color: #c0c4cc;
}

.meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.hot-score {
  color: #f56c6c;
  font-weight: 600;
}
</style>
