<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="240px" class="admin-sidebar">
        <div class="sidebar-header">
          <el-icon class="logo-icon"><Setting /></el-icon>
          <span class="logo-text">管理后台</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="news">
            <el-icon><Document /></el-icon>
            <span>新闻管理</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="logs">
            <el-icon><List /></el-icon>
            <span>操作日志</span>
          </el-menu-item>
          <el-menu-item index="home">
            <el-icon><HomeFilled /></el-icon>
            <span>返回首页</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header class="admin-header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item>{{ currentMenuTitle }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-icon><User /></el-icon>
                <span>管理员</span>
                <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <el-main class="admin-main">
          <div v-if="activeMenu !== 'home'" class="dashboard-overview">
            <div class="stats-row">
              <div class="stat-card">
                <div class="stat-icon" style="background: #E8F0E4; color: #5A7A52;">
                  <el-icon :size="24"><Document /></el-icon>
                </div>
                <div class="stat-body">
                  <div class="stat-value">{{ stats.todayNews }}</div>
                  <div class="stat-label">今日新增文章</div>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon" style="background: #F5E6E0; color: #A05E4A;">
                  <el-icon :size="24"><TrendCharts /></el-icon>
                </div>
                <div class="stat-body">
                  <div class="stat-value">{{ stats.totalNews }}</div>
                  <div class="stat-label">总文章数</div>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon" style="background: #E4F0E8; color: #4A7A62;">
                  <el-icon :size="24"><User /></el-icon>
                </div>
                <div class="stat-body">
                  <div class="stat-value">{{ stats.totalUsers }}</div>
                  <div class="stat-label">总用户数</div>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon" style="background: #F0E8E4; color: #8B6E5E;">
                  <el-icon :size="24"><View /></el-icon>
                </div>
                <div class="stat-body">
                  <div class="stat-value">{{ stats.todayActive }}</div>
                  <div class="stat-label">今日活跃用户</div>
                </div>
              </div>
            </div>

            <div class="quick-actions">
              <h3 class="section-title">快速操作</h3>
              <div class="action-buttons">
                <el-button type="primary" size="large" @click="handleQuickAction('upload')">
                  <el-icon><Upload /></el-icon>
                  上传新闻
                </el-button>
                <el-button type="warning" size="large" @click="handleQuickAction('users')">
                  <el-icon><User /></el-icon>
                  管理用户
                </el-button>
                <el-button size="large" @click="handleQuickAction('logs')">
                  <el-icon><List /></el-icon>
                  查看日志
                </el-button>
              </div>
            </div>

            <div class="recent-activity">
              <h3 class="section-title">最近动态</h3>
              <el-timeline>
                <el-timeline-item
                  v-for="(activity, index) in recentActivities"
                  :key="index"
                  :type="activity.type"
                  :timestamp="activity.time"
                >
                  {{ activity.content }}
                </el-timeline-item>
              </el-timeline>
            </div>
          </div>

          <component :is="currentComponent" v-if="currentComponent" />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { Setting, Document, User, List, HomeFilled, ArrowDown, TrendCharts, View, Upload } from '@element-plus/icons-vue'
import NewsManagement from './admin/NewsManagement.vue'
import UserManagement from './admin/UserManagement.vue'
import OperationLogs from './admin/OperationLogs.vue'

const router = useRouter()
const authStore = useAuthStore()
const activeMenu = ref('news')
const currentComponent = shallowRef(NewsManagement)

const stats = ref({
  todayNews: 12,
  totalNews: 2847,
  totalUsers: 1563,
  todayActive: 89
})

const recentActivities = ref([
  { content: '管理员发布了新文章《人工智能发展趋势报告》', time: '10分钟前', type: 'primary' },
  { content: '用户 "zhangsan" 注册了账号', time: '1小时前', type: 'success' },
  { content: '批量删除了3篇违规新闻', time: '3小时前', type: 'warning' },
  { content: '系统每日自动备份完成', time: '6小时前', type: 'info' },
  { content: '管理员更新了用户权限配置', time: '昨天', type: 'primary' }
])

const currentMenuTitle = computed(() => {
  const titles = {
    news: '新闻管理',
    users: '用户管理',
    logs: '操作日志',
    home: '首页'
  }
  return titles[activeMenu.value] || '管理后台'
})

