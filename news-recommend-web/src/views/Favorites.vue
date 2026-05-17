<template>
  <div class="favorites-container">
    <div class="favorites-header">
      <div class="header-title">
        <div class="header-badge">
          <el-icon :size="20"><Star /></el-icon>
        </div>
        <h2>我的收藏</h2>
      </div>
      <span class="count">共 {{ total }} 条收藏</span>
    </div>

    <!-- 空状态：直接显示，无 loading 闪烁 -->
    <div v-if="initialized && favorites.length === 0" class="empty-wrapper">
      <el-empty description="暂无收藏内容">
        <template #description>
          <div class="empty-description">
            <p class="empty-title">暂无收藏内容</p>
            <p class="empty-subtitle">看到喜欢的新闻，点击收藏按钮即可保存到这里</p>
          </div>
        </template>
        <el-button type="primary" @click="$router.push('/home')">
          <el-icon><Compass /></el-icon>
          去发现好内容
        </el-button>
      </el-empty>
    </div>

    <!-- 加载状态：仅在有数据刷新时显示 -->
    <div v-else-if="loading" class="loading-wrapper">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 数据列表 -->
    <div v-else class="favorites-grid">
      <div
        v-for="item in favorites"
        :key="item.id"
        class="favorite-card"
        @click="goToDetail(item.newsId)"
      >
        <div class="card-image-wrapper" v-if="item.news?.coverImage">
          <img :src="item.news.coverImage" class="cover" loading="lazy" />
          <div class="image-overlay"></div>
          <div class="card-badges">
            <span class="badge-category" :class="'cat-' + getCategoryClass(item.news?.categoryName)">
              {{ item.news?.categoryName || '其他' }}
            </span>
          </div>
        </div>
        <div class="card-content">
          <div class="card-top">
            <span class="item-time">{{ formatTime(item.createTime) }}</span>
          </div>
          <h3 class="item-title">{{ item.news?.title }}</h3>
          <p class="item-summary">{{ stripHtml(item.news?.summary) }}</p>
          <div class="item-meta">
            <span><el-icon><User /></el-icon> {{ item.news?.authorName || '匿名' }}</span>
            <span><el-icon><View /></el-icon> {{ item.news?.viewCount || 0 }}</span>
            <span><el-icon><Star /></el-icon> {{ item.news?.likeCount || 0 }}</span>
          </div>
        </div>
        <div class="card-actions" @click.stop>
          <el-button
            type="danger"
            link
            :icon="Delete"
            @click.stop="handleCancelFavorite(item)"
          >
            取消收藏
          </el-button>
        </div>
      </div>
    </div>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserFavorites, removeFavorite } from '../api/favorite'
import { Delete, Compass, User, View, Star } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { stripHtml } from '../utils/formatters'

const router = useRouter()
const favorites = ref([])
const loading = ref(false)
const initialized = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const userId = ref(localStorage.getItem('userId'))

const fetchFavorites = async () => {
  if (!userId.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  // 只有在非首次加载（有数据时）才显示 loading，避免空状态闪烁
  if (initialized.value && favorites.value.length > 0) {
    loading.value = true
  }

  try {
    const res = await getUserFavorites(userId.value, currentPage.value, pageSize.value)
    favorites.value = res.data.rows || []
    total.value = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取收藏列表失败')
  } finally {
    loading.value = false
    initialized.value = true
  }
}

const handleCancelFavorite = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏这条新闻吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await removeFavorite({
      userId: userId.value,
      newsId: item.newsId
    })

    ElMessage.success('已取消收藏')
    fetchFavorites()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchFavorites()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchFavorites()
}

