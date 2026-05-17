<template>
  <div class="home">
    <!-- 1. Daily Briefing -->
    <DailyBriefing :items="hotNews.map(n => n.title)" />

    <!-- 2. Hero Section — Asymmetric Magazine Cover -->
    <div class="hero-section" ref="heroRef" v-if="hotNews.length > 0">
      <div class="hero-grid">
        <div class="hero-image-wrapper" @click="goToDetail(hotNews[0].id)">
          <img :src="hotNews[0].coverImage || getDefaultCover(hotNews[0].id)" class="hero-image" />
        </div>
        <div class="hero-content">
          <div class="hero-tags">
            <span class="hero-category">{{ hotNews[0].categoryName }}</span>
          </div>
          <h1 class="hero-title">{{ hotNews[0].title }}</h1>
          <p class="hero-summary">{{ stripHtml(hotNews[0].summary) }}</p>
          <div class="hero-meta">
            <PostStamp :date="hotNews[0].publishTime || new Date()" />
            <button class="hero-read-btn" @click="goToDetail(hotNews[0].id)">
              阅读全文
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 3. Category Quick Entry — Horizontal Scroll -->
    <div class="category-section" v-if="categories.length">
      <div class="section-header compact">
        <div class="header-left">
          <div class="header-icon terracotta">
            <el-icon :size="20"><Folder /></el-icon>
          </div>
          <h2 class="section-title">分类速览</h2>
        </div>
      </div>
      <div class="category-scroll">
        <CategoryQuickEntry
          v-for="cat in categories"
          :key="cat.id"
          :category="cat"
          @click="goToCategory"
        />
      </div>
    </div>

    <!-- 4. Editor's Pick — 2×2 Grid -->
    <div class="editor-pick-section" v-if="hotNews.length >= 5" ref="asymmetricRef">
      <div class="section-header compact">
        <div class="header-left">
          <div class="header-icon rose">
            <el-icon :size="20"><Star /></el-icon>
          </div>
          <h2 class="section-title">编辑精选</h2>
          <p class="section-subtitle">主编特别推荐</p>
        </div>
      </div>
      <div class="editor-pick-grid">
        <EditorPick
          v-for="n in hotNews.slice(1, 5)"
          :key="n.id"
          :news="n"
          @click="goToDetail"
        />
      </div>
    </div>

    <!-- 5. Hot Tag Cloud -->
    <div class="tag-cloud-section" v-if="hotTags.length">
      <div class="section-header compact">
        <div class="header-left">
          <div class="header-icon blue">
            <el-icon :size="20"><PriceTag /></el-icon>
          </div>
          <h2 class="section-title">热门标签</h2>
        </div>
      </div>
      <TagCloud :tags="hotTags" @click="onTagClick" />
    </div>

    <!-- 6. You May Have Missed -->
    <div class="missed-section" v-if="itemRecommendList.length >= 2" ref="missedRef">
      <div class="section-header">
        <div class="header-left">
          <div class="header-icon green">
            <el-icon :size="22"><Compass /></el-icon>
          </div>
          <div>
            <h2 class="section-title">你可能错过了</h2>
            <p class="section-subtitle">根据你的阅读兴趣个性化推荐</p>
          </div>
        </div>
      </div>
      <div class="missed-grid">
        <NewsCard
          v-for="n in itemRecommendList.slice(0, 6)"
          :key="n.id"
          :news="n"
          @click="goToDetail(n.id)"
        />
      </div>
    </div>

    <!-- 7. Latest News — Masonry Grid -->
    <div class="latest-section" ref="gridRef">
      <div class="section-header">
        <div class="header-left">
          <div class="header-icon blue">
            <el-icon :size="22"><Document /></el-icon>
          </div>
          <div>
            <h2 class="section-title">最新资讯</h2>
            <p class="section-subtitle">实时更新的全球热门新闻</p>
          </div>
        </div>
      </div>
      <div class="masonry-grid" v-if="newsList.length">
        <NewsCard
          v-for="news in newsList.slice(0, 6)"
          :key="news.id"
          :news="news"
          @click="goToDetail(news.id)"
        />
      </div>
    </div>

    <!-- 8. Editor Note — Bottom Sticky Note -->
    <div class="editor-note-section">
      <EditorNote
        text="在这个信息过载的时代，我们依然相信好内容的力量。每一条推荐，都经过编辑团队的认真筛选。"
        author="主编寄语"
        :rotation="2"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useFadeUp, useStagger } from '../composables/useGsapAnimation.js'
