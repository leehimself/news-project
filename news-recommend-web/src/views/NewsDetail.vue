<template>
  <div class="news-detail" v-if="news">
    <div class="magazine-layout">
      <!-- Main Column (65%) -->
      <main class="main-column">
        <BreadcrumbNav :items="breadcrumbItems" />

        <div class="article-header">
          <div class="category-row">
            <el-tag :type="getTagType(news.categoryName)">{{ news.categoryName }}</el-tag>
            <PostStamp :date="news.publishTime" />
          </div>

          <WavyDivider />

          <h1 class="article-title">{{ news.title }}</h1>

          <p v-if="leadParagraph" class="article-subtitle">{{ leadParagraph }}</p>

          <div class="cover" v-if="news.coverImage" ref="coverRef">
            <el-image :src="news.coverImage" fit="cover" class="grain-filter" />
          </div>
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

        <CommentSection :newsId="route.params.id" />
      </main>

      <!-- Sidebar (35%) -->
      <aside class="sidebar">
        <div class="sidebar-inner">
          <AuthorCard :author="author" />

          <div class="sidebar-section">
            <h4 class="sidebar-title">分享</h4>
            <div class="share-buttons">
              <el-button size="small" @click="copyLink">
                <el-icon><DocumentCopy /></el-icon> 复制链接
              </el-button>
              <el-button size="small" @click="shareToWeibo">微博</el-button>
              <el-button size="small" @click="shareToWechat">微信</el-button>
              <el-button size="small" @click="showQRCode">
                <el-icon><FullScreen /></el-icon> 二维码
              </el-button>
            </div>
            <div v-if="showQR" class="qr-code">
              <img :src="qrCodeUrl" alt="分享二维码" />
            </div>
          </div>

          <div class="sidebar-section" v-if="news.categoryName">
            <h4 class="sidebar-title">标签</h4>
            <div class="tag-list">
              <el-tag :type="getTagType(news.categoryName)">{{ news.categoryName }}</el-tag>
            </div>
          </div>

          <div class="sidebar-section">
            <h4 class="sidebar-title">阅读进度</h4>
            <div class="reading-progress-text">{{ readingProgress }}%</div>
          </div>

          <div class="sidebar-section related-section">
            <h4 class="sidebar-title">相关推荐</h4>
            <div v-for="item in relatedNews" :key="item.id" class="related-item" @click="goToDetail(item.id)">
              <span class="title">{{ item.title }}</span>
              <span class="views"><el-icon><View /></el-icon> {{ item.viewCount }}</span>
            </div>
            <el-empty v-if="relatedNews.length === 0" description="暂无相关推荐" />
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch, computed, onUnmounted } from 'vue'
import { useFadeUp, useParallax } from '../composables/useGsapAnimation.js'
import { useRoute, useRouter } from 'vue-router'
import { getNewsById, likeNews, shareNews, getNewsByCategory } from '../api/news'
import { addFavorite, removeFavorite, checkFavorite } from '../api/favorite'
import { recordBehavior } from '../api/behavior'
import {
  Star, StarFilled, Share, Link, TopRight, User, Calendar, View,
  DocumentCopy, FullScreen
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import CommentSection from '../components/CommentSection.vue'
import BreadcrumbNav from '../components/BreadcrumbNav.vue'
import PostStamp from '../components/PostStamp.vue'
import WavyDivider from '../components/WavyDivider.vue'
import AuthorCard from '../components/AuthorCard.vue'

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

const readingProgress = ref(0)
const showQR = ref(false)
let scrollRafId = null

const updateReadingProgress = () => {
  const scrollTop = window.scrollY || document.documentElement.scrollTop
  const docHeight = document.documentElement.scrollHeight - document.documentElement.clientHeight
  readingProgress.value = docHeight > 0 ? Math.round((scrollTop / docHeight) * 100) : 0
  scrollRafId = requestAnimationFrame(updateReadingProgress)
}

const breadcrumbItems = computed(() => [
  { label: '首页', to: '/home' },
  ...(news.value?.categoryName && news.value?.categoryId
    ? [{ label: news.value.categoryName, to: `/category/${news.value.categoryId}` }]
    : []),
  { label: news.value?.title || '文章详情' }
])

const author = computed(() => ({
  id: news.value?.authorId || 0,
  name: news.value?.authorName,
  bio: '专注于优质内容创作',
  articleCount: 0,
  followerCount: 0,
  avatar: news.value?.authorAvatar || null
}))

const leadParagraph = computed(() => {
  if (news.value?.summary) return news.value.summary
  if (!news.value?.content) return ''
  const text = news.value.content.replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim()
  if (!text) return ''
  return text.substring(0, 160) + (text.length > 160 ? '...' : '')
})

const qrCodeUrl = computed(() => {
  const url = encodeURIComponent(window.location.origin + '/news/' + news.value?.id)
  return `https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=${url}`
})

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

const copyLink = async () => {
  const url = window.location.origin + '/news/' + news.value.id
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制')
  } catch {
    ElMessage.info('复制失败，请手动复制')
  }
}

