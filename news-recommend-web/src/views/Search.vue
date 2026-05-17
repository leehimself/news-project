<template>
  <div class="search-page">
    <!-- ===== Hero ===== -->
    <div class="search-hero">
      <!-- 背景图 + 遮罩 -->
      <div class="hero-bg">
        <img
          src="https://images.unsplash.com/photo-1504711434969-e33886168f5c?w=1600&auto=format&fit=crop&q=80"
          class="hero-bg-img"
          alt=""
        />
        <div class="hero-overlay"></div>
      </div>

      <!-- 杂志装饰元素 -->
      <div class="hero-deco">
        <span class="deco-quote">"</span>
        <span class="deco-vertical">发现世界</span>
        <span class="deco-page">02</span>
      </div>

      <div class="search-hero-content">
        <div class="hero-label">SEARCH</div>
        <h1 class="search-title">探索热点资讯</h1>
        <p class="search-subtitle">在数万篇文章中找到你感兴趣的内容</p>

        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="keyword"
            placeholder="输入关键词搜索..."
            size="large"
            class="search-input-main"
            @keyup.enter="doSearch(keyword)"
            clearable
          >
            <template #prefix>
              <el-icon :size="18"><Search /></el-icon>
            </template>
          </el-input>
          <button class="search-btn" :disabled="loading" @click="doSearch(keyword)">
            <el-icon v-if="!loading" :size="18"><Search /></el-icon>
            <span v-else class="btn-loading"></span>
            <span>搜索</span>
          </button>
        </div>

        <!-- 搜索历史 -->
        <div v-if="searchHistory.length > 0 && !searched" class="search-history">
          <span class="history-label">最近搜索</span>
          <div class="history-chips">
            <span
              v-for="tag in searchHistory.slice(0, 6)"
              :key="tag"
              class="history-chip"
              @click="searchByKeyword(tag)"
            >
              {{ tag }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== 未搜索状态：丰富内容 ===== -->
    <div v-if="!searched" class="search-explore">
      <!-- 热门搜索 — 打破对称网格 -->
      <div class="explore-section">
        <div class="section-header-row">
          <div class="section-title-group">
            <span class="section-number">01</span>
            <h2>热门搜索</h2>
          </div>
          <WavyDivider class="section-wave" />
        </div>

        <div class="hot-tags-asymmetric">
          <!-- Top 3 大号 featured -->
          <div class="hot-featured-row">
            <div
              v-for="(tag, i) in hotKeywords.slice(0, 3)"
              :key="tag"
              class="hot-featured"
              :class="`featured-${i + 1}`"
              @click="searchByKeyword(tag)"
            >
              <span class="featured-rank">{{ String(i + 1).padStart(2, '0') }}</span>
              <span class="featured-name">{{ tag }}</span>
              <el-icon class="featured-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
          <!-- 其余标签 — 不规则标签云 -->
          <div class="hot-cloud">
            <span
              v-for="(tag, i) in hotKeywords.slice(3)"
              :key="tag"
              class="hot-cloud-tag"
              :class="`cloud-rotate-${(i % 4) + 1}`"
              @click="searchByKeyword(tag)"
            >
              {{ tag }}
            </span>
          </div>
        </div>
      </div>

      <!-- 编辑推荐 — 在未搜索时展示文章 -->
      <div class="explore-section">
        <div class="section-header-row">
          <div class="section-title-group">
            <span class="section-number">02</span>
            <h2>编辑推荐</h2>
          </div>
          <WavyDivider class="section-wave" />
        </div>
        <div class="editor-picks-row">
          <div
            v-for="news in editorPicks"
            :key="news.id"
            class="editor-pick-card"
            @click="goToDetail(news.id)"
          >
            <div class="pick-img-wrap">
              <img :src="news.coverImage || getDefaultCover(news.id)" />
            </div>
            <div class="pick-info">
              <span class="pick-cat">{{ news.categoryName }}</span>
              <h4>{{ news.title }}</h4>
              <p>{{ stripHtml(news.summary) }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 分类快捷入口 -->
      <div class="explore-section">
        <div class="section-header-row">
          <div class="section-title-group">
            <span class="section-number">03</span>
            <h2>按分类浏览</h2>
          </div>
          <WavyDivider class="section-wave" />
        </div>
        <div class="cat-browse-row">
          <div
            v-for="cat in categories"
            :key="cat.id"
            class="cat-browse-item"
            @click="$router.push(`/category/${cat.id}`)"
          >
            <div class="cat-browse-img">
              <img :src="getDefaultCover(cat.id)" />
            </div>
            <span class="cat-browse-name">{{ cat.name }}</span>
            <span class="cat-browse-count">{{ cat.count || 0 }} 篇</span>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== 已搜索状态 ===== -->
    <div v-else class="search-body">
      <div class="results-layout">
        <div class="results-main">
          <!-- 结果头部 -->
          <div class="results-header">
            <div class="results-info">
              <h2>
                <span class="results-count">{{ filteredNewsList.length }}</span>
                <span class="results-label">条关于</span>
                <span class="results-keyword">"{{ currentKeyword }}"</span>
                <span class="results-label">的结果</span>
              </h2>
              <button class="clear-search-btn" @click="clearSearch">
                <el-icon><Close /></el-icon>
                清除搜索
              </button>
            </div>
          </div>

          <!-- 时间线结果 -->
          <div class="timeline-results" v-loading="loading">
            <Timeline
              v-if="filteredNewsList.length > 0"
              :items="filteredNewsList"
              dateField="publishTime"
            >
              <template #default="{ items }">
                <div v-for="news in items" :key="news.id" class="news-item">
                  <NewsCard :news="news" @click="goToDetail(news.id)" />
                </div>
              </template>
            </Timeline>

            <div v-else-if="!loading" class="no-results">
              <el-empty description="未找到相关内容" :image-size="120" />
              <p class="no-results-hint">猜你想搜</p>
              <div class="guess-cloud">
                <span
                  v-for="tag in hotKeywords.slice(0, 5)"
                  :key="tag"
                  class="guess-tag"
                  @click="searchByKeyword(tag)"
                >
                  {{ tag }}
                </span>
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
            </div>
          </div>
        </div>

        <!-- 侧边栏 -->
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
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, TrendCharts, ArrowRight, Close, Filter } from '@element-plus/icons-vue'
import { searchNews, getHotNews, getNewsList } from '../api/news'
import { getCategoryList } from '../api/category'
import NewsCard from '../components/NewsCard.vue'
import Timeline from '../components/Timeline.vue'
import WavyDivider from '../components/WavyDivider.vue'
import { stripHtml } from '../utils/formatters'
import { getDefaultCover } from '../constants/categories'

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
const editorPicks = ref([])
const categories = ref([])

const hotKeywords = ['人工智能', '新能源', '世界杯', '科技', '财经', '娱乐', 'GPT', '经济', 'NBA']

const loadSearchHistory = () => {
  try {
    const raw = localStorage.getItem('searchHistory')
    if (raw) searchHistory.value = JSON.parse(raw)
  } catch (e) { searchHistory.value = [] }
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
  } catch (e) { popularRecommendations.value = [] }
}

