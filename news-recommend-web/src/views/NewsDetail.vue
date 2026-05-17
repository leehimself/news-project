<template>
  <div class="news-detail" v-if="news">
    <el-row :gutter="20">
      <el-col :span="18">
        <el-card class="detail-card">
          <div class="header">
            <el-tag :type="getTagType(news.categoryName)">{{ news.categoryName }}</el-tag>
            <div class="title-accent-line"></div>
            <h1>{{ news.title }}</h1>
            <div class="meta">
              <span><el-icon><User /></el-icon> {{ news.authorName || '匿名' }}</span>
              <span><el-icon><Calendar /></el-icon> {{ formatDate(news.publishTime) }}</span>
              <span><el-icon><View /></el-icon> {{ news.viewCount }} 阅读</span>
            </div>
          </div>
          
          <div class="cover" v-if="news.coverImage" ref="coverRef">
            <el-image :src="news.coverImage" fit="cover" />
          </div>
          
          <div class="content" ref="contentRef" v-html="news.content"></div>

          <div class="source-bar" v-if="news.sourceUrl">
            <el-divider />
            <div class="source-info">
              <el-icon><Link /></el-icon>
              <span>本文来源于外部源</span>
              <el-link :href="news.sourceUrl" target="_blank" type="primary">
                查看原文
                <el-icon><TopRight /></el-icon>
              </el-link>
            </div>
          </div>
          
          <div class="actions">
            <el-button type="primary" :icon="Star" @click="handleLike" :loading="liking">
              点赞 {{ news.likeCount }}
            </el-button>
            <el-button 
              :type="isFavorite ? 'danger' : 'warning'" 
              :icon="isFavorite ? StarFilled : Star" 
              @click="handleFavorite" 
              :loading="favoriteLoading"
            >
              {{ isFavorite ? '已收藏' : '收藏' }} {{ news.collectCount }}
            </el-button>
            <el-button type="success" :icon="Share" @click="handleShare">
              分享 {{ news.shareCount }}
            </el-button>
          </div>

          <!-- 评论区 -->
          <CommentSection :newsId="route.params.id" />
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="related-card">
          <template #header>
            <span>相关推荐</span>
          </template>
          <div v-for="item in relatedNews" :key="item.id" class="related-item" @click="goToDetail(item.id)">
            <span class="title">{{ item.title }}</span>
            <span class="views"><el-icon><View /></el-icon> {{ item.viewCount }}</span>
          </div>
          <el-empty v-if="relatedNews.length === 0" description="暂无相关推荐" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { useFadeUp, useParallax } from '../composables/useGsapAnimation.js'
