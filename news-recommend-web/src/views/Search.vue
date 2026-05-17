<template>
  <div class="search-page">
    <div class="search-hero">
      <div class="search-hero-content">
        <h1 class="search-title">探索热点资讯</h1>
        <p class="search-subtitle">搜索你感兴趣的新闻话题</p>
        <div class="search-input-wrapper">
          <el-input
            v-model="keyword"
            placeholder="输入关键词搜索..."
            size="large"
            class="search-input-main"
            @keyup.enter="doSearch(keyword)"
            clearable
          >
            <template #prefix>
              <el-icon :size="20"><Search /></el-icon>
            </template>
            <template #append>
              <el-button
                type="primary"
                :loading="loading"
                :icon="Search"
                @click="doSearch(keyword)"
              >
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <div class="search-body">
      <template v-if="searched">
        <div class="results-header">
          <div class="results-info">
            <h2>
              <span class="icon-badge"><el-icon><Document /></el-icon></span>
              找到 <span class="highlight-count">{{ newsList.length }}</span> 条相关结果
            </h2>
            <el-tag v-if="currentKeyword" type="info" effect="plain" size="large" class="keyword-badge">
              {{ currentKeyword }}
              <el-icon class="clear-icon" @click="clearSearch"><Close /></el-icon>
            </el-tag>
          </div>
        </div>

        <div class="news-grid" v-loading="loading">
          <transition-group name="news-list" tag="div" class="news-row">
            <div
              v-for="news in newsList"
              :key="news.id"
              class="news-item"
            >
              <NewsCard :news="news" @click="goToDetail(news.id)" />
            </div>
          </transition-group>

          <el-empty
            v-if="!loading && newsList.length === 0"
            description="未找到相关新闻，试试其他关键词"
            :image-size="120"
          >
            <el-button type="primary" @click="clearSearch">返回热门搜索</el-button>
          </el-empty>
        </div>
      </template>

      <template v-else>
        <div class="hot-section">
          <div class="section-header">
            <span class="icon-badge"><el-icon :size="22"><TrendCharts /></el-icon></span>
            <h2>热门搜索</h2>
          </div>
          <div class="hot-tags">
            <div
              v-for="tag in hotKeywords"
              :key="tag"
              class="hot-tag"
              @click="searchByKeyword(tag)"
            >
              <span class="tag-rank" v-if="hotKeywords.indexOf(tag) < 3">
                {{ hotKeywords.indexOf(tag) + 1 }}
              </span>
              <span class="tag-text">{{ tag }}</span>
              <el-icon class="tag-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, Document, TrendCharts, ArrowRight, Close } from '@element-plus/icons-vue'
import { searchNews } from '../api/news'
import NewsCard from '../components/NewsCard.vue'

const router = useRouter()
const route = useRoute()
const keyword = ref('')
const currentKeyword = ref('')
const newsList = ref([])
const loading = ref(false)
const searched = ref(false)

const hotKeywords = ['人工智能', '新能源', '世界杯', '科技', '财经', '娱乐', 'GPT', '经济', 'NBA']

const doSearch = async (kw) => {
  const term = typeof kw === 'string' ? kw : keyword.value
  if (!term || !term.trim()) return

  const trimmed = term.trim()
  keyword.value = trimmed
  currentKeyword.value = trimmed
  loading.value = true
  searched.value = true

  try {
    const res = await searchNews(trimmed)
    newsList.value = res.data || []
  } catch (e) {
    console.error(e)
    newsList.value = []
  } finally {
    loading.value = false
  }
}

const searchByKeyword = (tag) => {
  doSearch(tag)
}

const clearSearch = () => {
  keyword.value = ''
  currentKeyword.value = ''
  newsList.value = []
  searched.value = false
}

const goToDetail = (id) => {
  router.push(`/news/${id}`)
}

watch(
  () => route.query.keyword,
  (newKw) => {
    if (newKw && newKw !== currentKeyword.value) {
      doSearch(newKw)
    }
  }
)

onMounted(() => {
  if (route.query.keyword) {
    doSearch(route.query.keyword)
  }
})
</script>

<style scoped>
.search-page {
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 64px);
  background: var(--bg-primary);
}

