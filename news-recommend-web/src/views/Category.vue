<template>
  <div class="category-page">
    <el-page-header @back="$router.back()">
      <template #content>
        <span class="title">{{ category?.name || '分类新闻' }}</span>
      </template>
    </el-page-header>
    
    <div class="news-list" v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="8" v-for="news in newsList" :key="news.id">
          <NewsCard :news="news" @click="goToDetail(news.id)" />
        </el-col>
      </el-row>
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
}

.title {
  font-size: 18px;
  font-weight: bold;
}

.news-list {
  margin-top: 20px;
}
</style>
