<template>
  <div class="navbar">
    <div class="container">
      <div class="logo" @click="isLoggedIn ? $router.push('/home') : null">
        <el-icon :size="28"><TrendCharts /></el-icon>
        <span>新闻热点推荐</span>
      </div>
      
      <div class="nav-links" v-if="isLoggedIn">
        <el-menu mode="horizontal" :ellipsis="false" router>
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/search">搜索</el-menu-item>
          <el-menu-item v-if="isAdmin" index="/admin">管理后台</el-menu-item>
        </el-menu>
        
        <div class="user-area">
          <el-dropdown>
            <span class="user-info">
              <el-avatar :size="32" :src="avatarUrl" icon="User" />
              <span class="nickname" :title="displayNickname">{{ displayNickname }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/favorites')">我的收藏</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const isLoggedIn = ref(false)
const nickname = ref('')
const username = ref('用户')
const avatar = ref('')

const avatarUrl = computed(() => {
  if (avatar.value) {
    return `http://localhost:8080${avatar.value}`
  }
  return ''
})

const displayNickname = computed(() => {
  const name = nickname.value || username.value || '用户'
  if (name.length > 8) {
    return name.substring(0, 8) + '...'
  }
  return name
})

const isAdmin = computed(() => {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  return userInfo.isAdmin === true
})

const updateLoginState = () => {
  isLoggedIn.value = !!localStorage.getItem('token')
  nickname.value = localStorage.getItem('nickname') || ''
  username.value = localStorage.getItem('username') || '用户'
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  avatar.value = userInfo.avatar || ''
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('nickname')
    localStorage.removeItem('userInfo')
    updateLoginState()
    ElMessage.success('已退出登录')
    router.push('/login')
  }).catch(() => {})
}

const handleStorageChange = (e) => {
  if (e.key === 'token' || e.key === 'username' || e.key === 'nickname') {
    updateLoginState()
  }
}

onMounted(() => {
  updateLoginState()
  window.addEventListener('storage', handleStorageChange)
  window.addEventListener('login-success', updateLoginState)
})

onUnmounted(() => {
  window.removeEventListener('storage', handleStorageChange)
  window.removeEventListener('login-success', updateLoginState)
})
</script>

<style scoped>
.navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #409eff;
  font-size: 18px;
  font-weight: bold;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 20px;
}

.el-menu {
  border-bottom: none;
}

.user-area {
  margin-left: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.user-info:hover,
.user-info:focus,
.user-info:active {
  outline: none;
  border: none;
  box-shadow: none;
}

.nickname {
  color: #606266;
  font-size: 14px;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 768px) {
  .container {
    padding: 0 15px;
  }
  
  .logo span {
    display: none;
  }
  
  .nav-links {
    gap: 10px;
  }
  
  .nickname {
    display: none;
  }
}

@media (max-width: 480px) {
  .el-menu {
    display: none;
  }
}
</style>