const goToDetail = (newsId) => {
  router.push(`/news/${newsId}`)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  // 小于1小时显示几分钟前
  if (diff < 3600000) {
    const minutes = Math.floor(diff / 60000)
    return minutes < 1 ? '刚刚' : `${minutes}分钟前`
  }
  // 小于24小时显示几小时前
  if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`
  }
  // 小于7天显示几天前
  if (diff < 604800000) {
    return `${Math.floor(diff / 86400000)}天前`
  }
  // 否则显示具体日期
  return date.toLocaleDateString('zh-CN')
}

const getTagType = (name) => {
  const types = {
    '科技': 'primary',
    '财经': 'warning',
    '体育': 'success',
    '娱乐': 'danger',
    '国际': 'info'
  }
  return types[name] || ''
}

const getCategoryClass = (name) => {
  const map = { '科技': 'tech', '财经': 'finance', '体育': 'sports', '娱乐': 'entertainment', '国际': 'world' }
  return map[name] || 'default'
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: var(--space-xl);
}

.favorites-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-xl);
  padding-bottom: var(--space-lg);
  border-bottom: 1px solid var(--border-light);
}

.header-title {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.header-badge {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  background: #8C9A84;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.favorites-header h2 {
  margin: 0;
  color: var(--text-primary);
  font-size: 24px;
  font-family: var(--font-display);
  font-weight: 600;
  display: inline-block;
  border-bottom: 2px solid #C27B66;
  padding-bottom: 4px;
}

.favorites-header .count {
  color: var(--text-muted);
  font-size: 14px;
}

.loading-wrapper {
  padding: var(--space-xl);
}

.empty-wrapper {
  padding: 80px var(--space-xl);
}

.empty-description {
  text-align: center;
  margin-bottom: var(--space-lg);
}

.empty-title {
  font-size: 18px;
  color: var(--text-primary);
  margin: 0 0 var(--space-xs) 0;
  font-weight: 600;
}

.empty-subtitle {
  font-size: 14px;
  color: var(--text-muted);
  margin: 0;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--space-lg);
}

.favorite-card {
  cursor: pointer;
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.favorite-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-md);
}

.card-image-wrapper {
  position: relative;
  overflow: hidden;
  aspect-ratio: 16 / 10;
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
}

.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.favorite-card:hover .cover {
  transform: scale(1.05);
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(28, 25, 23, 0.4) 0%, transparent 50%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.favorite-card:hover .image-overlay {
  opacity: 1;
}

.card-badges {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  gap: 6px;
  z-index: 2;
}

.badge-category {
  padding: 4px 10px;
  border-radius: var(--radius-md);
  font-size: 12px;
  font-weight: 600;
  backdrop-filter: blur(8px);
  color: #fff;
}

.badge-category.cat-tech { background: rgba(140, 154, 132, 0.9); }
.badge-category.cat-finance { background: rgba(194, 123, 102, 0.9); }
.badge-category.cat-sports { background: rgba(140, 154, 132, 0.9); }
.badge-category.cat-entertainment { background: rgba(194, 123, 102, 0.9); }
.badge-category.cat-world { background: rgba(140, 154, 132, 0.9); }
.badge-category.cat-default { background: rgba(120, 113, 108, 0.9); }

.card-content {
  padding: var(--space-md);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-sm);
}

.item-time {
  color: var(--text-muted);
  font-size: 12px;
}

.item-title {
  margin: 0 0 var(--space-sm) 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  transition: color 0.3s ease;
}

.favorite-card:hover .item-title {
  color: #C27B66;
}

.item-summary {
  margin: 0 0 var(--space-md) 0;
  font-size: 13px;
  color: var(--text-muted);
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  flex: 1;
}

.item-meta {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  font-size: 12px;
  color: var(--text-muted);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--border-light);
}

.item-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  padding: var(--space-sm) var(--space-md);
  border-top: 1px solid var(--border-light);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: var(--space-2xl);
  padding-top: var(--space-xl);
  border-top: 1px solid var(--border-light);
}

:deep(.el-button--primary) {
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  border-radius: var(--radius-full);
}

:deep(.el-button--primary:hover) {
  background: var(--accent-terracotta);
}

:deep(.el-button:not(.el-button--primary)) {
  border: 1px solid var(--text-primary);
  background: transparent;
  border-radius: var(--radius-full);
  color: var(--text-primary);
}

:deep(.el-button:not(.el-button--primary):hover) {
  background: var(--text-primary);
  color: var(--text-inverse);
}

@media (max-width: 768px) {
  .favorites-container {
    padding: var(--space-md);
  }

  .favorites-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--space-sm);
  }

  .favorites-header h2 {
    font-size: 20px;
  }

  .favorites-grid {
    grid-template-columns: 1fr;
  }
  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  h1 { font-size: 1.75rem !important; }
  h2 { font-size: 1.5rem !important; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
}

@media (max-width: 480px) {
  .pagination-wrapper :deep(.el-pagination__sizes),
  .pagination-wrapper :deep(.el-pagination__jump) {
    display: none;
  }
}
</style>