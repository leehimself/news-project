<template>
  <div class="user-management">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名或昵称" clearable />
        </el-form-item>
        <el-form-item label="注册时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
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
          <span>用户列表</span>
          <div class="header-actions">
            <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
              批量删除
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="userList"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        stripe
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleViewComments(row)">评论</el-button>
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
      v-model="commentsDialogVisible"
      :title="`${currentUser?.username} 的评论`"
      width="900px"
      @close="handleCommentsClose"
    >
      <div class="comments-actions">
        <el-button type="danger" :disabled="selectedCommentIds.length === 0" @click="handleBatchDeleteComments">
          批量删除评论
        </el-button>
      </div>
      <el-table
        :data="comments"
        v-loading="commentsLoading"
        @selection-change="handleCommentSelectionChange"
        stripe
        max-height="400"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="评论内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="likeCount" label="点赞数" width="100" />
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleDeleteComment(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="commentsPagination.page"
        v-model:page-size="commentsPagination.pageSize"
        :total="commentsPagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="handleCommentsSizeChange"
        @current-change="handleCommentsCurrentChange"
        class="pagination"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminUserList, deleteAdminUser, batchDeleteUsers, getUserComments, deleteUserComment, batchDeleteComments } from '../../api/admin'

const loading = ref(false)
const userList = ref([])
const selectedIds = ref([])

const searchForm = ref({
  username: '',
  dateRange: []
})

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const commentsDialogVisible = ref(false)
const commentsLoading = ref(false)
const comments = ref([])
const selectedCommentIds = ref([])
const currentUser = ref(null)

const commentsPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const fetchUserList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      pageSize: pagination.value.pageSize,
      username: searchForm.value.username
    }
    
    if (searchForm.value.dateRange && searchForm.value.dateRange.length === 2) {
      params.startTime = searchForm.value.dateRange[0]
      params.endTime = searchForm.value.dateRange[1]
    }
    
    const res = await getAdminUserList(params)
    userList.value = res.data.rows || []
    pagination.value.total = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.value.page = 1
  fetchUserList()
}

const handleReset = () => {
  searchForm.value = {
    username: '',
    dateRange: []
  }
  pagination.value.page = 1
  fetchUserList()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这个用户吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdminUser(row.id)
      ElMessage.success('删除成功')
      fetchUserList()
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个用户吗？此操作不可恢复。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchDeleteUsers(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      fetchUserList()
    } catch (e) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

const handleViewComments = async (row) => {
  currentUser.value = row
  commentsDialogVisible.value = true
  await fetchComments()
}

const fetchComments = async () => {
  commentsLoading.value = true
  try {
    const res = await getUserComments(currentUser.value.id, {
      page: commentsPagination.value.page,
      pageSize: commentsPagination.value.pageSize
    })
    comments.value = res.data.rows || []
    commentsPagination.value.total = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取评论列表失败')
  } finally {
    commentsLoading.value = false
  }
}

const handleCommentSelectionChange = (selection) => {
  selectedCommentIds.value = selection.map(item => item.id)
}

const handleDeleteComment = (row) => {
  ElMessageBox.confirm('确定要删除这条评论吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUserComment(row.id)
      ElMessage.success('删除成功')
      fetchComments()
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleBatchDeleteComments = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedCommentIds.value.length} 条评论吗？此操作不可恢复。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchDeleteComments(selectedCommentIds.value)
      ElMessage.success('批量删除成功')
      selectedCommentIds.value = []
      fetchComments()
    } catch (e) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

const handleCommentsClose = () => {
  currentUser.value = null
  comments.value = []
  selectedCommentIds.value = []
  commentsPagination.value.page = 1
}

const handleCommentsSizeChange = (size) => {
  commentsPagination.value.pageSize = size
  commentsPagination.value.page = 1
  fetchComments()
}

const handleCommentsCurrentChange = (page) => {
  commentsPagination.value.page = page
  fetchComments()
}

const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  pagination.value.page = 1
  fetchUserList()
}

const handleCurrentChange = (page) => {
  pagination.value.page = page
  fetchUserList()
}

onMounted(() => {
  fetchUserList()
})
</script>

<style scoped>
.user-management {
  padding: 0;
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
.search-card :deep(.el-select .el-input__wrapper),
.search-card :deep(.el-date-editor) {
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

.table-card :deep(.el-table) {
  border-radius: var(--radius-lg);
}

.table-card :deep(.el-table__header-wrapper th) {
  background: var(--bg-secondary) !important;
  color: var(--text-primary) !important;
  font-weight: 600;
  border-bottom: 1px solid var(--border-light);
}

.table-card :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.table-card :deep(.el-table__row:hover > td) {
  background: var(--bg-secondary) !important;
}

.table-card :deep(.el-table__cell) {
  border-bottom: 1px solid var(--border-light);
  color: var(--text-secondary);
}

.table-card :deep(.el-table .cell) {
  padding: var(--space-sm) var(--space-md);
}

.table-card :deep(.el-tag--success) {
  background: #dcfce7;
  border-color: #bbf7d0;
  color: #166534;
}

.table-card :deep(.el-tag--danger) {
  background: #fee2e2;
  border-color: #fecaca;
  color: #991b1b;
}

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

.comments-actions {
  margin-bottom: var(--space-md);
}

.comments-actions :deep(.el-button--danger) {
  border-radius: var(--radius-full);
  transition: all 0.3s ease;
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
