<template>
  <div class="home">
    <div class="hot-section">
      <el-row :gutter="24">
        <el-col :span="16">
          <div class="featured-news" v-if="hotNews.length > 0">
            <div class="featured-main" @click="goToDetail(hotNews[0].id)">
              <div class="featured-image-wrapper">
                <img :src="hotNews[0].coverImage || getDefaultCover(hotNews[0].id)" class="featured-image" />
                <div class="featured-overlay">
                  <el-tag type="danger" effect="dark" size="large">
                    <el-icon><TrendCharts /></el-icon>
                    热度第一
                  </el-tag>
                </div>
              </div>
              <div class="featured-content">
                <h2 class="featured-title">{{ hotNews[0].title }}</h2>
                <p class="featured-summary">{{ hotNews[0].summary }}</p>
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
        <el-col :span="8">
          <HotRanking 
            :news-list="hotNews" 
            @click="goToDetail"
            @refresh="fetchHotNews"
          />
        </el-col>
      </el-row>
    </div>

    <div class="recommend-section" v-if="itemRecommendList.length > 0">
      <div class="section-header">
        <h2><el-icon><Star /></el-icon> 相关推荐</h2>
      </div>
      <el-row :gutter="20">
        <el-col :span="8" v-for="news in itemRecommendList" :key="news.id">
          <NewsCard :news="news" @click="goToDetail(news.id)" />
        </el-col>
      </el-row>
    </div>

    <div class="news-section">
      <div class="section-header">
        <h2><el-icon><Document /></el-icon> 最新资讯</h2>
      </div>
      <el-row :gutter="20">
        <el-col :span="8" v-for="news in newsList" :key="news.id">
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
import { 
  TrendCharts,
  View,
  ChatDotRound,
  Document,
  Star
} from '@element-plus/icons-vue'

import { getDefaultCover } from '../constants/categories'

const router = useRouter()
const hotNews = ref([])
const newsList = ref([])
const itemRecommendList = ref([])

const formatCount = (num) => {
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

const fetchHotNews = async () => {
  try {
    const res = await getHotNews(5)
    hotNews.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const fetchNewsList = async () => {
  try {
    const res = await getNewsList()
    newsList.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const fetchItemRecommend = async () => {
  const uid = localStorage.getItem('userId')
  if (!uid) return
  try {
    const res = await getItemBasedRecommend(Number(uid), 6)
    itemRecommendList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const goToDetail = (id) => {
  router.push(`/news/${id}`)
}

onMounted(() => {
  fetchHotNews()
  fetchNewsList()
  fetchItemRecommend()
})
</script>

<style scoped>
.home {
  max-width: 1400px;
  margin: 0 auto;
}

.section-header h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  color: #303133;
}

.section-tip {
  font-size: 12px;
  color: #c0c4cc;
  margin-left: 8px;
  font-weight: normal;
}

.recommend-section {
  margin-bottom: 40px;
}

.hot-section {
  margin-bottom: 40px;
}

.featured-news {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.featured-main {
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.featured-main:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.featured-image-wrapper {
  position: relative;
}

.featured-image {
  width: 100%;
  height: 320px;
  object-fit: cover;
}

.featured-overlay {
  position: absolute;
  top: 16px;
  left: 16px;
}

.featured-content {
  padding: 20px;
}

.featured-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  line-height: 1.4;
}

.featured-main:hover .featured-title {
  color: #409eff;
}

.featured-summary {
  color: #909399;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 16px;
}

.featured-meta {
  display: flex;
  align-items: center;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.featured-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.featured-meta .meta-item.hot {
  color: #f56c6c;
  font-weight: 500;
}

.news-section {
  margin-bottom: 40px;
}

@media (max-width: 768px) {
}
</style>
