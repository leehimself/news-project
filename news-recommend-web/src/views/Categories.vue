<template>
  <div class="categories-page">
    <div class="page-hero">
      <h1>探索栏目</h1>
      <p class="hero-subtitle">每一个栏目，都是一扇通往世界的门</p>
    </div>

    <div class="categories-grid" v-loading="loading">
      <div
        v-for="cat in categories"
        :key="cat.id"
        class="category-cover"
        :class="getClassByCategory(cat.name)"
        @click="goToCategory(cat.id)"
      >
        <div class="cover-image-wrapper">
          <img :src="getDefaultCover(cat.id)" class="cover-image" loading="lazy" />
          <div class="cover-overlay" />
        </div>
        <div class="cover-content">
          <h3 class="cover-name">{{ cat.name }}</h3>
          <p class="cover-count">{{ getArticleCount(cat.name) }} 篇文章</p>
          <p class="cover-desc">{{ getCategoryDescription(cat.name) }}</p>
        </div>
        <div class="cover-action">
          <span>进入栏目</span>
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
import { ArrowRight } from '@element-plus/icons-vue'
import { getCategoryList } from '../api/category'
import { getDefaultCover } from '../constants/categories'

const router = useRouter()
const categories = ref([])
const loading = ref(false)

const getClassByCategory = (name) => {
  const map = { '科技': 'tech', '财经': 'finance', '体育': 'sports', '娱乐': 'entertainment', '国际': 'world' }
  return map[name] || 'default'
}

const getCategoryDescription = (name) => {
  const map = {
    '科技': '前沿技术、人工智能与数字未来',
    '财经': '市场脉搏、投资洞见与商业趋势',
    '体育': '赛场风云、运动激情与冠军时刻',
    '娱乐': '影视音乐、明星动态与文化潮流',
    '国际': '全球视野、国际关系与跨文化观察'
  }
  return map[name] || '浏览最新资讯'
}

const getArticleCount = (name) => {
  const map = { '科技': 128, '财经': 96, '体育': 74, '娱乐': 112, '国际': 85 }
  return map[name] || 0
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
  padding: var(--space-2xl) var(--space-md);
  background: var(--bg-primary);
  min-height: calc(100vh - 64px);
}

.page-hero {
  text-align: center;
  margin-bottom: var(--space-2xl);
}

.page-hero h1 {
  font-family: var(--font-display);
  font-size: 36px;
  color: var(--text-primary);
  margin: 0 0 var(--space-sm);
  letter-spacing: -0.5px;
}

.hero-subtitle {
  color: var(--text-secondary);
  font-size: 16px;
  margin: 0;
  font-weight: 300;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-xl);
}

.category-cover {
  position: relative;
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  aspect-ratio: 3 / 4;
  box-shadow: var(--shadow-sm);
  transition: transform 0.5s cubic-bezier(0.23, 1, 0.32, 1), box-shadow 0.5s ease;
}

.category-cover:hover {
  transform: translateY(-6px);
  box-shadow: 0 25px 50px -12px rgba(45, 58, 49, 0.18);
}

.cover-image-wrapper {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.7s cubic-bezier(0.23, 1, 0.32, 1);
}

.category-cover:hover .cover-image {
  transform: scale(1.08);
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(26,36,32,0.92) 0%, rgba(26,36,32,0.4) 50%, rgba(26,36,32,0.2) 100%);
  transition: background 0.5s ease;
}

.category-cover:hover .cover-overlay {
  background: linear-gradient(to top, rgba(26,36,32,0.95) 0%, rgba(26,36,32,0.55) 50%, rgba(26,36,32,0.35) 100%);
}

.cover-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: var(--space-xl);
  z-index: 2;
  color: white;
}

.cover-name {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 var(--space-xs);
  letter-spacing: -0.5px;
}

.cover-count {
  font-family: var(--font-mono);
  font-size: 12px;
  opacity: 0.6;
  letter-spacing: 0.05em;
  margin: 0 0 var(--space-sm);
  text-transform: uppercase;
}

.cover-desc {
  font-size: 14px;
  opacity: 0.75;
  margin: 0;
  line-height: 1.5;
  font-weight: 300;
}

.cover-action {
  position: absolute;
  top: var(--space-lg);
  right: var(--space-lg);
  display: flex;
  align-items: center;
  gap: 6px;
  color: white;
  font-size: 13px;
  font-weight: 500;
  opacity: 0;
  transform: translateX(8px);
  transition: all 0.4s ease;
  z-index: 2;
}

.category-cover:hover .cover-action {
  opacity: 1;
  transform: translateX(0);
}

@media (max-width: 1024px) {
  .categories-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .categories-page { padding: var(--space-xl) var(--space-md); }
  .categories-grid { grid-template-columns: 1fr; }
  .page-hero h1 { font-size: 28px; }
  .cover-name { font-size: 24px; }
  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  h1 { font-size: 1.75rem !important; }
  h2 { font-size: 1.5rem !important; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
}
</style>