import { useRoute, useRouter } from 'vue-router'
import { getNewsById, likeNews, shareNews, getNewsByCategory } from '../api/news'
import { addFavorite, removeFavorite, checkFavorite } from '../api/favorite'
import { recordBehavior } from '../api/behavior'
import { Star, StarFilled, Share, Link, TopRight, User, Calendar, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import CommentSection from '../components/CommentSection.vue'

const route = useRoute()
const router = useRouter()
const news = ref(null)
const relatedNews = ref([])
const liking = ref(false)
const favoriteLoading = ref(false)
const isFavorite = ref(false)
const userId = ref(localStorage.getItem('userId'))

const coverRef = ref(null)
const contentRef = ref(null)

useParallax(coverRef, 0.3)
useFadeUp(contentRef, { y: 30 })

const fetchNews = async () => {
  try {
    const res = await getNewsById(route.params.id)
    news.value = res.data
    fetchRelatedNews()
    recordReadBehavior()
    if (userId.value) {
      checkFavoriteStatus()
    }
    await nextTick()
    initHlsVideos()
  } catch (e) {
    console.error(e)
  }
}

watch(() => route.params.id, (newId) => {
  if (newId) fetchNews()
})

const initHlsVideos = () => {
  if (typeof Hls === 'undefined') return
  document.querySelectorAll('video[data-hls]').forEach(video => {
    if (video.canPlayType('application/vnd.apple.mpegurl')) return
    const hls = new Hls()
    hls.loadSource(video.dataset.hls)
    hls.attachMedia(video)
  })
}

const fetchRelatedNews = async () => {
  if (news.value?.categoryId) {
    try {
      const res = await getNewsByCategory(news.value.categoryId)
      relatedNews.value = res.data.filter(n => n.id !== news.value.id).slice(0, 5)
    } catch (e) {
      console.error(e)
    }
  }
}

const recordReadBehavior = () => {
  if (userId.value && news.value) {
    recordBehavior(userId.value, news.value.id, 1, 60)
  }
}

const checkFavoriteStatus = async () => {
  try {
    const res = await checkFavorite({
      userId: userId.value,
      newsId: route.params.id
    })
    isFavorite.value = res.data.isFavorite
  } catch (e) {
    console.error(e)
  }
}

const handleLike = async () => {
  if (!userId.value) {
    ElMessage.warning('请先登录')
    return
  }
  liking.value = true
  const prevCount = news.value.likeCount
  news.value.likeCount++
  try {
    await likeNews(news.value.id)
    await recordBehavior(userId.value, news.value.id, 2)
    ElMessage.success('点赞成功')
  } catch (e) {
    news.value.likeCount = prevCount
    ElMessage.error(e.message || '点赞失败')
  } finally {
    liking.value = false
  }
}

const handleFavorite = async () => {
  if (!userId.value) {
    ElMessage.warning('请先登录')
    return
  }
  favoriteLoading.value = true
  const prevCollectCount = news.value.collectCount
  const prevIsFavorite = isFavorite.value
  try {
    if (isFavorite.value) {
      isFavorite.value = false
      news.value.collectCount = Math.max(0, news.value.collectCount - 1)
      await removeFavorite({
        userId: userId.value,
        newsId: news.value.id
      })
      ElMessage.success('已取消收藏')
    } else {
      isFavorite.value = true
      news.value.collectCount++
      await addFavorite({
        userId: userId.value,
        newsId: news.value.id
      })
      await recordBehavior(userId.value, news.value.id, 4)
      ElMessage.success('收藏成功')
    }
  } catch (e) {
    news.value.collectCount = prevCollectCount
    isFavorite.value = prevIsFavorite
    ElMessage.error(e.message || '操作失败')
  } finally {
    favoriteLoading.value = false
  }
}

const handleShare = async () => {
  const prevCount = news.value.shareCount
  news.value.shareCount++
  try {
    await shareNews(news.value.id)
    const url = window.location.origin + '/news/' + news.value.id
    try {
      await navigator.clipboard.writeText(url)
      ElMessage.success('分享链接已复制')
    } catch {
      ElMessage.success('分享成功')
    }
  } catch (e) {
    news.value.shareCount = prevCount
    ElMessage.error('分享失败')
  }
}

const goToDetail = (id) => {
  router.push(`/news/${id}`)
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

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

onMounted(() => {
  fetchNews()
})
</script>

<style scoped>
.news-detail {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.title-accent-line {
  width: 32px;
  height: 2px;
  background: var(--accent-primary);
  margin-bottom: var(--space-md);
}

.detail-card {
  background: transparent;
  border: 1px solid var(--border-light);
  border-radius: 0;
  box-shadow: none;
  padding: 32px;
}

.detail-card :deep(.el-card__body) {
  padding: 0;
}

.header {
  margin-bottom: 28px;
}

.header :deep(.el-tag) {
  border-radius: 0;
  font-weight: 500;
  letter-spacing: 0.5px;
  border: none;
}

.header h1 {
  font-family: var(--font-display);
  font-size: 32px;
  margin: 16px 0 12px;
  color: var(--text-primary);
  line-height: 1.3;
  font-weight: 700;
}

.header .meta {
  display: flex;
  gap: 24px;
  color: var(--text-muted);
  font-size: 14px;
}

.header .meta span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.cover {
  margin-bottom: 28px;
}

.cover .el-image {
  width: 100%;
  max-height: 420px;
  border-radius: 0;
  overflow: hidden;
}

.content {
  font-size: 17px;
  line-height: 1.9;
  color: var(--text-secondary);
  margin-bottom: 36px;
  overflow: hidden;
}

.content :first-child:first-letter {
  float: left;
  font-family: var(--font-display);
  font-size: 3.5rem;
  line-height: 0.8;
  margin-right: 8px;
  margin-top: 4px;
  color: var(--accent-primary);
}

.content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 0;
  margin: 16px 0;
}

.content :deep(iframe) {
  max-width: 100%;
  border-radius: 0;
}

.content :deep(video) {
  max-width: 100%;
  border-radius: 0;
}

.actions {
  display: flex;
  gap: 16px;
  padding: 24px 0;
  border-top: 1px solid var(--border-light);
}

.actions :deep(.el-button) {
  border: none;
  border-radius: 0;
  background: var(--text-primary);
  color: white;
  padding: 10px 24px;
  font-weight: 600;
}

.source-bar {
  margin-top: 12px;
}

.source-bar :deep(.el-divider) {
  border-color: var(--border-light);
}

.source-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: var(--text-muted);
  padding: 10px 0;
}

.source-info :deep(.el-link) {
  color: var(--accent-primary);
  font-weight: 500;
}

.source-info :deep(.el-link:hover) {
  color: var(--accent-light);
}

.related-card {
  position: sticky;
  top: 24px;
  background: transparent;
  border: 1px solid var(--border-light);
  border-radius: 0;
  box-shadow: none;
}

.related-card :deep(.el-card__header) {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-light);
}

.related-card :deep(.el-card__body) {
  padding: 12px 24px;
}

.related-item {
  padding: 14px 0;
  border-bottom: 1px solid var(--border-light);
  cursor: pointer;
  border-radius: 0;
}

.related-item:hover {
  background: var(--bg-secondary);
}

.related-item:last-child {
  border-bottom: none;
}

.related-item .title {
  display: block;
  font-size: 15px;
  color: var(--text-primary);
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
  line-height: 1.4;
}

.related-item .views {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-muted);
}

@media (max-width: 768px) {
  .news-detail { padding: 16px !important; }
  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  .detail-card { padding: 20px; }
  .header h1 { font-size: 1.75rem !important; }
  .actions { flex-wrap: wrap; gap: 8px; }
  .actions :deep(.el-button) { flex: 1; min-width: 80px; }
  .related-card { position: static; margin-top: 24px; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
}
</style>
