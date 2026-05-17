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
  border-bottom: 2px solid var(--accent-primary);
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
  border-radius: 0;
  background: linear-gradient(135deg, var(--accent-primary), var(--accent-light));
  color: #fff;
  flex-shrink: 0;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: var(--space-lg);
}

.category-card {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-lg);
  background: transparent;
  box-shadow: none;
  border: 1px solid var(--border-light);
  border-radius: 0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: var(--accent-light);
}

.category-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
  color: var(--accent-primary);
}

.card-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 0;
  flex-shrink: 0;
  transition: all 0.3s ease;
}

.tech .card-icon { background: linear-gradient(135deg, #fff7ed, #ffedd5); color: #c2410c; }
.finance .card-icon { background: linear-gradient(135deg, #fefce8, #fef08a); color: #a16207; }
.sports .card-icon { background: linear-gradient(135deg, #f0fdf4, #bbf7d0); color: #15803d; }
.entertainment .card-icon { background: linear-gradient(135deg, #fdf2f8, #fbcfe8); color: #be185d; }
.world .card-icon { background: linear-gradient(135deg, #eff6ff, #bfdbfe); color: #1d4ed8; }
.default .card-icon { background: linear-gradient(135deg, #f5f5f4, #e7e5e4); color: #78716c; }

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
</style>
