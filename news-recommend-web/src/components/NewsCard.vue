<template>
  <el-card class="news-card" shadow="hover" @click="$emit('click')">
    <img :src="news.coverImage || getDefaultCover(news.id)" class="cover" />
    <div class="content">
      <el-tag size="small" :type="getCategoryTagType(news.categoryName)">{{ news.categoryName }}</el-tag>
      <el-tag v-if="news.sourceUrl" size="small" type="info" effect="plain" class="source-tag">RSS</el-tag>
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

import { getCategoryTagType, formatCount, formatScore } from '../utils/formatters'
import { getDefaultCover } from '../constants/categories'

defineProps({
  news: {
    type: Object,
    required: true
  }
})

defineEmits(['click'])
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

.source-tag {
  margin-left: 6px;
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
