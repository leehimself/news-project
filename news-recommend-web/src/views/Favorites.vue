<template>
  <div class="favorites-container">
    <div class="favorites-header">
      <h2>我的收藏</h2>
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
    <div v-else class="favorites-list">
      <el-card
        v-for="item in favorites"
        :key="item.id"
        class="favorite-item"
        shadow="hover"
      >
        <div class="item-content" @click="goToDetail(item.newsId)">
          <div class="item-image" v-if="item.news?.coverImage">
            <el-image :src="item.news.coverImage" fit="cover" />
          </div>
          <div class="item-info">
            <div class="item-header">
              <el-tag size="small" :type="getTagType(item.news?.categoryName)">
                {{ item.news?.categoryName || '其他' }}
              </el-tag>
              <span class="item-time">{{ formatTime(item.createTime) }}</span>
            </div>
            <h3 class="item-title">{{ item.news?.title }}</h3>
            <p class="item-summary">{{ item.news?.summary }}</p>
            <div class="item-meta">
              <span><el-icon><User /></el-icon> {{ item.news?.authorName || '匿名' }}</span>
              <span><el-icon><View /></el-icon> {{ item.news?.viewCount || 0 }}</span>
              <span><el-icon><Star /></el-icon> {{ item.news?.likeCount || 0 }}</span>
            </div>
          </div>
        </div>
        <div class="item-actions">
          <el-button
            type="danger"
            link
            :icon="Delete"
            @click.stop="handleCancelFavorite(item)"
          >
            取消收藏
          </el-button>
        </div>
      </el-card>

      <div class="pagination-wrapper">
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserFavorites, removeFavorite } from '../api/favorite'
import { Delete, Compass, User, View, Star } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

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

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.favorites-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #ebeef5;
}

.favorites-header h2 {
  margin: 0;
  color: #303133;
  font-size: 24px;
}

.favorites-header .count {
  color: #909399;
  font-size: 14px;
}

.loading-wrapper {
  padding: 20px;
}

.empty-wrapper {
  padding: 80px 20px;
}

.empty-description {
  text-align: center;
  margin-bottom: 20px;
}

.empty-title {
  font-size: 18px;
  color: #303133;
  margin: 0 0 8px 0;
  font-weight: 500;
}

.empty-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.favorite-item {
  cursor: pointer;
  transition: transform 0.3s;
}

.favorite-item:hover {
  transform: translateY(-2px);
}

.item-content {
  display: flex;
  gap: 15px;
}

.item-image {
  flex-shrink: 0;
  width: 180px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
}

.item-image .el-image {
  width: 100%;
  height: 100%;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-time {
  color: #909399;
  font-size: 12px;
}

.item-title {
  margin: 0;
  font-size: 16px;
  color: #303133;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-summary {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-meta {
  display: flex;
  gap: 15px;
  color: #909399;
  font-size: 13px;
  margin-top: auto;
}

.item-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 10px;
  margin-top: 10px;
  border-top: 1px solid #ebeef5;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

@media (max-width: 768px) {
  .favorites-container {
    padding: 15px;
  }

  .favorites-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .favorites-header h2 {
    font-size: 20px;
  }

  .item-content {
    flex-direction: column;
  }

  .item-image {
    width: 100%;
    height: 180px;
  }

  .item-title {
    font-size: 15px;
  }

  .item-summary {
    font-size: 13px;
  }

  .item-meta {
    font-size: 12px;
  }
}

@media (max-width: 480px) {
  .item-image {
    height: 150px;
  }

  .pagination-wrapper {
    :deep(.el-pagination__sizes),
    :deep(.el-pagination__jump) {
      display: none;
    }
  }
}
</style>
