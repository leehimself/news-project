<template>
  <div class="category-page">
    <div class="category-hero" v-if="category">
      <div class="hero-image-wrapper">
        <img :src="getDefaultCover(category.id)" class="hero-image" />
        <div class="hero-overlay" />
      </div>
      <div class="hero-content">
        <h1 class="hero-title">{{ category.name }}</h1>
        <p class="hero-desc">{{ category.description || '浏览最新资讯' }}</p>
        <p class="hero-count">{{ newsList.length }} 篇文章</p>
      </div>
    </div>

    <div class="hot-tags-section" v-if="topTags.length">
      <h3 class="section-title">热门标签</h3>
      <TagCloud :tags="topTags" @click="onTagClick" />
    </div>

    <div class="news-list" v-loading="loading">
      <h3 class="section-title">文章时间线</h3>
      <el-timeline v-if="groupedNews.length">
        <el-timeline-item
          v-for="group in groupedNews"
          :key="group.date"
          :timestamp="group.date"
          placement="top"
          type="primary"
        >
          <div class="timeline-news-grid">
            <div
              v-for="news in group.articles"
              :key="news.id"
              class="timeline-news-item"
              @click="goToDetail(news.id)"
            >
              <NewsCard :news="news" />
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="!loading && newsList.length === 0" description="暂无新闻" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNewsByCategory } from '../api/news'
import { getCategoryById } from '../api/category'
import NewsCard from '../components/NewsCard.vue'
import TagCloud from '../components/TagCloud.vue'
import { getDefaultCover } from '../constants/categories'

const route = useRoute()
const router = useRouter()
const category = ref(null)
const newsList = ref([])
const loading = ref(false)

const topTags = computed(() => {
  const tagMap = {}
  newsList.value.forEach(news => {
    if (news.tags) {
      news.tags.split(',').forEach(tag => {
        const t = tag.trim()
        if (t) tagMap[t] = (tagMap[t] || 0) + 1
      })
    }
  })
  return Object.entries(tagMap)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 12)
    .map(([tag]) => tag)
})

const groupedNews = computed(() => {
  const groups = {}
  newsList.value.forEach(news => {
    const date = news.createTime ? news.createTime.split(' ')[0] : '未知日期'
    if (!groups[date]) groups[date] = []
    groups[date].push(news)
  })
  return Object.entries(groups)
    .sort((a, b) => new Date(b[0]) - new Date(a[0]))
    .map(([date, articles]) => ({ date, articles }))
})

const fetchCategory = async () => {
  try {
    const res = await getCategoryById(route.params.id)
    category.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const fetchNews = async () => {
  loading.value = true
  try {
    const res = await getNewsByCategory(route.params.id)
    newsList.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/news/${id}`)
}

const onTagClick = (tag) => {
  router.push(`/search?tag=${encodeURIComponent(tag)}`)
}

watch(() => route.params.id, () => {
  fetchCategory()
  fetchNews()
})

onMounted(() => {
  fetchCategory()
  fetchNews()
})
</script>

<style scoped>
.category-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--space-xl) var(--space-2xl);
  background: var(--bg-primary);
  min-height: calc(100vh - 64px);
}

.category-hero {
  position: relative;
  border-radius: 0 0 var(--radius-lg) var(--radius-lg);
  overflow: hidden;
  margin: 0 calc(-1 * var(--space-xl)) var(--space-2xl);
  min-height: 320px;
  display: flex;
  align-items: flex-end;
}

.hero-image-wrapper {
  position: absolute;
  inset: 0;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(26,36,32,0.9) 0%, rgba(26,36,32,0.5) 40%, rgba(26,36,32,0.2) 100%);
}

.hero-content {
  position: relative;
  z-index: 2;
  padding: var(--space-2xl) var(--space-xl);
  color: white;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.hero-title {
  font-family: var(--font-display);
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 var(--space-xs);
  letter-spacing: -1px;
}

.hero-desc {
  font-size: 16px;
  opacity: 0.8;
  margin: 0 0 var(--space-sm);
  font-weight: 300;
}

.hero-count {
  font-family: var(--font-mono);
  font-size: 12px;
  opacity: 0.5;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  margin: 0;
}

.hot-tags-section {
  margin-bottom: var(--space-2xl);
  padding: var(--space-xl);
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
}

.section-title {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 var(--space-lg);
}

.news-list {
  margin-top: var(--space-xl);
}

.timeline-news-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-lg);
}

.timeline-news-item {
  cursor: pointer;
}

:deep(.el-timeline-item__node) {
  background-color: var(--accent-sage);
}

:deep(.el-timeline-item__timestamp) {
  font-family: var(--font-mono);
  font-size: 13px;
  color: var(--text-muted);
  letter-spacing: 0.05em;
}

:deep(.el-timeline-item__content) {
  margin-left: var(--space-md);
}

@media (max-width: 1024px) {
  .timeline-news-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .category-page {
    padding: 0 var(--space-md) var(--space-xl);
  }
  .category-hero {
    margin: 0 calc(-1 * var(--space-md)) var(--space-xl);
    min-height: 240px;
  }
  .hero-title {
    font-size: 28px;
  }
  .timeline-news-grid {
    grid-template-columns: 1fr;
  }
  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  h1 { font-size: 1.75rem !important; }
  h2 { font-size: 1.5rem !important; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
}
</style>
