<template>
  <div class="news-detail" v-if="news">
    <el-row :gutter="20">
      <el-col :span="18">
        <el-card class="detail-card">
          <div class="header">
            <el-tag :type="getTagType(news.categoryName)">{{ news.categoryName }}</el-tag>
            <h1>{{ news.title }}</h1>
            <div class="meta">
              <span><el-icon><User /></el-icon> {{ news.authorName || '匿名' }}</span>
              <span><el-icon><Calendar /></el-icon> {{ formatDate(news.publishTime) }}</span>
              <span><el-icon><View /></el-icon> {{ news.viewCount }} 阅读</span>
            </div>
          </div>
          
          <div class="cover" v-if="news.coverImage">
            <el-image :src="news.coverImage" fit="cover" />
          </div>
          
          <div class="content" v-html="news.content"></div>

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
}

.detail-card {
  padding: 20px;
}

.header {
  margin-bottom: 20px;
}

.header h1 {
  font-size: 28px;
  margin: 15px 0;
  color: #303133;
}

.header .meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
}

.header .meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.cover {
  margin-bottom: 20px;
}

.cover .el-image {
  width: 100%;
  max-height: 400px;
  border-radius: 8px;
}

.content {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
  margin-bottom: 30px;
  overflow: hidden;
}

.content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 12px 0;
}

.content :deep(iframe) {
  max-width: 100%;
}

.content :deep(video) {
  max-width: 100%;
  border-radius: 8px;
}

.actions {
  display: flex;
  gap: 15px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.source-bar {
  margin-top: 10px;
}

.source-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #909399;
  padding: 8px 0;
}

.related-card {
  position: sticky;
  top: 20px;
}

.related-item {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background 0.3s;
}

.related-item:hover {
  background: #f5f7fa;
}

.related-item:last-child {
  border-bottom: none;
}

.related-item .title {
  display: block;
  font-size: 14px;
  color: #303133;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-item .views {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
