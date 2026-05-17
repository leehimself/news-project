<template>
  <nav class="navbar">
    <div class="navbar-inner">
      <div class="navbar-left">
        <div class="logo" @click="$router.push('/home')">
          <div class="logo-icon">
            <el-icon :size="24"><TrendCharts /></el-icon>
          </div>
          <span class="logo-text">热点推荐</span>
        </div>
      </div>

      <div class="navbar-center">
        <template v-if="authStore.isLoggedIn">
          <a class="nav-link" :class="{ active: $route.path === '/home' }" @click="$router.push('/home')">首页</a>
          <a class="nav-link" :class="{ active: $route.path === '/search' }" @click="$router.push('/search')">搜索</a>
          <a class="nav-link" :class="{ active: $route.path === '/categories' }" @click="$router.push('/categories')">分类</a>
          <a class="nav-link" :class="{ active: $route.path === '/favorites' }" @click="$router.push('/favorites')">收藏</a>
          <a class="nav-link" :class="{ active: $route.path === '/publish' || $route.path === '/admin/news/upload' }" @click="$router.push(authStore.isAdmin ? '/admin/news/upload' : '/publish')">发布</a>
          <a v-if="authStore.isAdmin" class="nav-link admin" :class="{ active: $route.path === '/admin' }" @click="$router.push('/admin')">管理</a>
        </template>
      </div>

      <div class="navbar-right">
        <button class="theme-toggle-btn" @click="toggleDark" title="切换主题">
          <el-icon v-if="isDark"><Sunny /></el-icon>
          <el-icon v-else><Moon /></el-icon>
        </button>

        <template v-if="authStore.isLoggedIn">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-area">
              <el-avatar v-if="avatarUrl" :size="36" :src="avatarUrl" class="user-avatar" />
              <div v-else class="avatar-placeholder">
                <el-icon :size="18"><User /></el-icon>
              </div>
              <span class="username">{{ authStore.nickname || authStore.username }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <div class="user-dropdown-panel">
                <div class="dropdown-header">
                  <el-avatar v-if="avatarUrl" :size="44" :src="avatarUrl" class="dropdown-avatar" />
                  <div v-else class="dropdown-avatar-placeholder">
                    <el-icon :size="22"><User /></el-icon>
                  </div>
                  <div class="dropdown-user-info">
                    <div class="dropdown-nickname">{{ authStore.nickname || authStore.username }}</div>
                    <div class="dropdown-role">{{ authStore.isAdmin ? '管理员' : '普通用户' }}</div>
                  </div>
                </div>
                <div class="dropdown-divider"></div>
                <div class="dropdown-body">
                  <div class="dropdown-item" @click="handleCommand('profile')">
                    <div class="item-icon profile-icon">
                      <el-icon :size="18"><User /></el-icon>
                    </div>
                    <span class="item-text">个人中心</span>
                    <el-icon class="item-arrow"><ArrowRight /></el-icon>
                  </div>
                  <div class="dropdown-item logout" @click="handleCommand('logout')">
                    <div class="item-icon logout-icon">
                      <el-icon :size="18"><SwitchButton /></el-icon>
                    </div>
                    <span class="item-text">退出登录</span>
                  </div>
                </div>
              </div>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <button class="btn-ghost desktop-auth" @click="$router.push('/login')">登录</button>
          <button class="btn-primary desktop-auth" @click="$router.push('/register')">注册</button>
        </template>

        <button class="hamburger-btn" @click="mobileMenuOpen = !mobileMenuOpen" v-if="isMobile">
          <el-icon :size="24"><Menu /></el-icon>
        </button>
      </div>
    </div>

    <!-- Mobile Menu -->
    <div class="mobile-menu" v-if="isMobile && mobileMenuOpen">
      <template v-if="authStore.isLoggedIn">
        <a class="mobile-nav-link" :class="{ active: $route.path === '/home' }" @click="navigate('/home')">首页</a>
        <a class="mobile-nav-link" :class="{ active: $route.path === '/search' }" @click="navigate('/search')">搜索</a>
        <a class="mobile-nav-link" :class="{ active: $route.path === '/categories' }" @click="navigate('/categories')">分类</a>
        <a class="mobile-nav-link" :class="{ active: $route.path === '/favorites' }" @click="navigate('/favorites')">收藏</a>
        <a class="mobile-nav-link" :class="{ active: $route.path === '/publish' || $route.path === '/admin/news/upload' }" @click="navigate(authStore.isAdmin ? '/admin/news/upload' : '/publish')">发布</a>
        <a v-if="authStore.isAdmin" class="mobile-nav-link admin" :class="{ active: $route.path === '/admin' }" @click="navigate('/admin')">管理</a>
        <a class="mobile-nav-link" @click="navigate('/profile')">个人中心</a>
        <a class="mobile-nav-link logout" @click="handleLogout(); mobileMenuOpen = false">退出登录</a>
      </template>
      <template v-else>
        <a class="mobile-nav-link" @click="navigate('/login')">登录</a>
        <a class="mobile-nav-link" @click="navigate('/register')">注册</a>
      </template>
    </div>
  </nav>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { TrendCharts, User, ArrowDown, ArrowRight, SwitchButton, Moon, Sunny, Menu } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import { getAvatarUrl } from '../utils/formatters'
import { useMobile } from '../composables/useMobile.js'
import { useDarkMode } from '../composables/useDarkMode.js'

const router = useRouter()
const authStore = useAuthStore()
const { isMobile } = useMobile()
const { isDark, toggle: toggleDark } = useDarkMode()
const mobileMenuOpen = ref(false)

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

const navigate = (path) => {
  mobileMenuOpen.value = false
  router.push(path)
}
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  height: var(--navbar-height);
  background: #F9F8F4;
  box-shadow: 0 4px 6px -1px rgba(45, 58, 49, 0.05);
  border-bottom: none;
}

