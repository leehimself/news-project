<template>
  <div class="home">
    <!-- 1. Daily Briefing -->
    <DailyBriefing :items="hotNews.map(n => n.title)" />

    <!-- 2. Hero Section — Magazine Cover Story -->
    <div class="hero-section" ref="heroRef" v-if="hotNews.length > 0">
      <div class="hero-magazine">
        <!-- 顶部标签栏 -->
        <div class="hero-magazine-header">
          <span class="hero-cover-label">封面故事</span>
          <span class="hero-category-tag">{{ hotNews[0].categoryName }}</span>
        </div>

        <!-- 标题全宽 -->
        <h1 class="hero-magazine-title">{{ hotNews[0].title }}</h1>

        <!-- 内容区：左文右图 -->
        <div class="hero-magazine-body">
          <div class="hero-magazine-text">
            <p class="hero-magazine-summary">{{ stripHtml(hotNews[0].summary) }}</p>

            <div class="hero-magazine-meta">
              <span class="meta-item author">
                <el-icon><User /></el-icon>
                {{ hotNews[0].authorName || '匿名' }}
              </span>
              <span class="meta-item">
                <el-icon><Calendar /></el-icon>
                {{ formatDate(hotNews[0].publishTime) }}
              </span>
              <span class="meta-item">
                <el-icon><View /></el-icon>
                {{ formatCount(hotNews[0].viewCount) }}
              </span>
              <span class="meta-item">
                <el-icon><ChatDotRound /></el-icon>
                {{ formatCount(hotNews[0].commentCount) }}
              </span>
            </div>

            <button class="hero-read-btn" @click="goToDetail(hotNews[0].id)">
              阅读全文
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>

          <div class="hero-magazine-image" @click="goToDetail(hotNews[0].id)">
            <div class="image-frame grain-filter">
              <img :src="hotNews[0].coverImage || getDefaultCover(hotNews[0].id)" />
            </div>
            <div class="image-caption">{{ hotNews[0].categoryName }}</div>
          </div>
        </div>

        <WavyDivider class="hero-wave" />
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
import { triggerRssFetch } from '../api/rss'
import NewsCard from '../components/NewsCard.vue'
import DailyBriefing from '../components/DailyBriefing.vue'
import CategoryQuickEntry from '../components/CategoryQuickEntry.vue'
import EditorPick from '../components/EditorPick.vue'
import EditorNote from '../components/EditorNote.vue'
import TagCloud from '../components/TagCloud.vue'
import PostStamp from '../components/PostStamp.vue'
import WavyDivider from '../components/WavyDivider.vue'
import {
  ArrowRight, Star, Document, Folder, PriceTag, Compass,
  User, Calendar, View, ChatDotRound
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

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const now = new Date()
  const diff = now - d
  if (diff < 86400000) return '今天'
  if (diff < 172800000) return '昨天'
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

onMounted(() => {
  fetchHotNews()
  fetchNewsList()
  fetchItemRecommend()
  fetchCategories()

  // 页面刷新时后台触发 RSS 抓取（fire-and-forget，不阻塞）
  triggerRssFetch().catch(() => {})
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

/* ===== Hero Section — Magazine Cover Story ===== */
.hero-section {
  margin-bottom: var(--space-3xl);
}
.hero-magazine {
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  padding: var(--space-2xl) var(--space-2xl) var(--space-xl);
  box-shadow: var(--shadow-md);
}

/* Header */
.hero-magazine-header {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
}
.hero-cover-label {
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.15em;
  text-transform: uppercase;
  color: var(--accent-terracotta);
  padding: 4px 10px;
  border: 1px solid var(--accent-terracotta);
  border-radius: var(--radius-sm);
}
.hero-category-tag {
  font-size: 12px;
  color: var(--text-muted);
  font-weight: 500;
}

/* Title */
.hero-magazine-title {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 700;
  line-height: 1.2;
  margin: 0 0 var(--space-xl);
  color: var(--text-primary);
  max-width: 720px;
}

/* Body: left text + right image */
.hero-magazine-body {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: var(--space-2xl);
  align-items: start;
}

/* Text side */
.hero-magazine-text {
  display: flex;
  flex-direction: column;
  gap: var(--space-lg);
  padding-top: var(--space-sm);
}
.hero-magazine-summary {
  color: var(--text-secondary);
  font-size: 16px;
  line-height: 1.8;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hero-magazine-meta {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  flex-wrap: wrap;
}
.hero-magazine-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: var(--text-muted);
}
.hero-magazine-meta .meta-item.author {
  color: var(--text-primary);
  font-weight: 600;
}
.hero-read-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  border-radius: var(--radius-full);
  font-family: var(--font-body);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  align-self: flex-start;
  letter-spacing: 0.05em;
}
.hero-read-btn:hover {
  background: var(--accent-terracotta);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

/* Image side */
.hero-magazine-image {
  cursor: pointer;
  position: relative;
}
.image-frame {
  border-radius: var(--radius-editorial);
  overflow: hidden;
  aspect-ratio: 4 / 3;
  box-shadow: var(--shadow-md);
  transition: transform 0.5s ease, box-shadow 0.5s ease;
}
.image-frame img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.7s ease;
}
.hero-magazine-image:hover .image-frame {
  transform: translateY(-4px) rotate(0.3deg);
  box-shadow: var(--shadow-lg);
}
.hero-magazine-image:hover .image-frame img {
  transform: scale(1.05);
}
.image-caption {
  margin-top: var(--space-sm);
  font-size: 11px;
  color: var(--text-muted);
  text-align: center;
  font-family: var(--font-mono);
  letter-spacing: 0.05em;
}

/* Wave divider */
.hero-wave {
  margin-top: var(--space-xl);
  opacity: 0.35;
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
  .hero-magazine { padding: var(--space-xl) var(--space-lg); }
  .hero-magazine-title { font-size: 24px; }
  .hero-magazine-body {
    grid-template-columns: 1fr;
    gap: var(--space-lg);
  }
  .hero-magazine-image { order: -1; }
  .image-frame { aspect-ratio: 16 / 9; }
  .hero-magazine-summary { font-size: 14px; -webkit-line-clamp: 3; }
  .hero-magazine-meta { gap: var(--space-md); }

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
