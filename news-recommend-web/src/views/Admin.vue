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
import { Setting, Document, User, List, HomeFilled, ArrowDown } from '@element-plus/icons-vue'
import NewsManagement from './admin/NewsManagement.vue'
import UserManagement from './admin/UserManagement.vue'
import OperationLogs from './admin/OperationLogs.vue'

const router = useRouter()
const authStore = useAuthStore()
const activeMenu = ref('news')
const currentComponent = shallowRef(NewsManagement)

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
