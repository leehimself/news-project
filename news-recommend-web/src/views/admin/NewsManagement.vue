<template>
  <div class="news-management">
    <div class="section-header">
      <div class="header-icon">
        <el-icon :size="28"><Document /></el-icon>
      </div>
      <div class="header-body">
        <h2 class="header-title">新闻管理</h2>
        <p class="header-desc">管理平台全部新闻内容，支持编辑、删除与数据统计</p>
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-number">{{ pagination.total }}</span>
        <span class="stat-label">新闻总数</span>
      </div>
      <div class="stat-divider" />
      <div class="stat-item">
        <span class="stat-number">{{ todayCount }}</span>
        <span class="stat-label">今日新增</span>
      </div>
      <div class="stat-divider" />
      <div class="stat-item">
        <span class="stat-number">{{ selectedIds.length }}</span>
        <span class="stat-label">已选中</span>
      </div>
    </div>

    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入标题或内容" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable>
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>新闻列表</span>
          <div class="header-actions">
            <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
              批量删除
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="newsList"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        stripe
        class="editorial-table"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100">
          <template #default="{ row }">
            <span class="category-badge" :class="'cat-' + getCategoryClass(row.categoryName)">
              {{ row.categoryName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column prop="viewCount" label="浏览量" width="100" sortable />
        <el-table-column prop="likeCount" label="点赞数" width="100" sortable />
        <el-table-column prop="commentCount" label="评论数" width="100" sortable />
        <el-table-column prop="collectCount" label="收藏数" width="100" sortable />
        <el-table-column prop="shareCount" label="转发数" width="100" sortable />
        <el-table-column prop="hotScore" label="热度" width="100" sortable />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" size="small" @click="handleMetrics(row)">数据</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
      />
    </el-card>

    <el-dialog
      v-model="editDialogVisible"
      title="编辑新闻"
      width="800px"
      @close="handleEditClose"
    >
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="editForm.categoryId" placeholder="请选择分类">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input
            v-model="editForm.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入摘要"
          />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="editForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入内容"
          />
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="editForm.coverImage" placeholder="请输入封面图片URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit" :loading="editLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="metricsDialogVisible"
      title="数据管理"
      width="600px"
      @close="handleMetricsClose"
    >
      <el-form :model="metricsForm" label-width="120px">
        <el-form-item label="浏览量">
          <el-input-number v-model="metricsForm.viewCount" :min="0" />
        </el-form-item>
        <el-form-item label="点赞数">
          <el-input-number v-model="metricsForm.likeCount" :min="0" />
        </el-form-item>
        <el-form-item label="评论数">
          <el-input-number v-model="metricsForm.commentCount" :min="0" />
        </el-form-item>
        <el-form-item label="收藏数">
          <el-input-number v-model="metricsForm.collectCount" :min="0" />
        </el-form-item>
        <el-form-item label="转发数">
          <el-input-number v-model="metricsForm.shareCount" :min="0" />
        </el-form-item>
        <el-form-item label="热度值">
          <el-input-number v-model="metricsForm.hotScore" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="metricsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleMetricsSubmit" :loading="metricsLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminNewsList, deleteAdminNews, batchDeleteNews, updateAdminNews, updateNewsMetrics } from '../../api/admin'
import { getCategoryList } from '../../api/category'
import { Document } from '@element-plus/icons-vue'

const loading = ref(false)
const newsList = ref([])
const categories = ref([])
const selectedIds = ref([])

const searchForm = ref({
  keyword: '',
  categoryId: null
})

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const todayCount = computed(() => {
  const today = new Date().toISOString().split('T')[0]
  return newsList.value.filter(n => n.createTime && n.createTime.startsWith(today)).length
})

const getCategoryClass = (name) => {
  const map = { '科技': 'tech', '财经': 'finance', '体育': 'sports', '娱乐': 'entertainment', '国际': 'world' }
  return map[name] || 'default'
}

const editDialogVisible = ref(false)
const editLoading = ref(false)
const editFormRef = ref(null)
const editForm = ref({
  id: null,
  title: '',
  categoryId: null,
  summary: '',
  content: '',
  coverImage: ''
})

const editRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  summary: [{ required: true, message: '请输入摘要', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const metricsDialogVisible = ref(false)
const metricsLoading = ref(false)
const metricsForm = ref({
  id: null,
  viewCount: 0,
  likeCount: 0,
  commentCount: 0,
  collectCount: 0,
  shareCount: 0,
  hotScore: 0
})

const fetchNewsList = async () => {
  loading.value = true
  try {
    const res = await getAdminNewsList({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize,
      keyword: searchForm.value.keyword,
      categoryId: searchForm.value.categoryId
    })
    newsList.value = res.data.rows || []
    pagination.value.total = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取新闻列表失败')
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (e) {
    ElMessage.error('获取分类列表失败')
  }
}

const handleSearch = () => {
  pagination.value.page = 1
  fetchNewsList()
}

const handleReset = () => {
  searchForm.value = {
    keyword: '',
    categoryId: null
  }
  pagination.value.page = 1
  fetchNewsList()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleEdit = (row) => {
  editForm.value = {
    id: row.id,
    title: row.title,
    categoryId: row.categoryId,
    summary: row.summary,
    content: row.content,
    coverImage: row.coverImage
  }
  editDialogVisible.value = true
}

const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    editLoading.value = true
    await updateAdminNews(editForm.value.id, editForm.value)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    fetchNewsList()
  } catch (e) {
    if (e !== false) {
      ElMessage.error('更新失败')
    }
  } finally {
    editLoading.value = false
  }
}

const handleEditClose = () => {
  editFormRef.value?.resetFields()
}

const handleMetrics = (row) => {
  metricsForm.value = {
    id: row.id,
    viewCount: row.viewCount,
    likeCount: row.likeCount,
    commentCount: row.commentCount,
    collectCount: row.collectCount,
    shareCount: row.shareCount,
    hotScore: row.hotScore
  }
  metricsDialogVisible.value = true
}

const handleMetricsSubmit = async () => {
  metricsLoading.value = true
  try {
    await updateNewsMetrics(metricsForm.value.id, metricsForm.value)
    ElMessage.success('更新成功')
    metricsDialogVisible.value = false
    fetchNewsList()
  } catch (e) {
    ElMessage.error('更新失败')
  } finally {
    metricsLoading.value = false
  }
}

const handleMetricsClose = () => {
  metricsForm.value = {
    id: null,
    viewCount: 0,
    likeCount: 0,
    commentCount: 0,
    collectCount: 0,
    shareCount: 0,
    hotScore: 0
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这条新闻吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdminNews(row.id)
      ElMessage.success('删除成功')
      fetchNewsList()
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条新闻吗？此操作不可恢复。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchDeleteNews(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      fetchNewsList()
    } catch (e) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  pagination.value.page = 1
  fetchNewsList()
}

const handleCurrentChange = (page) => {
  pagination.value.page = page
  fetchNewsList()
}

onMounted(() => {
  fetchCategories()
  fetchNewsList()
})
</script>

<style scoped>
.news-management {
  padding: 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

.header-icon {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, #E8F0E4, #D4E4CE);
  color: #5A7A52;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.header-title {
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 4px;
}

.header-desc {
  font-size: 13px;
  color: var(--text-muted);
  margin: 0;
}

.stats-bar {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  padding: var(--space-md) var(--space-lg);
  margin-bottom: var(--space-lg);
  box-shadow: var(--shadow-sm);
}

.stat-item {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.stat-number {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-divider {
  width: 1px;
  height: 20px;
  background: var(--border-light);
}

.search-card {
  margin-bottom: var(--space-lg);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  background: var(--bg-elevated);
}

.search-card :deep(.el-card__body) {
  padding: var(--space-md) var(--space-lg);
}

.search-card :deep(.el-form-item__label) {
  color: var(--text-secondary);
  font-weight: 500;
}

.search-card :deep(.el-input__wrapper),
.search-card :deep(.el-select .el-input__wrapper) {
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  box-shadow: 0 0 0 1px var(--border-light) inset;
}

.search-card :deep(.el-button--primary) {
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  border-radius: var(--radius-full);
  transition: all 0.3s ease;
}

.search-card :deep(.el-button--primary:hover) {
  background: var(--accent-terracotta);
}

.search-card :deep(.el-button:not(.el-button--primary)) {
  border-radius: var(--radius-full);
  border-color: var(--border-light);
  color: var(--text-secondary);
  transition: all 0.3s ease;
}

.search-card :deep(.el-button:not(.el-button--primary):hover) {
  border-color: var(--text-primary);
  color: var(--text-primary);
  background: var(--bg-secondary);
}

.table-card {
  margin-bottom: var(--space-lg);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  background: var(--bg-elevated);
  overflow: hidden;
}

.table-card :deep(.el-card__header) {
  background: var(--bg-primary);
  border-bottom: 1px solid var(--border-light);
  padding: var(--space-md) var(--space-lg);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-family: var(--font-display);
  font-weight: 600;
  color: var(--text-primary);
  font-size: 16px;
}

.header-actions {
  display: flex;
  gap: var(--space-sm);
}

.header-actions :deep(.el-button--danger) {
  border-radius: var(--radius-full);
  transition: all 0.3s ease;
}

.editorial-table :deep(.el-table) {
  border-radius: var(--radius-lg);
}

.editorial-table :deep(.el-table__header-wrapper th) {
  background: var(--bg-secondary) !important;
  color: var(--text-primary) !important;
  font-weight: 600;
  border-bottom: 1px solid var(--border-light);
}

.editorial-table :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.editorial-table :deep(.el-table__row:hover > td) {
  background: var(--bg-secondary) !important;
}

.editorial-table :deep(.el-table__cell) {
  border-bottom: 1px solid var(--border-light);
  color: var(--text-secondary);
}

.editorial-table :deep(.el-table .cell) {
  padding: var(--space-sm) var(--space-md);
}

.category-badge {
  display: inline-block;
  padding: 2px 10px;
  font-size: 12px;
  border-radius: var(--radius-sm);
  font-weight: 500;
}

.category-badge.cat-tech { background: #E8F0E4; color: #5A7A52; }
.category-badge.cat-finance { background: #F5E6E0; color: #A05E4A; }
.category-badge.cat-sports { background: #E4F0E8; color: #4A7A62; }
.category-badge.cat-entertainment { background: #F0E8E4; color: #8B6E5E; }
.category-badge.cat-world { background: #E8E4E0; color: #8B7E6E; }
.category-badge.cat-default { background: #F2F0EB; color: #8C9A84; }

.table-card :deep(.el-button--primary) {
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  border-radius: var(--radius-full);
  transition: all 0.3s ease;
}

.table-card :deep(.el-button--primary:hover) {
  background: var(--accent-terracotta);
}

.table-card :deep(.el-button--warning) {
  border-radius: var(--radius-full);
  transition: all 0.3s ease;
}

.table-card :deep(.el-button--danger) {
  border-radius: var(--radius-full);
  transition: all 0.3s ease;
}

.pagination {
  margin-top: var(--space-lg);
  display: flex;
  justify-content: flex-end;
  padding: var(--space-md) 0 0;
}

.pagination :deep(.el-pagination__total),
.pagination :deep(.el-pagination__jump) {
  color: var(--text-secondary);
}

.pagination :deep(.el-pagination .el-input__wrapper) {
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  box-shadow: 0 0 0 1px var(--border-light) inset;
}

.pagination :deep(.el-pager li) {
  border-radius: var(--radius-md);
  color: var(--text-secondary);
  transition: all 0.3s ease;
}

.pagination :deep(.el-pager li:hover) {
  color: var(--text-primary);
}

.pagination :deep(.el-pager li.is-active) {
  background: var(--text-primary);
  color: var(--text-inverse);
}

:deep(.el-dialog) {
  border-radius: var(--radius-lg);
  overflow: hidden;
}

:deep(.el-dialog__header) {
  background: var(--bg-primary);
  border-bottom: 1px solid var(--border-light);
  padding: var(--space-md) var(--space-lg);
  margin-right: 0;
}

:deep(.el-dialog__title) {
  font-family: var(--font-display);
  font-weight: 600;
  color: var(--text-primary);
}

:deep(.el-dialog__body) {
  padding: var(--space-lg);
  background: var(--bg-elevated);
}

:deep(.el-dialog__footer) {
  background: var(--bg-primary);
  border-top: 1px solid var(--border-light);
  padding: var(--space-md) var(--space-lg);
}

:deep(.el-dialog__footer .el-button) {
  border-radius: var(--radius-full);
  transition: all 0.3s ease;
}

:deep(.el-dialog__footer .el-button--primary) {
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
}

:deep(.el-dialog__footer .el-button--primary:hover) {
  background: var(--accent-terracotta);
}

@media (max-width: 768px) {
  :deep(.el-form--inline .el-form-item) {
    display: block;
    margin-right: 0;
  }

  .header-actions {
    flex-direction: column;
  }

  .stats-bar {
    flex-wrap: wrap;
    gap: var(--space-md);
  }

  .stat-divider {
    display: none;
  }

  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  h1 { font-size: 1.75rem !important; }
  h2 { font-size: 1.5rem !important; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
  .admin-sidebar { display: none; }
  .admin-content { margin-left: 0 !important; padding: 16px; }
}
</style>
