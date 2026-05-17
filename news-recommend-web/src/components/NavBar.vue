<template>
  <el-menu
    mode="horizontal"
    :ellipsis="false"
    class="navbar"
  >
    <div class="navbar-left">
      <div class="logo" role="button" tabindex="0" @click="$router.push('/home')" @keydown.enter="$router.push('/home')">
        <el-icon :size="28"><TrendCharts /></el-icon>
        <span class="logo-text">热点推荐</span>
      </div>
    </div>

    <div class="navbar-right">
      <template v-if="authStore.isLoggedIn">
        <el-menu-item index="home" @click="$router.push('/home')">首页</el-menu-item>
        <el-menu-item index="search" @click="$router.push('/search')">搜索</el-menu-item>
        <el-menu-item index="categories" @click="$router.push('/categories')">分类</el-menu-item>
        <el-menu-item index="favorites" @click="$router.push('/favorites')">收藏</el-menu-item>
        <el-menu-item v-if="authStore.isAdmin" index="news-upload" @click="$router.push('/admin/news/upload')">上传新闻</el-menu-item>
        <el-menu-item v-if="authStore.isAdmin" index="admin" @click="$router.push('/admin')">管理</el-menu-item>

        <el-menu-item index="user" class="user-menu-item">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-area">
              <el-avatar v-if="avatarUrl" :size="32" :src="avatarUrl" />
              <el-icon v-else :size="32" color="#c0c4cc"><User /></el-icon>
              <span class="username">{{ authStore.nickname || authStore.username }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-menu-item>
      </template>

      <template v-else>
        <el-menu-item index="login" @click="$router.push('/login')">登录</el-menu-item>
        <el-menu-item index="register" @click="$router.push('/register')">注册</el-menu-item>
      </template>
    </div>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { TrendCharts, User, ArrowDown, SwitchButton } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import { getAvatarUrl } from '../utils/formatters'

const router = useRouter()
const authStore = useAuthStore()

const avatarUrl = computed(() => getAvatarUrl(authStore.avatar))

const handleLogout = () => {
  authStore.clearAuth()
  router.push('/login')
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    handleLogout()
  }
}
</script>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 64px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #409eff;
  font-weight: 600;
  font-size: 18px;
}

.logo-text {
  white-space: nowrap;
}

.navbar-right {
  display: flex;
  align-items: center;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 0 12px;
}

.username {
  font-size: 14px;
  color: #303133;
}

.arrow-icon {
  font-size: 12px;
  color: #909399;
  transition: transform 0.2s;
}

.user-menu-item {
  padding: 0 !important;
  border-bottom: none !important;
}

.user-menu-item :deep(.el-menu-item) {
  border-bottom: none;
}

@media (max-width: 768px) {
  .logo-text {
    display: none;
  }
}
</style>
