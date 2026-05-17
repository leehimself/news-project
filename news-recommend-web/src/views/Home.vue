<template>
  <div class="home">
    <!-- Hero Section -->
    <div class="hot-section" ref="heroRef">
      <el-row :gutter="24">
        <el-col :span="24" :xs="24">
          <div class="featured-news" v-if="hotNews.length > 0">
            <div class="featured-main" @click="goToDetail(hotNews[0].id)">
              <div class="featured-image-wrapper">
                <img :src="hotNews[0].coverImage || getDefaultCover(hotNews[0].id)" class="featured-image" />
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
      </el-row>
    </div>

    <!-- Two-Column Asymmetric Section -->
    <div class="asymmetric-section" v-if="itemRecommendList.length >= 2" ref="asymmetricRef">
      <el-row :gutter="32">
        <el-col :span="18" :xs="24">
          <div class="featured-grid">
            <NewsCard v-for="n in itemRecommendList.slice(0, 2)" :key="n.id" :news="n" @click="goToDetail(n.id)" />
          </div>
        </el-col>
        <el-col :span="6" :xs="24">
          <HotRanking :news-list="hotNews" @click="goToDetail" @refresh="fetchHotNews" />
        </el-col>
      </el-row>
    </div>

    <!-- Latest News Section -->
    <div class="news-section" ref="gridRef">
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
        <el-col :span="6" :xs="24" :sm="12" :md="6" v-for="news in newsList" :key="news.id">
          <NewsCard :news="news" @click="goToDetail(news.id)" />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useFadeUp, useStagger } from '../composables/useGsapAnimation.js'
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

const heroRef = ref(null)
const gridRef = ref(null)
const asymmetricRef = ref(null)

useFadeUp(heroRef, { y: 40, duration: 1 })
useStagger(asymmetricRef, '.news-card', { y: 50, stagger: 0.15 })
useStagger(gridRef, '.news-card, .el-col', { y: 50, stagger: 0.08 })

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
  position: relative;
}

.section-header::after {
  content: '';
  display: block;
  width: 40px;
  height: 3px;
  background: #8C9A84;
  border-radius: 2px;
  position: absolute;
  bottom: -10px;
  left: 0;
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
  background: linear-gradient(135deg, #8C9A84, #A8B5A0);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(140, 154, 132, 0.25);
}
.header-icon.blue {
  background: linear-gradient(135deg, #8C9A84, #A8B5A0);
  box-shadow: 0 4px 12px rgba(140, 154, 132, 0.25);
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
  overflow: hidden;
  background: #fff;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  transition: transform var(--transition-base), box-shadow var(--transition-base);
}
.featured-main:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.featured-image-wrapper {
  position: relative;
  overflow: hidden;
  aspect-ratio: 16 / 9;
  border-radius: var(--radius-lg);
}

.featured-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  will-change: transform;
  transition: transform var(--transition-image);
}
.featured-main:hover .featured-image {
  transform: scale(1.02);
}

.featured-content {
  padding: var(--space-xl) var(--space-xl);
}

.featured-tags {
  margin-bottom: var(--space-sm);
}

.tag-category {
  display: inline-block;
  padding: 4px 12px;
  background: transparent;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.featured-title {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 700;
  line-height: 1.3;
  margin-bottom: var(--space-md);
}

.featured-summary {
  color: var(--text-secondary);
  font-size: 15px;
  line-height: 1.75;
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
  font-size: 13px;
  color: var(--text-muted);
}
.featured-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.featured-meta .meta-item.hot {
  color: #C27B66;
  font-weight: 600;
}

/* Asymmetric section */
.asymmetric-section {
  margin-bottom: var(--space-3xl);
}

.featured-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-xl);
}

.featured-grid > :nth-child(even) {
  transform: translateY(24px);
}

@media (max-width: 768px) {
  .home {
    padding: var(--space-lg) var(--space-md);
  }
  .featured-title { font-size: 22px; }
  .featured-grid { grid-template-columns: 1fr; gap: var(--space-lg); }
  .featured-grid > :nth-child(even) { transform: none; }
  .asymmetric-section .el-col { margin-bottom: var(--space-lg); }
  .section-title {
    font-size: 20px;
  }
  .featured-content { padding: var(--space-lg) var(--space-md); }
  .featured-summary { font-size: 14px; -webkit-line-clamp: 2; }
  .featured-meta { gap: var(--space-md); flex-wrap: wrap; }
  .hot-section { margin-bottom: var(--space-2xl); }
  .news-section { margin-bottom: var(--space-2xl); }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  .el-row { display: flex; flex-direction: column; }
  img { width: 100%; height: auto; }
}

@media (prefers-reduced-motion) {
  .featured-image { transform: none !important; }
}
</style>