.search-hero {
  background: linear-gradient(135deg, #8C9A84 0%, #C27B66 100%);
  padding: var(--space-3xl) var(--space-xl);
  position: relative;
  overflow: hidden;
  border-radius: 0 0 var(--radius-lg) var(--radius-lg);
}

.search-hero::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.06) 0%, transparent 70%);
  border-radius: 50%;
}

.search-hero::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.08) 0%, transparent 70%);
  border-radius: 50%;
}

.search-hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
}

.search-title {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 var(--space-xs);
  letter-spacing: 2px;
}

.search-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0 0 var(--space-lg);
}

.search-input-wrapper {
  max-width: 640px;
  margin: 0 auto;
}

.search-input-main :deep(.el-input__wrapper) {
  border-radius: var(--radius-md) 0 0 var(--radius-md) !important;
  box-shadow: 0 0 0 1px var(--border-medium) inset !important;
  background: var(--bg-secondary) !important;
  border: none;
  padding: 6px 16px;
  height: 52px;
}

.search-input-main :deep(.el-input-group__append) {
  border-radius: 0 var(--radius-full) var(--radius-full) 0;
  border: none;
  background: var(--text-primary);
  padding: 0;
}

.search-input-main :deep(.el-input-group__append .el-button) {
  height: 52px;
  border: none;
  background: var(--text-primary);
  color: var(--text-inverse);
  border-radius: 0 var(--radius-full) var(--radius-full) 0;
  padding: 0 28px;
  font-size: 15px;
}

.search-input-main :deep(.el-input-group__append .el-button:hover) {
  background: var(--accent-terracotta);
}

.search-body {
  padding: var(--space-xl);
}

.results-header {
  margin-bottom: var(--space-lg);
}

.results-info {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  flex-wrap: wrap;
}

.results-info h2 {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-family: var(--font-display);
  font-size: 20px;
  color: var(--text-primary);
  margin: 0;
  display: inline-flex;
  border-bottom: 2px solid #C27B66;
  padding-bottom: 4px;
}

.icon-badge {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-md);
  background: #8C9A84;
  color: #fff;
  flex-shrink: 0;
}

.highlight-count {
  color: #C27B66;
  font-weight: 700;
}

.keyword-badge {
  font-size: 14px;
  padding: 6px 12px;
  border-radius: var(--radius-md);
}

.clear-icon {
  margin-left: 6px;
  cursor: pointer;
  font-size: 14px;
}

.clear-icon:hover {
  color: #C27B66;
}

.news-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-lg);
}

.news-item {
  width: 100%;
}

.news-list-enter-active {
  transition: all 0.4s ease;
}

.news-list-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.section-header {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
}

.section-header h2 {
  font-family: var(--font-display);
  font-size: 20px;
  color: var(--text-primary);
  margin: 0;
  display: inline-block;
  border-bottom: 2px solid #C27B66;
  padding-bottom: 4px;
}

.hot-tags {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-md);
}

.hot-tag {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md) var(--space-lg);
  background: var(--bg-elevated);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.25s ease;
}

.hot-tag:hover {
  background: var(--bg-secondary);
  border-color: #C27B66;
  transform: translateX(4px);
  box-shadow: var(--shadow-md);
}

.hot-tag:hover .tag-arrow {
  opacity: 1;
  transform: translateX(0);
  color: #C27B66;
}

.tag-rank {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-md);
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: #C27B66;
  flex-shrink: 0;
}

.hot-tag:nth-child(2) .tag-rank {
  background: #8C9A84;
}

.hot-tag:nth-child(3) .tag-rank {
  background: #C27B66;
}

.tag-text {
  font-size: 15px;
  color: var(--text-primary);
  flex: 1;
}

.tag-arrow {
  color: var(--text-muted);
  font-size: 16px;
  opacity: 0;
  transform: translateX(-8px);
  transition: all 0.25s ease;
}

@media (max-width: 1024px) {
  .news-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .hot-tags {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .search-hero {
    padding: var(--space-xl) var(--space-md);
    border-radius: 0 0 var(--radius-md) var(--radius-md);
  }

  .search-title {
    font-size: 24px;
  }

  .search-body {
    padding: var(--space-md);
  }

  .news-row {
    grid-template-columns: 1fr;
  }

  .hot-tags {
    grid-template-columns: 1fr;
  }

  .results-info {
    flex-direction: column;
    align-items: flex-start;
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