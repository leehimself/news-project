<template>
  <div class="categories-page">
    <div class="page-hero">
      <h1>
        <span class="icon-badge"><el-icon :size="28"><Menu /></el-icon></span>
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
  padding: var(--space-xl) var(--space-md);
  background: var(--bg-primary);
  min-height: calc(100vh - 64px);
}

.page-hero {
  text-align: center;
  margin-bottom: var(--space-xl);
}

.page-hero h1 {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-sm);
  font-family: var(--font-display);
  font-size: 28px;
  color: var(--text-primary);
  margin: 0 0 var(--space-xs);
  display: inline-flex;
  border-bottom: 2px solid var(--accent-sage);
  padding-bottom: 4px;
}

.page-hero p {
  color: var(--text-secondary);
  font-size: 15px;
  margin: 0;
}

.icon-badge {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-md);
  background: var(--accent-sage);
  color: #fff;
  flex-shrink: 0;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: var(--space-xl);
}

.category-card {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  padding: var(--space-xl);
  background: var(--bg-elevated);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.3s ease;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--accent-sage);
}

.category-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
  color: var(--accent-terracotta);
}

.card-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-md);
  flex-shrink: 0;
  transition: all 0.3s ease;
}

.tech .card-icon { background: linear-gradient(135deg, #E8F0E4, #D4E4CE); color: #5A7A52; }
.finance .card-icon { background: linear-gradient(135deg, #F5E6E0, #EBD0C5); color: #A05E4A; }
.sports .card-icon { background: linear-gradient(135deg, #E4F0E8, #C8D9CF); color: #4A7A62; }
.entertainment .card-icon { background: linear-gradient(135deg, #F0E8E4, #E2D4CC); color: #8B6E5E; }
.world .card-icon { background: linear-gradient(135deg, #E8E4E0, #D4CCC5); color: #8B7E6E; }
.default .card-icon { background: linear-gradient(135deg, #F2F0EB, #E6E2DA); color: #8C9A84; }

.card-body {
  flex: 1;
  min-width: 0;
}

.card-body h3 {
  font-family: var(--font-display);
  font-size: 17px;
  color: var(--text-primary);
  margin: 0 0 var(--space-xs);
}

.card-body p {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-arrow {
  color: var(--text-muted);
  opacity: 0;
  transform: translateX(-8px);
  transition: all 0.3s ease;
}

@media (max-width: 768px) {
  .categories-page { padding: 16px !important; }
  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  h1 { font-size: 1.75rem !important; }
  h2 { font-size: 1.5rem !important; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
  .categories-grid { grid-template-columns: 1fr; }
  .page-hero h1 { font-size: 22px; }
}
</style>
