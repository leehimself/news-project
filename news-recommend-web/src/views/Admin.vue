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
  background: #f0f2f5;
}

.admin-sidebar {
  background: #001529;
  overflow-x: hidden;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #002140;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}

.logo-icon {
  font-size: 24px;
  margin-right: 8px;
}

.logo-text {
  font-size: 16px;
}

.sidebar-menu {
  border: none;
  background: #001529;
}

.sidebar-menu .el-menu-item {
  color: rgba(255, 255, 255, 0.65);
}

.sidebar-menu .el-menu-item:hover {
  background: #1890ff;
  color: #fff;
}

.sidebar-menu .el-menu-item.is-active {
  background: #1890ff;
  color: #fff;
}

.admin-header {
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 4px;
  transition: all 0.3s;
}

.user-info:hover {
  background: #f5f5f5;
}

.dropdown-icon {
  font-size: 12px;
}

.admin-main {
  padding: 24px;
  overflow-y: auto;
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

  .sidebar-menu .el-menu-item span {
    display: none;
  }

  .sidebar-menu .el-menu-item {
    padding: 0 20px;
  }

  .admin-header {
    padding: 0 16px;
  }

  .admin-main {
    padding: 16px;
  }
}
</style>
