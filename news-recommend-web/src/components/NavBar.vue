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
          <button class="btn-ghost" @click="$router.push('/login')">登录</button>
          <button class="btn-primary" @click="$router.push('/register')">注册</button>
        </template>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { TrendCharts, User, ArrowDown, ArrowRight, SwitchButton } from '@element-plus/icons-vue'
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
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  height: var(--navbar-height);
  background: rgba(250, 248, 245, 0.85);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid rgba(231, 229, 228, 0.6);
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
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--accent-primary), var(--accent-light));
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(194, 65, 12, 0.25);
}

.logo-text {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.5px;
}

.navbar-center {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-link {
  padding: 8px 16px;
  border-radius: var(--radius-full);
  font-size: 15px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-decoration: none;
  position: relative;
}

.nav-link:hover {
  color: var(--accent-primary);
  background: var(--accent-bg);
}

.nav-link.active {
  color: var(--accent-primary);
  background: var(--accent-bg);
}

.nav-link.admin {
  color: var(--cat-world);
}
.nav-link.admin:hover,
.nav-link.admin.active {
  background: rgba(99, 102, 241, 0.08);
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.btn-ghost {
  padding: 8px 20px;
  border-radius: var(--radius-full);
  border: 1px solid var(--border-light);
  background: transparent;
  color: var(--text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}
.btn-ghost:hover {
  border-color: var(--accent-primary);
  color: var(--accent-primary);
  background: var(--accent-bg);
}

.btn-primary {
  padding: 8px 20px;
  border-radius: var(--radius-full);
  border: none;
  background: linear-gradient(135deg, var(--accent-primary), var(--accent-light));
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: 0 4px 12px rgba(194, 65, 12, 0.25);
}
.btn-primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(194, 65, 12, 0.35);
}

.user-area {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  cursor: pointer;
  padding: 4px 12px 4px 4px;
  border-radius: var(--radius-full);
  transition: background var(--transition-fast);
}
.user-area:hover {
  background: var(--bg-secondary);
}

.user-avatar {
  border: 2px solid var(--bg-elevated);
  box-shadow: var(--shadow-sm);
}

.avatar-placeholder {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow-icon {
  font-size: 12px;
  color: var(--text-muted);
  transition: transform var(--transition-fast);
}
.user-area:hover .arrow-icon {
  transform: rotate(180deg);
}

:deep(.el-dropdown__popper) {
  border-radius: var(--radius-lg) !important;
  box-shadow: var(--shadow-xl) !important;
  border: 1px solid var(--border-light) !important;
  padding: 0 !important;
  overflow: hidden;
}
:deep(.el-dropdown__popper .el-popper__arrow) {
  display: none;
}

.user-dropdown-panel {
  width: 260px;
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.dropdown-header {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-lg) var(--space-xl);
  background: linear-gradient(135deg, rgba(194, 65, 12, 0.06), rgba(234, 88, 12, 0.03));
}

.dropdown-avatar {
  border: 2px solid white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.dropdown-avatar-placeholder {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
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
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dropdown-role {
  font-size: 12px;
  color: var(--accent-primary);
  font-weight: 500;
  background: var(--accent-bg);
  padding: 2px 8px;
  border-radius: var(--radius-full);
  align-self: flex-start;
}

.dropdown-divider {
  height: 1px;
  background: var(--border-light);
  margin: 0 var(--space-lg);
}

.dropdown-body {
  padding: var(--space-sm) var(--space-md);
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: 12px var(--space-md);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}
.dropdown-item:hover {
  background: var(--bg-secondary);
}

.item-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.profile-icon {
  background: rgba(194, 65, 12, 0.08);
  color: var(--accent-primary);
}
.logout-icon {
  background: rgba(239, 68, 68, 0.08);
  color: #ef4444;
}

.item-text {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  flex: 1;
}

.item-arrow {
  color: var(--text-muted);
  font-size: 14px;
  transition: transform var(--transition-fast);
}
.dropdown-item:hover .item-arrow {
  transform: translateX(3px);
  color: var(--accent-primary);
}

.dropdown-item.logout:hover .item-text {
  color: #ef4444;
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
}
</style>