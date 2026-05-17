<template>
  <div class="category-page">
    <div class="page-header">
      <el-page-header @back="$router.back()">
        <template #content>
          <span class="title">{{ category?.name || '分类新闻' }}</span>
        </template>
      </el-page-header>
      <p v-if="category?.description" class="page-desc">{{ category.description }}</p>
    </div>
    
    <div class="news-list" v-loading="loading">
      <div class="news-grid">
        <div
          v-for="news in newsList"
          :key="news.id"
          class="news-item"
        >
          <NewsCard :news="news" @click="goToDetail(news.id)" />
        </div>
      </div>
      <el-empty v-if="!loading && newsList.length === 0" description="暂无新闻" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNewsByCategory } from '../api/news'
import { getCategoryById } from '../api/category'
import NewsCard from '../components/NewsCard.vue'

const route = useRoute()
const router = useRouter()
const category = ref(null)
const newsList = ref([])
const loading = ref(false)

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
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--space-2xl) var(--space-xl);
  background: var(--bg-primary);
  min-height: calc(100vh - 64px);
}

.page-header {
  margin-bottom: var(--space-2xl);
  padding-bottom: var(--space-md);
  border-bottom: 1px solid var(--border-light);
}

.page-header :deep(.el-page-header__left) {
  color: var(--text-secondary);
}

.page-header :deep(.el-page-header__title) {
  font-size: 14px;
  color: var(--text-secondary);
}

.page-header :deep(.el-page-header__content) {
  color: var(--text-primary);
}

.title {
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  display: inline-block;
  border-bottom: 2px solid var(--accent-sage);
  padding-bottom: 4px;
}

.page-desc {
  margin: var(--space-sm) 0 0;
  color: var(--text-secondary);
  font-size: 14px;
}

.news-list {
  margin-top: var(--space-xl);
}

.news-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-xl);
}

.news-item {
  width: 100%;
}

@media (max-width: 1024px) {
  .news-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .category-page {
    padding: var(--space-md);
  }

  .news-grid {
    grid-template-columns: 1fr;
  }

  .title {
    font-size: 18px;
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
