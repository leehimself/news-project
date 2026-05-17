<template>
  <div class="categories-page">
    <div class="page-hero">
      <h1>
        <el-icon :size="28"><Menu /></el-icon>
        分类浏览
      </h1>
      <p>选择你感兴趣的新闻分类</p>
    </div>

    <div class="categories-grid" v-loading="loading">
      <div
        v-for="cat in categories"
        :key="cat.id"
        class="category-card"
        :class="getClassByCategory(cat.name)"
        @click="goToCategory(cat.id)"
      >
        <div class="card-icon">
          <el-icon :size="40">
            <Monitor v-if="cat.name === '科技'" />
            <Money v-else-if="cat.name === '财经'" />
            <Football v-else-if="cat.name === '体育'" />
            <Film v-else-if="cat.name === '娱乐'" />
            <Promotion v-else-if="cat.name === '国际'" />
            <Document v-else />
          </el-icon>
        </div>
        <div class="card-body">
          <h3>{{ cat.name }}</h3>
          <p>{{ cat.description || '浏览最新' + cat.name + '资讯' }}</p>
        </div>
        <div class="card-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <el-empty v-if="!loading && categories.length === 0" description="暂无分类" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Menu, Monitor, Money, Football, Film, Promotion, Document, ArrowRight } from '@element-plus/icons-vue'
import { getCategoryList } from '../api/category'

const router = useRouter()
const categories = ref([])
const loading = ref(false)

const getClassByCategory = (name) => {
  const map = { '科技': 'tech', '财经': 'finance', '体育': 'sports', '娱乐': 'entertainment', '国际': 'world' }
  return map[name] || 'default'
}

const goToCategory = (id) => {
  router.push(`/category/${id}`)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.categories-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.page-hero {
  text-align: center;
  margin-bottom: 40px;
}

.page-hero h1 {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 28px;
  color: #303133;
  margin: 0 0 10px;
}

.page-hero p {
  color: #909399;
  font-size: 15px;
  margin: 0;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.category-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: #fff;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.category-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
}

.card-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  flex-shrink: 0;
}

.tech .card-icon { background: linear-gradient(135deg, #e6f4ff, #bae0ff); color: #1677ff; }
.finance .card-icon { background: linear-gradient(135deg, #fff7e6, #ffd591); color: #fa8c16; }
.sports .card-icon { background: linear-gradient(135deg, #f6ffed, #b7eb8f); color: #52c41a; }
.entertainment .card-icon { background: linear-gradient(135deg, #fff1f0, #ffa39e); color: #f5222d; }
.world .card-icon { background: linear-gradient(135deg, #f0f5ff, #adc6ff); color: #2f54eb; }
.default .card-icon { background: linear-gradient(135deg, #f5f5f5, #d9d9d9); color: #8c8c8c; }

.card-body {
  flex: 1;
  min-width: 0;
}

.card-body h3 {
  font-size: 17px;
  color: #303133;
  margin: 0 0 4px;
}

.card-body p {
  font-size: 13px;
  color: #909399;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-arrow {
  color: #c0c4cc;
  opacity: 0;
  transform: translateX(-8px);
  transition: all 0.3s ease;
}
</style>