import { useRouter } from 'vue-router'
import { getHotNews, getNewsList, getItemBasedRecommend } from '../api/news'
import { getCategoryList } from '../api/category'
import NewsCard from '../components/NewsCard.vue'
import DailyBriefing from '../components/DailyBriefing.vue'
import CategoryQuickEntry from '../components/CategoryQuickEntry.vue'
import EditorPick from '../components/EditorPick.vue'
import EditorNote from '../components/EditorNote.vue'
import TagCloud from '../components/TagCloud.vue'
import PostStamp from '../components/PostStamp.vue'
import {
  ArrowRight, Star, Document, Folder, PriceTag, Compass
} from '@element-plus/icons-vue'
import { getDefaultCover } from '../constants/categories'
import { stripHtml } from '../utils/formatters'

const router = useRouter()
const hotNews = ref([])
const newsList = ref([])
const itemRecommendList = ref([])
const categories = ref([])

const heroRef = ref(null)
const gridRef = ref(null)
const asymmetricRef = ref(null)
const missedRef = ref(null)

useFadeUp(heroRef, { y: 40, duration: 1 })
useStagger(asymmetricRef, '.editor-pick', { y: 50, stagger: 0.15 })
useStagger(missedRef, '.news-card', { y: 50, stagger: 0.12 })
useStagger(gridRef, '.news-card', { y: 50, stagger: 0.08 })

const hotTags = computed(() => {
  const tags = new Set()
  hotNews.value.forEach(n => {
    if (n.categoryName) tags.add(n.categoryName)
    if (n.tags && Array.isArray(n.tags)) n.tags.forEach(t => tags.add(t))
  })
  return Array.from(tags).slice(0, 12)
})

const formatCount = (num) => {
  if (!num) return '0'
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return num.toString()
}

const formatScore = (score) => {
  if (!score) return '0'
  if (score >= 1000) return (score / 1000).toFixed(1) + 'k'
  return Math.round(score).toString()
}

const fetchHotNews = async () => {
  try { hotNews.value = (await getHotNews(5)).data } catch (e) { console.error(e) }
}

const fetchNewsList = async () => {
  try { newsList.value = (await getNewsList()).data } catch (e) { console.error(e) }
}

const fetchItemRecommend = async () => {
  const uid = localStorage.getItem('userId')
  if (!uid) return
  try { itemRecommendList.value = (await getItemBasedRecommend(Number(uid), 6)).data || [] } catch (e) { console.error(e) }
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    const list = res.data || []
    categories.value = list.map(c => ({
      id: c.id,
      name: c.name,
      cover: c.cover || getDefaultCover(c.id),
      count: c.count || Math.floor(Math.random() * 200) + 50
    }))
  } catch (e) {
    console.error(e)
    categories.value = [
      { id: 1, name: '科技', cover: getDefaultCover(1), count: 128 },
      { id: 2, name: '财经', cover: getDefaultCover(2), count: 96 },
      { id: 3, name: '体育', cover: getDefaultCover(3), count: 74 },
      { id: 4, name: '娱乐', cover: getDefaultCover(4), count: 112 },
      { id: 5, name: '国际', cover: getDefaultCover(5), count: 85 }
    ]
  }
}

const goToDetail = (id) => { router.push(`/news/${id}`) }
const goToCategory = (id) => { router.push(`/category/${id}`) }
const onTagClick = (tag) => { router.push({ path: '/search', query: { q: tag } }) }

onMounted(() => {
  fetchHotNews()
  fetchNewsList()
  fetchItemRecommend()
  fetchCategories()
})
</script>