const loadEditorPicks = async () => {
  try {
    const res = await getNewsList()
    editorPicks.value = (res.data || []).slice(0, 4)
  } catch (e) { editorPicks.value = [] }
}

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {
    categories.value = [
      { id: 1, name: '科技', count: 128 },
      { id: 2, name: '财经', count: 96 },
      { id: 3, name: '体育', count: 84 },
      { id: 4, name: '娱乐', count: 72 },
      { id: 5, name: '国际', count: 65 },
    ]
  }
}

const filteredNewsList = computed(() => {
  let list = [...newsList.value]
  if (filterCategory.value) {
    list = list.filter(n => n.categoryName === filterCategory.value)
  }
  if (filterTime.value) {
    const now = Date.now()
    const msMap = { '1d': 86400000, '1w': 604800000, '1m': 2592000000 }
    const ms = msMap[filterTime.value] || 0
    if (ms) {
      list = list.filter(n => {
        const t = n.publishTime
        if (!t) return false
        return now - new Date(t).getTime() <= ms
      })
    }
  }
  if (sortOrder.value === 'time') {
    list.sort((a, b) => new Date(b.publishTime || 0) - new Date(a.publishTime || 0))
  } else if (sortOrder.value === 'hot') {
    list.sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0))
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

const searchByKeyword = (tag) => { doSearch(tag) }

const clearSearch = () => {
  keyword.value = ''
  currentKeyword.value = ''
  newsList.value = []
  searched.value = false
  filterCategory.value = ''
  filterTime.value = ''
  sortOrder.value = 'relevance'
}

const goToDetail = (id) => { router.push(`/news/${id}`) }

watch(() => route.query.keyword, (newKw) => {
  if (newKw && newKw !== currentKeyword.value) doSearch(newKw)
})

onMounted(() => {
  loadSearchHistory()
  loadPopularRecommendations()
  loadEditorPicks()
  loadCategories()
  if (route.query.keyword) doSearch(route.query.keyword)
})
</script>

<style scoped>
/* ===== Hero ===== */
.search-hero {
  position: relative;
  padding: var(--space-3xl) var(--space-xl);
  overflow: hidden;
  border-radius: 0 0 var(--radius-lg) var(--radius-lg);
  min-height: 380px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-bg {
  position: absolute; inset: 0;
  z-index: 0;
}
.hero-bg-img {
  width: 100%; height: 100%; object-fit: cover;
  filter: saturate(0.7) contrast(1.1);
}
.hero-overlay {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, rgba(26,36,32,0.82) 0%, rgba(45,58,49,0.75) 50%, rgba(140,154,132,0.6) 100%);
}

.hero-deco {
  position: absolute; inset: 0; z-index: 1; pointer-events: none;
}
.deco-quote {
  position: absolute; top: 24px; left: 32px;
  font-family: var(--font-display); font-size: 140px; line-height: 1;
  color: rgba(255,255,255,0.06);
}
.deco-vertical {
  position: absolute; top: 50%; right: 32px; transform: translateY(-50%);
  writing-mode: vertical-rl; letter-spacing: 0.3em;
  font-size: 14px; color: rgba(255,255,255,0.25);
  font-family: var(--font-display); font-style: italic;
}
.deco-page {
  position: absolute; bottom: 24px; right: 32px;
  font-family: var(--font-mono); font-size: 12px;
  color: rgba(255,255,255,0.3);
}

.search-hero-content {
  position: relative; z-index: 2;
  text-align: center; max-width: 680px; width: 100%;
}

.hero-label {
  font-family: var(--font-mono); font-size: 11px;
  letter-spacing: 0.25em; color: rgba(255,255,255,0.5);
  margin-bottom: var(--space-sm);
}

.search-title {
  font-family: var(--font-display);
  font-size: 42px; font-weight: 700;
  color: #fff; margin: 0 0 var(--space-xs);
  letter-spacing: 1px;
}

.search-subtitle {
  font-size: 15px; color: rgba(255,255,255,0.65);
  margin: 0 0 var(--space-xl);
}

/* 搜索框 */
.search-box {
  display: flex; gap: 0; max-width: 560px; margin: 0 auto;
  background: var(--bg-secondary);
  border-radius: var(--radius-full);
  padding: 5px; box-shadow: 0 8px 32px rgba(0,0,0,0.15);
}
.search-input-main { flex: 1; }
.search-input-main :deep(.el-input__wrapper) {
  border-radius: var(--radius-full) !important;
  box-shadow: none !important; background: transparent !important;
  padding: 0 20px; height: 48px;
}
.search-input-main :deep(.el-input__inner) {
  font-size: 15px; color: var(--text-primary);
}
.search-btn {
  display: flex; align-items: center; gap: 6px;
  padding: 0 28px; height: 48px;
  background: var(--text-primary); color: var(--text-inverse);
  border: none; border-radius: var(--radius-full);
  font-size: 15px; font-weight: 600; cursor: pointer;
  transition: all 0.3s ease; flex-shrink: 0;
}
.search-btn:hover { background: var(--accent-terracotta); }
.search-btn:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-loading {
  width: 16px; height: 16px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: #fff; border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* 搜索历史 */
.search-history {
  margin-top: var(--space-lg);
  display: flex; align-items: center; justify-content: center;
  gap: var(--space-sm); flex-wrap: wrap;
}
.history-label {
  font-size: 12px; color: rgba(255,255,255,0.6);
  font-family: var(--font-mono); letter-spacing: 0.05em;
}
.history-chips {
  display: flex; gap: 8px; flex-wrap: wrap;
}
.history-chip {
  font-size: 13px; padding: 5px 14px;
  background: rgba(255,255,255,0.12); color: rgba(255,255,255,0.9);
  border-radius: var(--radius-full); cursor: pointer;
  transition: all 0.2s ease; backdrop-filter: blur(4px);
}
.history-chip:hover {
  background: rgba(255,255,255,0.25); color: #fff;
}

/* ===== Explore Section (未搜索状态) ===== */
.search-explore {
  max-width: 1200px; margin: 0 auto;
  padding: var(--space-2xl) var(--space-xl);
}

.explore-section { margin-bottom: var(--space-3xl); }

.section-header-row {
  display: flex; align-items: center; gap: var(--space-md);
  margin-bottom: var(--space-xl);
}
.section-title-group {
  display: flex; align-items: baseline; gap: var(--space-sm);
  flex-shrink: 0;
}
.section-number {
  font-family: var(--font-mono); font-size: 13px;
  color: var(--accent-terracotta); font-weight: 600;
}
.section-title-group h2 {
  font-family: var(--font-display); font-size: 22px;
  font-weight: 600; color: var(--text-primary); margin: 0;
}
.section-wave { flex: 1; max-width: 200px; opacity: 0.4; }

/* 热门搜索 — 非对称布局 */
.hot-tags-asymmetric { display: flex; flex-direction: column; gap: var(--space-lg); }

.hot-featured-row {
  display: grid;
  grid-template-columns: 1.2fr 1fr 0.9fr;
  gap: var(--space-md);
}
.hot-featured {
  display: flex; align-items: center; gap: var(--space-md);
  padding: var(--space-lg) var(--space-xl);
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  cursor: pointer; transition: all 0.3s ease;
  position: relative; overflow: hidden;
}
.hot-featured::before {
  content: ''; position: absolute; left: 0; top: 0; bottom: 0; width: 4px;
  background: var(--accent-terracotta); opacity: 0;
  transition: opacity 0.3s;
}
.hot-featured:hover::before { opacity: 1; }
.hot-featured:hover {
  transform: translateX(6px); box-shadow: var(--shadow-md);
  border-color: var(--accent-terracotta);
}
.featured-rank {
  font-family: var(--font-mono); font-size: 28px; font-weight: 700;
  color: var(--border-medium); line-height: 1;
}
.hot-featured.featured-1 .featured-rank { color: var(--accent-terracotta); }
.hot-featured.featured-2 .featured-rank { color: var(--accent-sage); }
.hot-featured.featured-3 .featured-rank { color: var(--text-muted); }
.featured-name {
  flex: 1; font-size: 17px; font-weight: 600; color: var(--text-primary);
}
.featured-arrow {
  color: var(--text-muted); font-size: 16px;
  opacity: 0; transform: translateX(-8px); transition: all 0.25s;
}
.hot-featured:hover .featured-arrow { opacity: 1; transform: translateX(0); color: var(--accent-terracotta); }

.hot-cloud {
  display: flex; flex-wrap: wrap; gap: 10px; padding: 4px;
}
.hot-cloud-tag {
  font-family: var(--font-display); font-style: italic;
  font-size: 14px; padding: 7px 18px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  cursor: pointer; transition: all 0.25s ease;
  color: var(--text-secondary);
}
.hot-cloud-tag:hover {
  background: var(--bg-secondary);
  border-color: var(--accent-terracotta); color: var(--accent-terracotta);
  transform: scale(1.05) rotate(0deg) !important;
}
.cloud-rotate-1 { transform: rotate(-1.5deg); }
.cloud-rotate-2 { transform: rotate(1.2deg); }
.cloud-rotate-3 { transform: rotate(-0.8deg); }
.cloud-rotate-4 { transform: rotate(1.5deg); }

/* 编辑推荐 */
.editor-picks-row {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  grid-template-rows: 1fr 1fr;
  gap: var(--space-md);
}
.editor-pick-card {
  cursor: pointer; display: flex; gap: var(--space-md);
  background: var(--bg-elevated);
  border: 1px solid var(--border-light); border-radius: var(--radius-lg);
  overflow: hidden; transition: all 0.35s ease;
}
.editor-pick-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-md); }
.editor-pick-card:first-child {
  grid-row: 1 / 3; flex-direction: column;
}
.editor-pick-card:first-child .pick-img-wrap {
  aspect-ratio: 16 / 10; flex: none;
}
.editor-pick-card:not(:first-child) {
  flex-direction: row; align-items: center;
}
.editor-pick-card:not(:first-child) .pick-img-wrap {
  width: 140px; height: 100px; flex-shrink: 0;
}
.pick-img-wrap { overflow: hidden; position: relative; }
.pick-img-wrap img {
  width: 100%; height: 100%; object-fit: cover;
  transition: transform 0.6s ease;
}
.editor-pick-card:hover .pick-img-wrap img { transform: scale(1.08); }
.pick-info { padding: var(--space-md); flex: 1; min-width: 0; display: flex; flex-direction: column; justify-content: center; }
.pick-cat {
  font-size: 11px; font-weight: 600; letter-spacing: 0.08em;
  text-transform: uppercase; color: var(--accent-terracotta); margin-bottom: 4px;
}
.pick-info h4 {
  font-family: var(--font-display); font-size: 15px; font-weight: 600;
  color: var(--text-primary); margin: 0 0 6px; line-height: 1.4;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.editor-pick-card:first-child .pick-info h4 { font-size: 18px; }
.pick-info p {
  font-size: 12px; color: var(--text-muted); margin: 0;
  line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2;
  -webkit-box-orient: vertical; overflow: hidden;
}

/* 分类浏览 */
.cat-browse-row {
  display: flex; gap: var(--space-md);
  overflow-x: auto; padding-bottom: var(--space-sm);
}
.cat-browse-item {
  flex: 0 0 160px; cursor: pointer; text-align: center;
  transition: transform 0.3s ease;
}
.cat-browse-item:hover { transform: translateY(-6px); }
.cat-browse-img {
  width: 100%; aspect-ratio: 1; border-radius: var(--radius-lg);
  overflow: hidden; margin-bottom: var(--space-sm);
  position: relative;
}
.cat-browse-img::after {
  content: ''; position: absolute; inset: 0;
  background: linear-gradient(to top, rgba(26,36,32,0.6) 0%, transparent 50%);
  opacity: 0; transition: opacity 0.3s;
}
.cat-browse-item:hover .cat-browse-img::after { opacity: 1; }
.cat-browse-img img { width: 100%; height: 100%; object-fit: cover; }
.cat-browse-name { font-size: 14px; font-weight: 600; color: var(--text-primary); display: block; }
.cat-browse-count { font-size: 12px; color: var(--text-muted); }

/* ===== 已搜索状态 ===== */
.search-body {
  max-width: 1200px; margin: 0 auto;
  padding: var(--space-xl);
}

.results-layout { display: flex; gap: var(--space-xl); }
.results-main { flex: 0 0 68%; max-width: 68%; }
.results-sidebar { flex: 0 0 32%; max-width: 32%; }

.results-header { margin-bottom: var(--space-lg); }
.results-info {
  display: flex; align-items: center; justify-content: space-between;
  flex-wrap: wrap; gap: var(--space-sm);
}
.results-info h2 { margin: 0; font-family: var(--font-body); font-size: 16px; color: var(--text-secondary); font-weight: 400; }
.results-count { font-family: var(--font-mono); font-size: 24px; font-weight: 700; color: var(--accent-terracotta); }
.results-keyword { color: var(--text-primary); font-weight: 600; }
.clear-search-btn {
  display: flex; align-items: center; gap: 4px;
  padding: 6px 14px; background: transparent;
  border: 1px solid var(--border-light); border-radius: var(--radius-full);
  font-size: 13px; color: var(--text-muted); cursor: pointer;
  transition: all 0.2s;
}
.clear-search-btn:hover { border-color: var(--accent-terracotta); color: var(--accent-terracotta); }

.timeline-results { min-height: 200px; }

.no-results { text-align: center; padding: var(--space-2xl) 0; }
.no-results-hint { font-size: 14px; color: var(--text-muted); margin: var(--space-md) 0 var(--space-sm); }
.guess-cloud {
  display: flex; justify-content: center; gap: var(--space-sm); flex-wrap: wrap; margin-bottom: var(--space-lg);
}
.guess-tag {
  font-family: var(--font-display); font-style: italic; font-size: 14px;
  padding: 6px 16px; background: var(--bg-elevated);
  border: 1px solid var(--border-light); cursor: pointer; transition: all 0.25s;
  color: var(--text-secondary);
}
.guess-tag:hover { background: var(--bg-secondary); border-color: var(--accent-terracotta); color: var(--accent-terracotta); transform: scale(1.05); }

.popular-recommend { margin-bottom: var(--space-xl); }
.popular-recommend h3 {
  font-family: var(--font-display); font-size: 16px; color: var(--text-primary);
  margin-bottom: var(--space-md); text-align: left;
}
.popular-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: var(--space-md); margin-bottom: var(--space-lg); }

