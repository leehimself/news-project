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
        <div v-if="searchHistory.length > 0 && !searched" class="search-history">
          <span class="history-label">最近搜索</span>
          <div class="history-tags">
            <el-tag
              v-for="tag in searchHistory"
              :key="tag"
              size="small"
              class="history-tag"
              @click="searchByKeyword(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>

    <div class="search-body">
      <template v-if="searched">
        <div class="results-layout">
          <div class="results-main">
            <div class="results-header">
              <div class="results-info">
                <h2>
                  <span class="icon-badge"><el-icon><Document /></el-icon></span>
                  找到 <span class="highlight-count">{{ filteredNewsList.length }}</span> 条关于'{{ currentKeyword }}'的结果
                </h2>
                <el-tag v-if="currentKeyword" type="info" effect="plain" size="large" class="keyword-badge">
                  {{ currentKeyword }}
                  <el-icon class="clear-icon" @click="clearSearch"><Close /></el-icon>
                </el-tag>
              </div>
            </div>

            <div class="timeline-results" v-loading="loading">
              <Timeline v-if="filteredNewsList.length > 0" :items="filteredNewsList" dateField="publishTime">
                <template #default="{ items }">
                  <div v-for="news in items" :key="news.id" class="news-item">
                    <NewsCard :news="news" @click="goToDetail(news.id)" />
                  </div>
                </template>
              </Timeline>

              <div v-else-if="!loading && filteredNewsList.length === 0" class="no-results">
                <el-empty description="未找到相关内容" :image-size="120" />
                <p class="no-results-hint">猜你想搜：</p>
                <div class="guess-tags">
                  <el-tag
                    v-for="tag in hotKeywords.slice(0, 5)"
                    :key="tag"
                    class="guess-tag"
                    @click="searchByKeyword(tag)"
                  >
                    {{ tag }}
                  </el-tag>
                </div>
                <div class="popular-recommend" v-if="popularRecommendations.length">
                  <h3>热门推荐</h3>
                  <div class="popular-grid">
                    <NewsCard
                      v-for="news in popularRecommendations"
                      :key="news.id"
                      :news="news"
                      @click="goToDetail(news.id)"
                    />
                  </div>
                </div>
                <div class="no-results-action">
                  <el-button type="primary" @click="clearSearch">返回热门搜索</el-button>
                </div>
              </div>
            </div>
          </div>

          <aside class="results-sidebar">
            <div class="sidebar-section filters-section">
              <h3 class="sidebar-title">
                <el-icon><Filter /></el-icon> 筛选
              </h3>
              <div class="filter-group">
                <label>分类</label>
                <el-select v-model="filterCategory" placeholder="全部分类" size="small" style="width: 100%">
                  <el-option label="全部分类" value="" />
                  <el-option label="科技" value="科技" />
                  <el-option label="财经" value="财经" />
                  <el-option label="体育" value="体育" />
                  <el-option label="娱乐" value="娱乐" />
                  <el-option label="国际" value="国际" />
                </el-select>
              </div>
              <div class="filter-group">
                <label>时间</label>
                <el-radio-group v-model="filterTime" size="small">
                  <el-radio-button label="">全部</el-radio-button>
                  <el-radio-button label="1d">1天内</el-radio-button>
                  <el-radio-button label="1w">1周内</el-radio-button>
                  <el-radio-button label="1m">1月内</el-radio-button>
                  <el-radio-button label="1y">1年内</el-radio-button>
                </el-radio-group>
              </div>
              <div class="filter-group">
                <label>排序</label>
                <el-radio-group v-model="sortOrder" size="small">
                  <el-radio-button label="relevance">相关度</el-radio-button>
                  <el-radio-button label="time">时间</el-radio-button>
                  <el-radio-button label="hot">热度</el-radio-button>
                </el-radio-group>
              </div>
            </div>

            <div class="sidebar-section hot-section">
              <h3 class="sidebar-title">
                <el-icon><TrendCharts /></el-icon> 热门趋势
              </h3>
              <div class="hot-list">
                <div
                  v-for="(tag, index) in hotKeywords.slice(0, 10)"
                  :key="tag"
                  class="hot-list-item"
                  @click="searchByKeyword(tag)"
                >
                  <span class="hot-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
                  <span class="hot-text">{{ tag }}</span>
                  <el-icon class="hot-arrow"><ArrowRight /></el-icon>
                </div>
              </div>
            </div>
          </aside>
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
import { ref, watch, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, Document, TrendCharts, ArrowRight, Close, Filter } from '@element-plus/icons-vue'
import { searchNews, getHotNews } from '../api/news'
import NewsCard from '../components/NewsCard.vue'
import Timeline from '../components/Timeline.vue'

const router = useRouter()
const route = useRoute()
const keyword = ref('')
const currentKeyword = ref('')
const newsList = ref([])
const loading = ref(false)
const searched = ref(false)

const filterCategory = ref('')
const filterTime = ref('')
const sortOrder = ref('relevance')
const popularRecommendations = ref([])
const searchHistory = ref([])

