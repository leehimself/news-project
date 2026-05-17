<template>
  <div class="home">
    <!-- Hero Section -->
    <div class="hot-section">
      <el-row :gutter="24">
        <el-col :span="16" :xs="24">
          <div class="featured-news" v-if="hotNews.length > 0">
            <div class="featured-main" @click="goToDetail(hotNews[0].id)">
              <div class="featured-image-wrapper">
                <img :src="hotNews[0].coverImage || getDefaultCover(hotNews[0].id)" class="featured-image" />
                <div class="featured-overlay">
                  <span class="featured-badge">
                    <el-icon><TrendCharts /></el-icon>
                    热度第一
                  </span>
                </div>
              </div>
              <div class="featured-content">
                <div class="featured-tags">
                  <span class="tag-category">{{ hotNews[0].categoryName }}</span>
                </div>
                <h2 class="featured-title">{{ hotNews[0].title }}</h2>
                <p class="featured-summary">{{ stripHtml(hotNews[0].summary) }}</p>
                <div class="featured-meta">
                  <span class="meta-item">
                    <el-icon><View /></el-icon>
                    {{ formatCount(hotNews[0].viewCount) }} 阅读
                  </span>
                  <span class="meta-item">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ formatCount(hotNews[0].commentCount) }} 评论
                  </span>
                  <span class="meta-item hot">
                    <el-icon><TrendCharts /></el-icon>
                    热度 {{ formatScore(hotNews[0].hotScore) }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </el-col>
        <el-col :span="8" :xs="24">
          <HotRanking 
            :news-list="hotNews" 
            @click="goToDetail"
            @refresh="fetchHotNews"
          />
        </el-col>
      </el-row>
    </div>

    <!-- Recommend Section -->
    <div class="recommend-section" v-if="itemRecommendList.length > 0">
      <div class="section-header">
        <div class="header-left">
          <div class="header-icon">
            <el-icon :size="22"><Star /></el-icon>
          </div>
          <div>
            <h2 class="section-title">相关推荐</h2>
            <p class="section-subtitle">基于您的阅读兴趣智能推荐</p>
          </div>
        </div>
      </div>
      <el-row :gutter="20">
        <el-col :span="8" :xs="24" :sm="12" :md="8" v-for="news in itemRecommendList" :key="news.id">
          <NewsCard :news="news" @click="goToDetail(news.id)" />
        </el-col>
      </el-row>
    </div>

    <!-- Latest News Section -->
    <div class="news-section">
      <div class="section-header">
        <div class="header-left">
          <div class="header-icon blue">
            <el-icon :size="22"><Document /></el-icon>
          </div>
          <div>
            <h2 class="section-title">最新资讯</h2>
            <p class="section-subtitle">实时更新的全球热门新闻</p>
          </div>
        </div>
      </div>
      <el-row :gutter="20">
        <el-col :span="8" :xs="24" :sm="12" :md="8" v-for="news in newsList" :key="news.id">
          <NewsCard :news="news" @click="goToDetail(news.id)" />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHotNews, getNewsList, getItemBasedRecommend } from '../api/news'
import NewsCard from '../components/NewsCard.vue'
import HotRanking from '../components/HotRanking.vue'
import { TrendCharts, View, ChatDotRound, Document, Star } from '@element-plus/icons-vue'
import { getDefaultCover } from '../constants/categories'
import { stripHtml } from '../utils/formatters'

const router = useRouter()
const hotNews = ref([])
const newsList = ref([])
const itemRecommendList = ref([])

const formatCount = (num) => {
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

const fetchHotNews = async () => {
  try { hotNews.value = (await getHotNews(5)).data } catch (e) { console.error(e) }
}

const fetchNewsList = async () => {
  try { newsList.value = (await getNewsList()).data } catch (e) { console.error(e) }
}

const fetchItemRecommend = async () => {
  const uid = localStorage.getItem('userId')
  if (!uid) return
  try { itemRecommendList.value = (await getItemBasedRecommend(Number(uid), 6)).data || [] } catch (e) { console.error(e) }
}

const goToDetail = (id) => { router.push(`/news/${id}`) }

onMounted(() => { fetchHotNews(); fetchNewsList(); fetchItemRecommend() })
</script>

<style scoped>
.home {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: var(--space-2xl) var(--space-xl);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: var(--space-xl);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.header-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--accent-primary), var(--accent-light));
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(194, 65, 12, 0.25);
}
.header-icon.blue {
  background: linear-gradient(135deg, #0ea5e9, #38bdf8);
  box-shadow: 0 4px 12px rgba(14, 165, 233, 0.25);
}

.section-title {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.3;
}

.section-subtitle {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 2px;
}

.recommend-section {
  margin-bottom: var(--space-3xl);
}

.hot-section {
  margin-bottom: var(--space-3xl);
}

.news-section {
  margin-bottom: var(--space-3xl);
}

/* Featured News */
.featured-news {
  display: flex;
  flex-direction: column;
}

.featured-main {
  cursor: pointer;
  border-radius: var(--radius-xl);
  overflow: hidden;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-md);
  transition: transform var(--transition-base), box-shadow var(--transition-base);
}

.featured-main:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl);
}

.featured-image-wrapper {
  position: relative;
  overflow: hidden;
  aspect-ratio: 16 / 9;
}

.featured-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.featured-main:hover .featured-image {
  transform: scale(1.03);
}

.featured-overlay {
  position: absolute;
  top: 16px;
  left: 16px;
}

.featured-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: var(--radius-full);
  background: linear-gradient(135deg, var(--accent-primary), var(--accent-light));
  color: white;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(194, 65, 12, 0.35);
  backdrop-filter: blur(8px);
}

.featured-content {
  padding: var(--space-xl);
}

.featured-tags {
  margin-bottom: var(--space-sm);
}

.tag-category {
  display: inline-block;
  padding: 4px 12px;
  border-radius: var(--radius-full);
  background: var(--accent-bg);
  color: var(--accent-primary);
  font-size: 12px;
  font-weight: 600;
}

.featured-title {
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.4;
  margin-bottom: var(--space-md);
  transition: color var(--transition-fast);
}

.featured-main:hover .featured-title {
  color: var(--accent-primary);
}

.featured-summary {
  color: var(--text-secondary);
  font-size: 15px;
  line-height: 1.7;
  margin-bottom: var(--space-lg);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.featured-meta {
  display: flex;
  align-items: center;
  gap: var(--space-xl);
  font-size: 14px;
  color: var(--text-muted);
}

.featured-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.featured-meta .meta-item.hot {
  color: var(--accent-primary);
  font-weight: 600;
}

@media (max-width: 768px) {
  .home {
    padding: var(--space-lg) var(--space-md);
  }
  .featured-title {
    font-size: 20px;
  }
  .section-title {
    font-size: 20px;
  }
}
</style>