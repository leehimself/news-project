<template>
  <div class="search-page">
    <div class="search-box">
      <el-input
        v-model="keyword"
        placeholder="搜索新闻..."
        size="large"
        @keyup.enter="handleSearch"
        clearable
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>
    
    <div class="search-result" v-if="searched">
      <h3>搜索结果 ({{ newsList.length }} 条)</h3>
      <div class="news-list" v-loading="loading">
        <el-row :gutter="20">
          <el-col :span="8" v-for="news in newsList" :key="news.id">
            <NewsCard :news="news" @click="goToDetail(news.id)" />
          </el-col>
        </el-row>
        <el-empty v-if="!loading && newsList.length === 0" description="未找到相关新闻" />
      </div>
    </div>
    
    <div class="hot-keywords" v-else>
      <h3>热门搜索</h3>
      <el-tag
        v-for="tag in hotKeywords"
        :key="tag"
        class="keyword-tag"
        @click="searchByKeyword(tag)"
      >
        {{ tag }}
      </el-tag>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { searchNews } from '../api/news'
import NewsCard from '../components/NewsCard.vue'

const router = useRouter()
const route = useRoute()
const keyword = ref('')
const newsList = ref([])
const loading = ref(false)
const searched = ref(false)

const hotKeywords = ['人工智能', '新能源', '世界杯', '科技', '财经', '娱乐']

const handleSearch = async () => {
  if (!keyword.value.trim()) return
  
  loading.value = true
  searched.value = true
  try {
    const res = await searchNews(keyword.value)
    newsList.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const searchByKeyword = (tag) => {
  keyword.value = tag
  handleSearch()
}

const goToDetail = (id) => {
  router.push(`/news/${id}`)
}

onMounted(() => {
  if (route.query.keyword) {
    keyword.value = route.query.keyword
    handleSearch()
  }
})
</script>

<style scoped>
.search-page {
  max-width: 1400px;
  margin: 0 auto;
}

.search-box {
  max-width: 600px;
  margin: 0 auto 30px;
}

.search-result h3 {
  margin-bottom: 20px;
  color: #303133;
}

.hot-keywords h3 {
  margin-bottom: 15px;
  color: #909399;
}

.keyword-tag {
  margin-right: 10px;
  margin-bottom: 10px;
  cursor: pointer;
}

.keyword-tag:hover {
  background: #409eff;
  color: #fff;
}
</style>
