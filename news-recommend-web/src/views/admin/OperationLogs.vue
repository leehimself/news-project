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
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