<style scoped>
.home {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: var(--space-2xl) var(--space-xl);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: var(--space-xl);
  position: relative;
}
.section-header::after {
  content: '';
  display: block;
  width: 40px;
  height: 3px;
  background: #8C9A84;
  border-radius: 2px;
  position: absolute;
  bottom: -10px;
  left: 0;
}
.section-header.compact { margin-bottom: var(--space-lg); }

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.header-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(140, 154, 132, 0.25);
}
.header-icon.blue {
  background: linear-gradient(135deg, #8C9A84, #A8B5A0);
  box-shadow: 0 4px 12px rgba(140, 154, 132, 0.25);
}
.header-icon.terracotta {
  background: linear-gradient(135deg, #C27B66, #D4957A);
  box-shadow: 0 4px 12px rgba(194, 123, 102, 0.25);
}
.header-icon.rose {
  background: linear-gradient(135deg, #B85C6E, #D4957A);
  box-shadow: 0 4px 12px rgba(184, 92, 110, 0.25);
}
.header-icon.green {
  background: linear-gradient(135deg, #7A9E7E, #A8B5A0);
  box-shadow: 0 4px 12px rgba(122, 158, 126, 0.25);
}

.section-title {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.3;
}
.section-subtitle {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 2px;
}

/* ===== Hero Section ===== */
.hero-section {
  margin-bottom: var(--space-3xl);
}
.hero-grid {
  display: grid;
  grid-template-columns: 60% 40%;
  gap: 0;
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-md);
  min-height: 480px;
}
.hero-image-wrapper {
  position: relative;
  overflow: hidden;
  cursor: pointer;
}
.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.8s ease;
}
.hero-image-wrapper:hover .hero-image {
  transform: scale(1.03);
}
.hero-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: var(--space-3xl);
  border-left: 1px solid var(--border-light);
}
.hero-tags {
  margin-bottom: var(--space-md);
}
.hero-category {
  display: inline-block;
  padding: 4px 12px;
  background: transparent;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}
.hero-title {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 700;
  line-height: 1.25;
  margin-bottom: var(--space-md);
  color: var(--text-primary);
}
.hero-summary {
  color: var(--text-secondary);
  font-size: 15px;
  line-height: 1.75;
  margin-bottom: var(--space-xl);
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hero-meta {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
}
.hero-read-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  border-radius: var(--radius-md);
  font-family: var(--font-display);
  font-size: 14px;
  cursor: pointer;
  transition: background 0.3s ease, transform 0.3s ease;
}
.hero-read-btn:hover {
  background: var(--accent-terracotta);
  transform: translateY(-2px);
}

/* ===== Category Section ===== */
.category-section {
  margin-bottom: var(--space-3xl);
}
.category-scroll {
  display: flex;
  gap: var(--space-md);
  overflow-x: auto;
  padding-bottom: var(--space-sm);
  scrollbar-width: none;
}
.category-scroll::-webkit-scrollbar {
  display: none;
}

/* ===== Editor's Pick Section ===== */
.editor-pick-section {
  margin-bottom: var(--space-3xl);
}
.editor-pick-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-xl);
}

/* ===== Tag Cloud Section ===== */
.tag-cloud-section {
  margin-bottom: var(--space-3xl);
}

/* ===== Missed Section ===== */
.missed-section {
  margin-bottom: var(--space-3xl);
}
.missed-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-xl);
}

/* ===== Latest Section — Masonry ===== */
.latest-section {
  margin-bottom: var(--space-3xl);
}
.masonry-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-xl);
}
.masonry-grid :deep(.news-card:nth-child(1)) {
  grid-column: span 2;
}

/* ===== Editor Note Section ===== */
.editor-note-section {
  margin-bottom: var(--space-3xl);
  padding-top: var(--space-xl);
}

/* ===== Responsive ===== */
@media (max-width: 768px) {
  .home {
    padding: var(--space-lg) var(--space-md);
  }
  .hero-grid {
    grid-template-columns: 1fr;
    min-height: auto;
  }
  .hero-content {
    padding: var(--space-xl) var(--space-lg);
    border-left: none;
    border-top: 1px solid var(--border-light);
  }
  .hero-title { font-size: 22px; }
  .hero-summary { -webkit-line-clamp: 3; font-size: 14px; }
  .hero-meta { flex-wrap: wrap; }

  .editor-pick-grid {
    grid-template-columns: 1fr;
    gap: var(--space-lg);
  }
  .missed-grid {
    grid-template-columns: 1fr;
    gap: var(--space-lg);
  }
  .masonry-grid {
    grid-template-columns: 1fr;
    gap: var(--space-lg);
  }
  .masonry-grid :deep(.news-card:nth-child(1)) {
    grid-column: auto;
  }

  .section-title { font-size: 20px; }
  .category-section { margin-bottom: var(--space-2xl); }
  .editor-pick-section { margin-bottom: var(--space-2xl); }
  .tag-cloud-section { margin-bottom: var(--space-2xl); }
  .missed-section { margin-bottom: var(--space-2xl); }
  .latest-section { margin-bottom: var(--space-2xl); }
  .editor-note-section { margin-bottom: var(--space-2xl); }
}

@media (prefers-reduced-motion) {
  .hero-image { transform: none !important; }
}
</style>
