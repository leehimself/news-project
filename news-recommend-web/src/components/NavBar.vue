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
      <el-input
        v-model="searchKeyword"
        placeholder="搜索新闻..."
        size="large"
        class="search-input"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>

    <div class="navbar-right">
      <template v-if="authStore.isLoggedIn">
        <el-menu-item index="home" @click="$router.push('/home')">首页</el-menu-item>
        <el-menu-item index="favorites" @click="$router.push('/favorites')">收藏</el-menu-item>
        <el-menu-item v-if="authStore.isAdmin" index="admin" @click="$router.push('/admin')">管理</el-menu-item>

        <el-dropdown trigger="click">
          <div class="user-area" role="button" tabindex="0">
            <el-avatar :size="36" :src="avatarUrl">
              <el-icon :size="20"><User /></el-icon>
            </el-avatar>
            <span class="username">{{ authStore.nickname || authStore.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="$router.push('/profile')">
                <el-icon><User /></el-icon> 个人中心
              </el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">
                <el-icon><SwitchButton /></el-icon> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>

      <template v-else>
        <el-menu-item index="login" @click="$router.push('/login')">登录</el-menu-item>
        <el-menu-item index="register" @click="$router.push('/register')">注册</el-menu-item>
      </template>
    </div>
  </el-menu>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getAvatarUrl } from '../utils/formatters'

const router = useRouter()
const authStore = useAuthStore()
const searchKeyword = ref('')

const avatarUrl = computed(() => getAvatarUrl(authStore.avatar))

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push('/search?keyword=' + encodeURIComponent(searchKeyword.value.trim()))
  }
}

const handleLogout = () => {
  authStore.clearAuth()
  router.push('/login')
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

.search-input {
  width: 300px;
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

@media (max-width: 768px) {
  .search-input {
    width: 150px;
  }
  .logo-text {
    display: none;
  }
}
</style>