const hotKeywords = ['人工智能', '新能源', '世界杯', '科技', '财经', '娱乐', 'GPT', '经济', 'NBA']

const loadSearchHistory = () => {
  try {
    const raw = localStorage.getItem('searchHistory')
    if (raw) searchHistory.value = JSON.parse(raw)
  } catch (e) {
    searchHistory.value = []
  }
}

const saveSearchHistory = () => {
  try {
    localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))
  } catch (e) {}
}

const addToHistory = (term) => {
  if (!term) return
  const idx = searchHistory.value.indexOf(term)
  if (idx > -1) searchHistory.value.splice(idx, 1)
  searchHistory.value.unshift(term)
  if (searchHistory.value.length > 8) searchHistory.value.pop()
  saveSearchHistory()
}

const loadPopularRecommendations = async () => {
  try {
    const res = await getHotNews(6)
    popularRecommendations.value = res.data || []
  } catch (e) {
    popularRecommendations.value = []
  }
}

const filteredNewsList = computed(() => {
  let list = [...newsList.value]
  if (filterCategory.value) {
    list = list.filter(n => n.category === filterCategory.value || (n.tags && n.tags.includes(filterCategory.value)))
  }
  if (filterTime.value) {
    const now = Date.now()
    const msMap = { '1d': 86400000, '1w': 604800000, '1m': 2592000000, '1y': 31536000000 }
    const ms = msMap[filterTime.value] || 0
    if (ms) {
      list = list.filter(n => {
        const t = n.publishTime || n.createTime
        if (!t) return false
        return now - new Date(t).getTime() <= ms
      })
    }
  }
  if (sortOrder.value === 'time') {
    list.sort((a, b) => new Date(b.publishTime || b.createTime || 0) - new Date(a.publishTime || a.createTime || 0))
  } else if (sortOrder.value === 'hot') {
    list.sort((a, b) => (b.readCount || b.likeCount || 0) - (a.readCount || a.likeCount || 0))
  }
  return list
})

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
    addToHistory(trimmed)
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
  filterCategory.value = ''
  filterTime.value = ''
  sortOrder.value = 'relevance'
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
  loadSearchHistory()
  loadPopularRecommendations()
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

.search-history {
  margin-top: var(--space-md);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-sm);
  flex-wrap: wrap;
}

.history-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.history-tags {
  display: flex;
  gap: var(--space-xs);
  flex-wrap: wrap;
}

.history-tag {
  cursor: pointer;
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
  border: none;
}

.history-tag:hover {
  background: rgba(255, 255, 255, 0.3);
}

.search-body {
  padding: var(--space-xl);
}

.results-layout {
  display: flex;
  gap: var(--space-xl);
}

.results-main {
  flex: 0 0 70%;
  max-width: 70%;
}

.results-sidebar {
  flex: 0 0 30%;
  max-width: 30%;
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
  display: inline-flex;
  align-items: center;
  gap: var(--space-sm);
  font-family: var(--font-display);
  font-size: 20px;
  color: var(--text-primary);
  margin: 0;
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

.timeline-results {
  min-height: 200px;
}

.no-results {
  text-align: center;
  padding: var(--space-2xl) 0;
}

.no-results-hint {
  font-size: 14px;
  color: var(--text-muted);
  margin: var(--space-md) 0 var(--space-sm);
}

.guess-tags {
  display: flex;
  justify-content: center;
  gap: var(--space-sm);
  flex-wrap: wrap;
  margin-bottom: var(--space-lg);
}

.guess-tag {
  cursor: pointer;
}

.popular-recommend {
  margin-bottom: var(--space-xl);
}

.popular-recommend h3 {
  font-family: var(--font-display);
  font-size: 16px;
  color: var(--text-primary);
  margin-bottom: var(--space-md);
  text-align: left;
}

.popular-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

.sidebar-section {
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  margin-bottom: var(--space-lg);
  box-shadow: var(--shadow-sm);
}

.sidebar-title {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-family: var(--font-display);
  font-size: 16px;
  color: var(--text-primary);
  margin: 0 0 var(--space-md);
  border-bottom: 2px solid #C27B66;
  padding-bottom: 4px;
}

.filter-group {
  margin-bottom: var(--space-md);
}

.filter-group label {
  display: block;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: var(--space-xs);
}

.hot-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.hot-list-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--space-md);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s ease;
}

.hot-list-item:hover {
  background: var(--bg-secondary);
}

.hot-rank {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 700;
  color: var(--text-muted);
  background: var(--bg-secondary);
  flex-shrink: 0;
}

.hot-rank.top {
  color: #fff;
  background: #C27B66;
}

.hot-text {
  flex: 1;
  font-size: 14px;
  color: var(--text-primary);
}

.hot-arrow {
  color: var(--text-muted);
  font-size: 14px;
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
  .results-layout {
    flex-direction: column;
  }
  .results-main,
  .results-sidebar {
    flex: 0 0 100%;
    max-width: 100%;
  }
  .popular-grid {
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

  .hot-tags {
    grid-template-columns: 1fr;
  }

  .results-info {
    flex-direction: column;
    align-items: flex-start;
  }

  .popular-grid {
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
