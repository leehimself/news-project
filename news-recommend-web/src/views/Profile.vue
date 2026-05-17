<template>
  <div class="profile-container">
    <!-- Header -->
    <div class="profile-header-card">
      <div class="profile-avatar-wrapper">
        <el-avatar :size="100" :src="avatarUrl" icon="User" />
        <div class="avatar-overlay" @click="triggerFileInput">
          <el-icon :size="20"><Camera /></el-icon>
          <span>更换头像</span>
        </div>
      </div>
      <div class="profile-meta">
        <div class="profile-name-row">
          <h2 class="profile-username">{{ userInfo.username }}</h2>
          <el-tag v-if="userInfo.nickname" type="info" size="small" class="profile-nickname-tag">{{ userInfo.nickname }}</el-tag>
          <el-tag type="success" size="small" class="profile-role">读者</el-tag>
        </div>
        <p class="profile-join">加入于 {{ formatTime(userInfo.createTime) }}</p>
      </div>
      <input 
        ref="fileInput" 
        type="file" 
        accept=".jpg,.jpeg,.png" 
        style="display: none" 
        @change="handleAvatarChange"
      />
    </div>

    <!-- Stats Overview -->
    <div class="profile-section stats-section">
      <h3 class="section-title">数据概览</h3>
      <div class="stats-grid">
        <StatCard icon="Reading" iconBg="var(--accent-sage)" :value="stats.weeklyRead" label="本周阅读" />
        <StatCard icon="Star" iconBg="var(--accent-terracotta)" :value="stats.totalCollect" label="累计收藏" />
        <StatCard icon="DocumentAdd" iconBg="var(--accent-clay)" :value="stats.totalPost" label="发表文章" />
      </div>
    </div>

    <!-- Reading Timeline -->
    <div class="profile-section timeline-section">
      <h3 class="section-title">阅读足迹</h3>
      <Timeline v-if="readingHistory.length" :items="readingHistory" dateField="readTime">
        <template #default="{ items }">
          <div v-for="item in items" :key="item.id" class="history-item" @click="goToDetail(item.id)">
            <div class="history-cover" v-if="item.cover">
              <img :src="item.cover" alt="" />
            </div>
            <div class="history-content">
              <span class="history-title">{{ item.title }}</span>
              <span class="history-source">{{ item.source }} · 阅读 {{ item.readCount }}次</span>
            </div>
            <el-icon class="history-arrow"><ArrowRight /></el-icon>
          </div>
        </template>
      </Timeline>
      <el-empty v-else description="暂无阅读记录" :image-size="100" />
    </div>

    <!-- Achievement Badges -->
    <div class="profile-section badges-section">
      <h3 class="section-title">成就徽章</h3>
      <div class="badges-grid">
        <BadgeAchievement icon="🏆" name="连续阅读7天" desc="保持连续阅读一周" :unlocked="achievements.streak7" />
        <BadgeAchievement icon="📚" name="阅读100篇" desc="累计阅读100篇新闻" :unlocked="achievements.read100" />
        <BadgeAchievement icon="✍️" name="发表首篇" desc="发布第一篇文章" :unlocked="achievements.firstPost" />
        <BadgeAchievement icon="🌟" name="收藏50篇" desc="累计收藏50篇新闻" :unlocked="achievements.collect50" />
        <BadgeAchievement icon="🔥" name="热度贡献者" desc="获得100次点赞" :unlocked="achievements.hotContributor" />
      </div>
    </div>

    <!-- Favorites Management -->
    <div class="profile-section favorites-section">
      <h3 class="section-title">我的收藏</h3>
      <el-collapse v-model="activeFavorites">
        <el-collapse-item title="默认收藏夹" name="default">
          <div v-if="defaultFavorites.length" class="favorites-list">
            <div v-for="item in defaultFavorites" :key="item.id" class="favorite-item" @click="goToDetail(item.id)">
              <span class="favorite-title">{{ item.title }}</span>
              <span class="favorite-time">{{ formatTime(item.collectTime) }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无收藏" :image-size="80" />
        </el-collapse-item>
      </el-collapse>
    </div>

    <!-- Account Settings -->
    <div class="profile-section settings-section">
      <h3 class="section-title">账号设置</h3>
      <div class="settings-grid">
        <div class="settings-card">
          <h4>基本信息</h4>
          <el-form label-width="100px">
            <el-form-item label="用户名">
              <div class="info-row">
                <span v-if="!editingUsername" class="info-value">{{ userInfo.username }}</span>
                <el-input 
                  v-else 
                  v-model="newUsername" 
                  placeholder="请输入新用户名"
                  maxlength="20"
                  show-word-limit
                  style="width: 200px"
                />
                <el-button 
                  v-if="!editingUsername" 
                  type="primary" 
                  link 
                  @click="startEditUsername"
                >
                  修改
                </el-button>
                <template v-else>
                  <el-button type="primary" @click="saveUsername" :loading="usernameLoading">保存</el-button>
                  <el-button @click="cancelEditUsername">取消</el-button>
                </template>
              </div>
            </el-form-item>

            <el-form-item label="昵称">
              <div class="info-row">
                <span v-if="!editingNickname" class="info-value">{{ userInfo.nickname || '未设置' }}</span>
                <el-input 
                  v-else 
                  v-model="newNickname" 
                  placeholder="请输入昵称"
                  maxlength="12"
                  show-word-limit
                  style="width: 200px"
                />
                <el-button 
                  v-if="!editingNickname" 
                  type="primary" 
                  link 
                  @click="startEditNickname"
                >
                  修改
                </el-button>
                <template v-else>
                  <el-button type="primary" @click="saveNickname" :loading="nicknameLoading">保存</el-button>
                  <el-button @click="cancelEditNickname">取消</el-button>
                </template>
              </div>
            </el-form-item>

            <el-form-item label="注册时间">
              <span class="info-value">{{ formatTime(userInfo.createTime) }}</span>
            </el-form-item>
          </el-form>
        </div>

        <div class="settings-card">
          <h4>修改密码</h4>
          <el-form 
            ref="passwordFormRef" 
            :model="passwordForm" 
            :rules="passwordRules" 
            label-width="100px"
            style="max-width: 400px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input 
                v-model="passwordForm.oldPassword" 
                type="password" 
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input 
                v-model="passwordForm.newPassword" 
                type="password" 
                placeholder="请输入新密码(8-20位，包含字母和数字)"
                show-password
              />
              <div class="password-strength" v-if="passwordForm.newPassword">
                <span>密码强度：</span>
                <el-progress 
                  :percentage="passwordStrength.percentage" 
                  :color="passwordStrength.color"
                  :stroke-width="8"
                  style="width: 150px"
                />
                <span :style="{ color: passwordStrength.color }">{{ passwordStrength.text }}</span>
              </div>
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input 
                v-model="passwordForm.confirmPassword" 
                type="password" 
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="passwordLoading">
                修改密码
              </el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>

    <el-dialog v-model="avatarDialogVisible" title="头像预览" width="400px">
      <div class="avatar-preview">
        <img :src="previewAvatar" alt="头像预览" />
      </div>
      <template #footer>
        <el-button @click="avatarDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="uploadAvatarFile" :loading="avatarLoading">确认上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from '../utils/message'
import { getUserInfo, updateUserInfo, updatePassword, updateUsername, uploadAvatar } from '../api/user'
import { getAvatarUrl } from '../utils/formatters'
import { useAuthStore } from '../stores/auth'
import { Camera, ArrowRight } from '@element-plus/icons-vue'
import StatCard from '../components/StatCard.vue'
import Timeline from '../components/Timeline.vue'
import BadgeAchievement from '../components/BadgeAchievement.vue'

const router = useRouter()
const userId = ref(localStorage.getItem('userId'))
const userInfo = ref({})
const fileInput = ref(null)
const authStore = useAuthStore()
const avatarDialogVisible = ref(false)
const previewAvatar = ref('')
const selectedFile = ref(null)
const avatarLoading = ref(false)

const editingUsername = ref(false)
const editingNickname = ref(false)
const newUsername = ref('')
const newNickname = ref('')
const usernameLoading = ref(false)
const nicknameLoading = ref(false)

const passwordFormRef = ref(null)
const passwordLoading = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const activeFavorites = ref(['default'])

// Mock stats & achievements
const stats = ref({
  weeklyRead: 42,
  totalCollect: 18,
  totalPost: 3
})

const achievements = ref({
  streak7: true,
  read100: true,
  firstPost: true,
  collect50: false,
  hotContributor: false
})

const readingHistory = ref([])
const loadReadingHistory = () => {
  try {
    const raw = localStorage.getItem('readingHistory')
    if (raw) {
      readingHistory.value = JSON.parse(raw)
      return
    }
  } catch (e) {}
  readingHistory.value = [
    { id: 1, title: '人工智能新突破：GPT-5 传闻汇总', source: '科技日报', readTime: new Date(Date.now() - 86400000).toISOString(), readCount: 1200, cover: '' },
    { id: 2, title: '新能源车企发布季度财报', source: '财经周刊', readTime: new Date(Date.now() - 172800000).toISOString(), readCount: 890, cover: '' },
    { id: 3, title: '世界杯淘汰赛精彩回顾', source: '体育频道', readTime: new Date(Date.now() - 259200000).toISOString(), readCount: 2100, cover: '' }
  ]
}

const defaultFavorites = ref([])
const loadFavorites = () => {
  try {
    const raw = localStorage.getItem('userFavorites')
    if (raw) {
      defaultFavorites.value = JSON.parse(raw)
      return
    }
  } catch (e) {}
  defaultFavorites.value = [
    { id: 1, title: '人工智能新突破：GPT-5 传闻汇总', collectTime: new Date(Date.now() - 86400000 * 2).toISOString() },
    { id: 2, title: '新能源车企发布季度财报', collectTime: new Date(Date.now() - 86400000 * 5).toISOString() }
  ]
}

const goToDetail = (id) => {
  router.push(`/news/${id}`)
}

const validatePass = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请输入新密码'))
  } else if (value.length < 8 || value.length > 20) {
    callback(new Error('密码长度为8-20位'))
  } else if (!/^(?=.*[a-zA-Z])(?=.*\d).+$/.test(value)) {
    callback(new Error('密码必须包含字母和数字'))
  } else {
    if (passwordForm.confirmPassword !== '') {
      passwordFormRef.value.validateField('confirmPassword')
    }
    callback()
  }
}

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, validator: validatePass, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass2, trigger: 'blur' }
  ]
}