.navbar-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--space-xl);
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  cursor: pointer;
  user-select: none;
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: transparent;
  color: #2D3A31;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-text {
  font-family: 'Playfair Display', serif;
  font-size: 20px;
  font-weight: 700;
  color: #2D3A31;
  letter-spacing: -0.5px;
}

.navbar-center {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-link {
  padding: 10px 18px;
  border-radius: 9999px;
  font-size: 15px;
  font-weight: 500;
  color: #8C9A84;
  cursor: pointer;
  transition: all 0.3s ease;
  text-decoration: none;
  border-bottom: none;
}

.nav-link:hover {
  color: #2D3A31;
  background: #F2F0EB;
}

.nav-link.active {
  color: #2D3A31;
  background: #F2F0EB;
}

.nav-link.admin {
  color: #C27B66;
}
.nav-link.admin:hover,
.nav-link.admin.active {
  background: rgba(194, 123, 102, 0.08);
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.btn-ghost {
  padding: 10px 24px;
  border-radius: 9999px;
  border: 1px solid #8C9A84;
  background: transparent;
  color: #8C9A84;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}
.btn-ghost:hover {
  background: #8C9A84;
  color: #F9F8F4;
}

.btn-primary {
  padding: 10px 24px;
  border-radius: 9999px;
  border: none;
  background: #2D3A31;
  color: #F9F8F4;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}
.btn-primary:hover {
  background: #C27B66;
}

.user-area {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  cursor: pointer;
  padding: 4px 16px 4px 4px;
  border-radius: 9999px;
  transition: all 0.3s ease;
}
.user-area:hover {
  background: #F2F0EB;
}

.user-avatar {
  border-radius: 20px;
  border: none;
}

.avatar-placeholder {
  width: 32px;
  height: 32px;
  border-radius: 20px;
  background: #F2F0EB;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8C9A84;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #2D3A31;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow-icon {
  font-size: 12px;
  color: #8C9A84;
  transition: transform 0.3s ease;
}
.user-area:hover .arrow-icon {
  transform: rotate(180deg);
}

:deep(.el-dropdown__popper) {
  border-radius: 20px !important;
  box-shadow: 0 4px 6px -1px rgba(45, 58, 49, 0.05) !important;
  border: 1px solid #E6E2DA !important;
  padding: 0 !important;
  overflow: hidden;
}
:deep(.el-dropdown__popper .el-popper__arrow) {
  display: none;
}

.user-dropdown-panel {
  width: 260px;
  background: #F9F8F4;
  border-radius: 20px;
  overflow: hidden;
}

.dropdown-header {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-lg) var(--space-xl);
  background: #F2F0EB;
}

.dropdown-avatar {
  border-radius: 20px;
  border: 2px solid white;
  box-shadow: 0 2px 8px rgba(45, 58, 49, 0.08);
}

.dropdown-avatar-placeholder {
  width: 44px;
  height: 44px;
  border-radius: 20px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8C9A84;
  box-shadow: 0 2px 8px rgba(45, 58, 49, 0.08);
}

.dropdown-user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.dropdown-nickname {
  font-size: 16px;
  font-weight: 600;
  color: #2D3A31;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dropdown-role {
  font-size: 12px;
  color: #C27B66;
  font-weight: 500;
  background: rgba(194, 123, 102, 0.08);
  padding: 4px 10px;
  border-radius: 9999px;
  align-self: flex-start;
}

.dropdown-divider {
  height: 1px;
  background: #E6E2DA;
  margin: 0 var(--space-lg);
}

.dropdown-body {
  padding: var(--space-sm) var(--space-md);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: 12px var(--space-md);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}
.dropdown-item:hover {
  background: #F2F0EB;
}

.item-icon {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.profile-icon {
  background: rgba(140, 154, 132, 0.12);
  color: #8C9A84;
}
.logout-icon {
  background: rgba(194, 123, 102, 0.12);
  color: #C27B66;
}

.item-text {
  font-size: 14px;
  font-weight: 500;
  color: #2D3A31;
  flex: 1;
}

.item-arrow {
  color: #8C9A84;
  font-size: 14px;
  transition: transform 0.3s ease;
}
.dropdown-item:hover .item-arrow {
  transform: translateX(3px);
  color: #8C9A84;
}

.dropdown-item.logout:hover .item-text {
  color: #C27B66;
}

.theme-toggle-btn {
  width: 36px;
  height: 36px;
  border-radius: 9999px;
  border: 1px solid #E6E2DA;
  background: transparent;
  color: #8C9A84;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.theme-toggle-btn:hover {
  background: #F2F0EB;
  color: #2D3A31;
}

.hamburger-btn {
  width: 40px;
  height: 40px;
  border-radius: 9999px;
  border: none;
  background: transparent;
  color: #8C9A84;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-left: 4px;
}

.hamburger-btn:hover {
  background: #F2F0EB;
  color: #2D3A31;
}

.mobile-menu {
  position: absolute;
  top: var(--navbar-height);
  left: 0;
  right: 0;
  background: #F9F8F4;
  border-bottom: 1px solid #E6E2DA;
  box-shadow: 0 4px 6px -1px rgba(45, 58, 49, 0.05);
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  z-index: 99;
}

.mobile-nav-link {
  padding: 14px 18px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  color: #8C9A84;
  cursor: pointer;
  transition: all 0.3s ease;
  text-decoration: none;
}

.mobile-nav-link:hover,
.mobile-nav-link.active {
  color: #2D3A31;
  background: #F2F0EB;
}

.mobile-nav-link.admin {
  color: #C27B66;
}

.mobile-nav-link.admin:hover,
.mobile-nav-link.admin.active {
  background: rgba(194, 123, 102, 0.08);
}

.mobile-nav-link.logout {
  color: #C27B66;
}

.mobile-nav-link.logout:hover {
  background: rgba(194, 123, 102, 0.08);
}

@media (max-width: 768px) {
  .navbar-inner {
    padding: 0 var(--space-md);
  }
  .navbar-center {
    display: none;
  }
  .username {
    display: none;
  }
  .desktop-auth {
    display: none;
  }
}
</style>