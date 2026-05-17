<template>
  <div class="operation-logs">
    <el-card class="table-card">
      <template #header>
        <span>操作日志</span>
      </template>

      <el-table
        :data="logs"
        v-loading="loading"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="operation" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getOperationType(row.operation)">
              {{ row.operation }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="details" label="操作详情" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="createTime" label="操作时间" width="180" />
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminOperationLogs } from '../../api/admin'

const loading = ref(false)
const logs = ref([])

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const fetchLogs = async () => {
  loading.value = true
  try {
    const res = await getAdminOperationLogs({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    logs.value = res.data.rows || []
    pagination.value.total = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取操作日志失败')
  } finally {
    loading.value = false
  }
}

const getOperationType = (operation) => {
  const types = {
    '删除新闻': 'danger',
    '更新新闻': 'warning',
    '删除用户': 'danger',
    '更新用户': 'warning',
    '删除评论': 'danger',
    '批量删除': 'danger',
    '批量操作': 'warning'
  }
  return types[operation] || 'info'
}

const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  pagination.value.page = 1
  fetchLogs()
}

const handleCurrentChange = (page) => {
  pagination.value.page = page
  fetchLogs()
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.operation-logs {
  padding: 0;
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
  font-family: var(--font-display);
  font-weight: 600;
  color: var(--text-primary);
  font-size: 16px;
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

.table-card :deep(.el-tag--danger) {
  background: #fee2e2;
  border-color: #fecaca;
  color: #991b1b;
}

.table-card :deep(.el-tag--warning) {
  background: #fef3c7;
  border-color: #fde68a;
  color: #92400e;
}

.table-card :deep(.el-tag--info) {
  background: #f3f4f6;
  border-color: #e5e7eb;
  color: #4b5563;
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

@media (max-width: 768px) {
  .operation-logs { padding: 16px !important; }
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