const passwordStrength = computed(() => {
  const pwd = passwordForm.newPassword
  if (!pwd) return { percentage: 0, color: '#e6a23c', text: '' }
  
  let score = 0
  if (pwd.length >= 8) score += 25
  if (pwd.length >= 12) score += 15
  if (/[a-z]/.test(pwd)) score += 15
  if (/[A-Z]/.test(pwd)) score += 15
  if (/\d/.test(pwd)) score += 15
  if (/[!@#$%^&*(),.?":{}|<>]/.test(pwd)) score += 15
  
  if (score <= 40) return { percentage: score, color: '#f56c6c', text: '弱' }
  if (score <= 70) return { percentage: score, color: '#e6a23c', text: '中' }
  return { percentage: Math.min(score, 100), color: '#67c23a', text: '强' }
})

const avatarUrl = computed(() => getAvatarUrl(userInfo.value.avatar))

const fetchUserInfo = async () => {
  try {
    const res = await getUserInfo(userId.value)
    userInfo.value = res.data
  } catch (e) {
    message.error('获取用户信息失败')
  }
}

const triggerFileInput = () => {
  fileInput.value.click()
}

const handleAvatarChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  
  if (!['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)) {
    message.error('只支持JPG和PNG格式的图片')
    return
  }
  
  if (file.size > 2 * 1024 * 1024) {
    message.error('图片大小不能超过2MB')
    return
  }
  
  selectedFile.value = file
  previewAvatar.value = URL.createObjectURL(file)
  avatarDialogVisible.value = true
  e.target.value = ''
}

const uploadAvatarFile = async () => {
  if (!selectedFile.value) return
  
  avatarLoading.value = true
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    formData.append('userId', userId.value)
    
    const res = await uploadAvatar(formData)
    userInfo.value.avatar = res.data.avatarUrl
    authStore.updateUserInfo({ avatar: res.data.avatarUrl })
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    avatarDialogVisible.value = false
    message.success('头像上传成功')
  } catch (e) {
    message.error(e.message || '头像上传失败')
  } finally {
    avatarLoading.value = false
  }
}

const startEditUsername = () => {
  newUsername.value = userInfo.value.username
  editingUsername.value = true
}

const cancelEditUsername = () => {
  editingUsername.value = false
  newUsername.value = ''
}

const saveUsername = async () => {
  const username = newUsername.value.trim()
  
  if (!username) {
    message.error('用户名不能为空')
    return
  }
  
  if (username.length < 3 || username.length > 20) {
    message.error('用户名长度为3-20个字符')
    return
  }
  
  if (!/^[a-zA-Z0-9_\u4e00-\u9fa5]+$/.test(username)) {
    message.error('用户名只能包含字母、数字、下划线和中文')
    return
  }
  
  if (username === userInfo.value.username) {
    editingUsername.value = false
    return
  }
  
  usernameLoading.value = true
  try {
    await updateUsername({
      userId: userId.value,
      newUsername: username
    })
    userInfo.value.username = username
    localStorage.setItem('username', username)
    editingUsername.value = false
    message.success('用户名修改成功')
  } catch (e) {
    message.error(e.message || '用户名修改失败')
  } finally {
    usernameLoading.value = false
  }
}

const startEditNickname = () => {
  newNickname.value = userInfo.value.nickname || ''
  editingNickname.value = true
}

const cancelEditNickname = () => {
  editingNickname.value = false
  newNickname.value = ''
}

const saveNickname = async () => {
  const nickname = newNickname.value.trim()
  
  if (nickname.length < 2 || nickname.length > 12) {
    message.error('昵称长度为2-12个字符')
    return
  }
  
  if (/[<>\"\'\\\/]/.test(nickname)) {
    message.error('昵称不能包含特殊字符')
    return
  }
  
  nicknameLoading.value = true
  try {
    await updateUserInfo({
      id: userId.value,
      nickname: nickname
    })
    userInfo.value.nickname = nickname
    localStorage.setItem('nickname', nickname)
    editingNickname.value = false
    message.success('昵称修改成功')
  } catch (e) {
    message.error(e.message || '昵称修改失败')
  } finally {
    nicknameLoading.value = false
  }
}

const changePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  passwordLoading.value = true
  try {
    await updatePassword({
      userId: userId.value,
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    message.success('密码修改成功，请重新登录')
    resetPasswordForm()
    
    setTimeout(() => {
      authStore.clearAuth()
      window.location.href = '/login'
    }, 1500)
  } catch (e) {
    message.error(e.message || '密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

const resetPasswordForm = () => {
  passwordFormRef.value?.resetFields()
}

const formatTime = (time) => {
  if (!time) return '未知'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  fetchUserInfo()
  loadReadingHistory()
  loadFavorites()
})
</script>

<style scoped>
.profile-container {
  max-width: 900px;
  margin: 0 auto;
  padding: var(--space-xl);
  display: flex;
  flex-direction: column;
  gap: var(--space-xl);
}

.profile-header-card {
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  padding: var(--space-2xl);
  display: flex;
  align-items: center;
  gap: var(--space-xl);
  position: relative;
  overflow: hidden;
}

.profile-header-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #8C9A84, #C27B66);
}

.profile-avatar-wrapper {
  position: relative;
  cursor: pointer;
  padding: 4px;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #8C9A84, #C27B66, #8C9A84);
  flex-shrink: 0;
}

.profile-avatar-wrapper :deep(.el-avatar) {
  border: 3px solid transparent;
  box-sizing: border-box;
  display: block;
}

.avatar-overlay {
  position: absolute;
  inset: 4px;
  border-radius: 50%;
  background: rgba(28, 25, 23, 0.5);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s ease;
  gap: 4px;
  backdrop-filter: blur(2px);
}

.profile-avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.profile-meta {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
}

.profile-name-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  flex-wrap: wrap;
}

.profile-username {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.profile-nickname-tag {
  font-size: 12px;
}

.profile-role {
  font-size: 12px;
}

.profile-join {
  font-size: 13px;
  color: var(--text-muted);
  margin: 0;
}

.profile-section {
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  padding: var(--space-2xl);
}

.section-title {
  font-family: var(--font-display);
  font-size: 18px;
  color: var(--text-primary);
  margin: 0 0 var(--space-lg);
  display: inline-block;
  border-bottom: 2px solid #C27B66;
  padding-bottom: 4px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-lg);
}

.history-item {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-md);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s ease;
}

.history-item:hover {
  background: var(--bg-primary);
  box-shadow: var(--shadow-sm);
}

.history-cover {
  width: 80px;
  height: 60px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  flex-shrink: 0;
  background: var(--bg-primary);
}

.history-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.history-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.history-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-source {
  font-size: 12px;
  color: var(--text-muted);
}

.history-arrow {
  color: var(--text-muted);
  flex-shrink: 0;
}

.badges-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: var(--space-md);
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.favorite-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-sm) var(--space-md);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s ease;
}