const shareToWeibo = () => {
  const url = encodeURIComponent(window.location.origin + '/news/' + news.value.id)
  const title = encodeURIComponent(news.value.title)
  window.open(`http://service.weibo.com/share/share.php?url=${url}&title=${title}`, '_blank')
}

const shareToWechat = () => {
  ElMessage.info('请使用微信扫一扫功能分享本页面')
}

const showQRCode = () => {
  showQR.value = !showQR.value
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
  scrollRafId = requestAnimationFrame(updateReadingProgress)
})

onUnmounted(() => {
  if (scrollRafId) cancelAnimationFrame(scrollRafId)
})
</script>

<style scoped>
.news-detail {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.magazine-layout {
  display: grid;
  grid-template-columns: 65% 35%;
  gap: 40px;
  align-items: start;
}

.main-column {
  min-width: 0;
}

.sidebar {
  min-width: 0;
}

.sidebar-inner {
  position: sticky;
  top: 100px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar-section {
  background: var(--bg-secondary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  padding: 20px;
}

.sidebar-title {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px;
  color: var(--text-primary);
}

.share-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.qr-code {
  margin-top: 12px;
  text-align: center;
}

.qr-code img {
  width: 150px;
  height: 150px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.reading-progress-text {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 700;
  color: var(--accent-primary);
  text-align: center;
}

.article-header {
  margin-bottom: 32px;
}

.category-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.article-title {
  font-family: var(--font-display);
  font-size: 42px;
  font-weight: 700;
  line-height: 1.2;
  margin: 16px 0 20px;
  color: var(--text-primary);
}

.article-subtitle {
  font-size: 18px;
  line-height: 1.6;
  color: var(--text-secondary);
  font-style: italic;
  margin: 0 0 24px;
  padding-left: 16px;
  border-left: 3px solid var(--accent-primary);
}

.cover {
  margin-bottom: 32px;
}

.cover .el-image {
  width: 100%;
  max-height: 480px;
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.grain-filter {
  display: block;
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

.related-section .related-item {
  padding: 14px 0;
  border-bottom: 1px solid var(--border-light);
  cursor: pointer;
  border-radius: 0;
}

.related-section .related-item:last-child {
  border-bottom: none;
}

.related-section .related-item:hover {
  background: var(--bg-secondary);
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
  .news-detail {
    padding: 16px !important;
  }
  .magazine-layout {
    grid-template-columns: 1fr;
    gap: 24px;
  }
  .sidebar-inner {
    position: static;
  }
  .article-title {
    font-size: 28px !important;
  }
  .article-subtitle {
    font-size: 16px;
  }
  .actions {
    flex-wrap: wrap;
    gap: 8px;
  }
  .actions :deep(.el-button) {
    flex: 1;
    min-width: 80px;
  }
  img {
    width: 100%;
    height: auto;
  }
  .el-card {
    margin-bottom: 16px;
  }
  .el-table {
    overflow-x: auto;
  }
}
</style>
