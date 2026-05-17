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
              <el-icon><Document /></el-icon>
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
            <el-icon :size="22" class="section-icon"><TrendCharts /></el-icon>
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
}

.search-hero {
  background: linear-gradient(135deg, #2b3a67 0%, #1a2744 40%, #1e3a5f 100%);
  padding: 60px 40px 50px;
  position: relative;
  overflow: hidden;
}

.search-hero::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.08) 0%, transparent 70%);
  border-radius: 50%;
}

.search-hero::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(245, 108, 108, 0.06) 0%, transparent 70%);
  border-radius: 50%;
}

.search-hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
}

.search-title {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 10px;
  letter-spacing: 2px;
}

.search-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 32px;
}

.search-input-wrapper {
  max-width: 640px;
  margin: 0 auto;
}

.search-input-main :deep(.el-input__wrapper) {
  border-radius: 24px 0 0 24px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  padding: 6px 16px;
  height: 52px;
}

.search-input-main :deep(.el-input-group__append) {
  border-radius: 0 24px 24px 0;
  border: none;
  background: #409eff;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  padding: 0;
}

.search-input-main :deep(.el-input-group__append .el-button) {
  height: 52px;
  border: none;
  background: #409eff;
  border-radius: 0 24px 24px 0;
  padding: 0 28px;
  font-size: 15px;
  color: #fff;
}

.search-input-main :deep(.el-input-group__append .el-button:hover) {
  background: #337ecc;
}

.search-body {
  padding: 40px;
}

.results-header {
  margin-bottom: 30px;
}

.results-info {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.results-info h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  color: #303133;
  margin: 0;
}

.highlight-count {
  color: #409eff;
  font-weight: 700;
}

.keyword-badge {
  font-size: 14px;
  padding: 6px 12px;
}

.clear-icon {
  margin-left: 6px;
  cursor: pointer;
  font-size: 14px;
}

.clear-icon:hover {
  color: #f56c6c;
}

.news-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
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
  gap: 10px;
  margin-bottom: 24px;
}

.section-header h2 {
  font-size: 20px;
  color: #303133;
  margin: 0;
}

.section-icon {
  color: #f56c6c;
}

.hot-tags {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.hot-tag {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.25s ease;
  border: 1px solid #f0f0f0;
}

.hot-tag:hover {
  background: #f0f7ff;
  border-color: #409eff;
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.12);
}

.hot-tag:hover .tag-arrow {
  opacity: 1;
  transform: translateX(0);
}

.tag-rank {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #ff6b6b, #ff8e53);
  flex-shrink: 0;
}

.hot-tag:nth-child(2) .tag-rank {
  background: linear-gradient(135deg, #ff8e53, #ffa94d);
}

.hot-tag:nth-child(3) .tag-rank {
  background: linear-gradient(135deg, #ffa94d, #ffd43b);
}

.tag-text {
  font-size: 15px;
  color: #303133;
  flex: 1;
}

.tag-arrow {
  color: #c0c4cc;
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
    padding: 40px 20px 32px;
  }

  .search-title {
    font-size: 24px;
  }

  .search-body {
    padding: 20px;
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
}
</style>