.favorite-item:hover {
  background: var(--bg-primary);
}

.favorite-title {
  font-size: 14px;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.favorite-time {
  font-size: 12px;
  color: var(--text-muted);
  flex-shrink: 0;
}

.settings-grid {
  display: flex;
  flex-direction: column;
  gap: var(--space-xl);
}

.settings-card h4 {
  margin: 0 0 var(--space-lg) 0;
  color: var(--text-primary);
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  display: inline-block;
  border-bottom: 2px solid #C27B66;
  padding-bottom: 4px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  flex-wrap: wrap;
}

.info-value {
  color: var(--text-secondary);
  font-size: 14px;
  font-weight: 500;
}

.password-strength {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-xs);
  font-size: 12px;
  color: var(--text-muted);
}

.avatar-preview {
  display: flex;
  justify-content: center;
}

.avatar-preview img {
  max-width: 100%;
  max-height: 300px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

:deep(.el-button--primary) {
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  border-radius: var(--radius-full);
}

:deep(.el-button--primary:hover) {
  background: var(--accent-terracotta);
}

:deep(.el-button:not(.el-button--primary)) {
  border: 1px solid var(--text-primary);
  background: transparent;
  border-radius: var(--radius-full);
  color: var(--text-primary);
}

:deep(.el-button:not(.el-button--primary):hover) {
  background: var(--text-primary);
  color: var(--text-inverse);
}

:deep(.el-input__wrapper) {
  border-radius: var(--radius-md) !important;
  box-shadow: 0 0 0 1px var(--border-medium) inset !important;
  background: var(--bg-secondary) !important;
}

:deep(.el-dialog) {
  border-radius: var(--radius-lg);
}

:deep(.el-form-item__label) {
  color: var(--text-primary);
  font-weight: 500;
}

:deep(.el-collapse) {
  border: none;
}

:deep(.el-collapse-item__header) {
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  padding: 0 var(--space-md);
  font-size: 14px;
  color: var(--text-primary);
  border: none;
}

:deep(.el-collapse-item__wrap) {
  background: transparent;
  border: none;
}

:deep(.el-collapse-item__content) {
  padding: var(--space-md) 0 0;
}

@media (max-width: 768px) {
  .profile-container {
    padding: var(--space-md);
    gap: var(--space-lg);
  }

  .profile-header-card {
    flex-direction: column;
    text-align: center;
    padding: var(--space-xl);
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .badges-grid {
    grid-template-columns: 1fr;
  }

  .profile-section {
    padding: var(--space-lg);
  }

  .info-row {
    flex-wrap: wrap;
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