const handleMenuSelect = (index) => {
  activeMenu.value = index
  
  switch (index) {
    case 'news':
      currentComponent.value = NewsManagement
      break
    case 'users':
      currentComponent.value = UserManagement
      break
    case 'logs':
      currentComponent.value = OperationLogs
      break
    case 'home':
      router.push('/home')
      break
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    authStore.clearAuth()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

const handleQuickAction = (action) => {
  switch (action) {
    case 'upload':
      router.push('/news/create')
      break
    case 'users':
      handleMenuSelect('users')
      break
    case 'logs':
      handleMenuSelect('logs')
      break
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  background: var(--bg-primary);
}

.admin-sidebar {
  background: var(--bg-elevated);
  border-right: 1px solid var(--border-light);
  overflow-x: hidden;
  box-shadow: none;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--accent-sage);
  color: #ffffff;
  font-size: 18px;
  font-weight: 600;
  font-family: var(--font-display);
  letter-spacing: 1px;
}

.logo-icon {
  font-size: 24px;
  margin-right: var(--space-sm);
}

.logo-text {
  font-size: 16px;
}

.sidebar-menu {
  border: none;
  background: transparent;
  padding-top: var(--space-sm);
}

.sidebar-menu :deep(.el-menu-item) {
  color: var(--text-secondary);
  border-radius: 0;
  margin: var(--space-xs) var(--space-sm);
  height: 48px;
  line-height: 48px;
  transition: all 0.3s ease;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: var(--bg-secondary);
  color: var(--accent-terracotta);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: var(--bg-secondary);
  color: var(--accent-terracotta);
  font-weight: 600;
  border-left: 2px solid var(--accent-terracotta);
}

.sidebar-menu :deep(.el-menu-item .el-icon) {
  color: inherit;
}

.admin-header {
  background: var(--bg-elevated);
  border-bottom: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 var(--space-lg);
  box-shadow: none;
}

.header-left {
  flex: 1;
}

.header-left :deep(.el-breadcrumb__inner) {
  color: var(--text-secondary);
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  cursor: pointer;
  padding: var(--space-sm) var(--space-md);
  border-radius: var(--radius-md);
  transition: all 0.3s ease;
  color: var(--text-secondary);
  font-weight: 500;
}

.user-info:hover {
  background: var(--bg-secondary);
  color: var(--accent-terracotta);
}

.dropdown-icon {
  font-size: 12px;
}

.admin-main {
  padding: var(--space-lg);
  overflow-y: auto;
  background: var(--bg-primary);
}

.dashboard-overview {
  margin-bottom: var(--space-xl);
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-lg);
  margin-bottom: var(--space-xl);
}

.stat-card {
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-md);
  box-shadow: var(--shadow-sm);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 2px;
}

.quick-actions {
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  margin-bottom: var(--space-xl);
  box-shadow: var(--shadow-sm);
}

.section-title {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 var(--space-md);
}

.action-buttons {
  display: flex;
  gap: var(--space-md);
  flex-wrap: wrap;
}

.action-buttons :deep(.el-button) {
  border-radius: var(--radius-full);
  font-weight: 500;
}

.action-buttons :deep(.el-button--primary) {
  background: var(--text-primary);
  border: none;
  color: var(--text-inverse);
}

.action-buttons :deep(.el-button--primary:hover) {
  background: var(--accent-terracotta);
}

.action-buttons :deep(.el-button--warning) {
  border-radius: var(--radius-full);
}

.recent-activity {
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  box-shadow: var(--shadow-sm);
}

.recent-activity :deep(.el-timeline-item__node) {
  background-color: var(--accent-sage);
}

.recent-activity :deep(.el-timeline-item__timestamp) {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--text-muted);
}

@media (max-width: 1024px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .admin-sidebar {
    width: 64px !important;
  }

  .sidebar-header {
    padding: 0;
  }

  .logo-text {
    display: none;
  }

  .sidebar-menu :deep(.el-menu-item span) {
    display: none;
  }

  .sidebar-menu :deep(.el-menu-item) {
    padding: 0 20px !important;
    margin: var(--space-xs) 0;
    justify-content: center;
  }

  .admin-header {
    padding: 0 var(--space-md);
  }

  .admin-main {
    padding: 16px;
    margin-left: 0 !important;
  }

  .stats-row {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    flex-direction: column;
  }

  .admin-sidebar {
    display: none;
  }

  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  h1 { font-size: 1.75rem !important; }
  h2 { font-size: 1.5rem !important; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
}
</style>