.sidebar-section {
  background: var(--bg-elevated); border-radius: var(--radius-lg);
  padding: var(--space-lg); margin-bottom: var(--space-lg); box-shadow: var(--shadow-sm);
}
.sidebar-title {
  display: flex; align-items: center; gap: var(--space-sm);
  font-family: var(--font-display); font-size: 16px;
  color: var(--text-primary); margin: 0 0 var(--space-md);
  border-bottom: 2px solid var(--accent-terracotta); padding-bottom: 4px;
}
.filter-group { margin-bottom: var(--space-md); }
.filter-group label { display: block; font-size: 12px; color: var(--text-muted); margin-bottom: var(--space-xs); }

.hot-list { display: flex; flex-direction: column; gap: var(--space-sm); }
.hot-list-item {
  display: flex; align-items: center; gap: var(--space-sm);
  padding: var(--space-sm) var(--space-md); border-radius: var(--radius-md);
  cursor: pointer; transition: all 0.2s ease;
}
.hot-list-item:hover { background: var(--bg-secondary); }
.hot-rank {
  width: 24px; height: 24px; display: flex; align-items: center; justify-content: center;
  border-radius: var(--radius-sm); font-size: 12px; font-weight: 700;
  color: var(--text-muted); background: var(--bg-secondary); flex-shrink: 0;
}
.hot-rank.top { color: #fff; background: var(--accent-terracotta); }
.hot-text { flex: 1; font-size: 14px; color: var(--text-primary); }
.hot-arrow { color: var(--text-muted); font-size: 14px; }

/* ===== 响应式 ===== */
@media (max-width: 1024px) {
  .results-layout { flex-direction: column; }
  .results-main, .results-sidebar { flex: 0 0 100%; max-width: 100%; }
  .editor-picks-row { grid-template-columns: 1fr 1fr; }
  .editor-pick-card:first-child { grid-row: auto; flex-direction: row; }
  .editor-pick-card:first-child .pick-img-wrap { aspect-ratio: auto; width: 140px; height: 100px; }
  .hot-featured-row { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .search-hero { padding: var(--space-xl) var(--space-md); min-height: 300px; }
  .search-title { font-size: 28px; }
  .deco-quote { font-size: 80px; }
  .search-box { flex-direction: column; border-radius: var(--radius-lg); padding: 8px; }
  .search-btn { width: 100%; justify-content: center; border-radius: var(--radius-lg); }
  .search-explore { padding: var(--space-lg) var(--space-md); }
  .editor-picks-row { grid-template-columns: 1fr; }
  .editor-pick-card, .editor-pick-card:first-child { flex-direction: column; }
  .editor-pick-card:not(:first-child) .pick-img-wrap, .editor-pick-card:first-child .pick-img-wrap { width: 100%; aspect-ratio: 16/10; height: auto; }
  .cat-browse-row { gap: var(--space-sm); }
  .cat-browse-item { flex: 0 0 120px; }
  .search-body { padding: var(--space-md); }
  .popular-grid { grid-template-columns: 1fr; }
  .section-header-row { flex-wrap: wrap; }
  .section-wave { display: none; }
}
</style>
