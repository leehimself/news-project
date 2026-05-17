<template>
  <div class="register-page">
    <div class="register-left">
      <div class="brand">
        <div class="brand-icon">
          <el-icon :size="32"><TrendCharts /></el-icon>
        </div>
        <h1 class="brand-name">热点推荐</h1>
        <p class="brand-desc">发现世界，从阅读开始</p>
      </div>
      <div class="magazine-deco">
        <div class="deco-quote">"</div>
        <div class="deco-vertical">发现世界</div>
        <div class="deco-page">02</div>
      </div>
    </div>

    <div class="register-right">
      <div class="register-card">
        <div class="login-brand-line">
          <span class="brand-text">JOIN · US</span>
        </div>
        <div class="card-header">
          <h2>{{ welcomeTitle }}</h2>
          <p>加入我们，开启个性化阅读之旅</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" class="register-form" @submit.prevent="handleRegister">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large" :prefix-icon="User" clearable />
          </el-form-item>

          <el-form-item prop="nickname">
            <el-input v-model="form.nickname" placeholder="请输入昵称" size="large" :prefix-icon="UserFilled" clearable />
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" :prefix-icon="Lock" show-password />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码" size="large" :prefix-icon="Lock" show-password @keyup.enter="handleRegister" />
          </el-form-item>

          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱（选填）" size="large" :prefix-icon="Message" clearable />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="register-btn" @click="handleRegister">
              {{ loading ? '注册中...' : '立即注册' }}
            </el-button>
          </el-form-item>

          <div class="login-link">
            <span>已有账号？</span>
            <a @click="$router.push('/login')">立即登录</a>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/user'
import { ElMessage } from 'element-plus'
import { TrendCharts, User, UserFilled, Lock, Message } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', nickname: '', password: '', confirmPassword: '', email: '' })

const welcomeTitle = computed(() => {
  return form.username.trim() ? `创建账户，${form.username.trim()}` : '创建账户'
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await register({ username: form.username, password: form.password, nickname: form.nickname, email: form.email })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    ElMessage.error(e.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  display: flex;
  min-height: 100vh;
}

.register-left {
  flex: 1;
  background: linear-gradient(rgba(26,36,32,0.75), rgba(26,36,32,0.85)),
              url('https://images.unsplash.com/photo-1504711434969-e33886168f5c?w=1200&auto=format&fit=crop');
  background-size: cover;
  background-position: center;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.brand {
  text-align: center;
  color: white;
  z-index: 2;
}

.brand-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-lg);
  background: var(--accent-sage);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto var(--space-lg);
  box-shadow: none;
}

.brand-name {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 700;
  margin-bottom: var(--space-sm);
  letter-spacing: -1px;
}

.brand-desc {
  font-size: 16px;
  opacity: 0.7;
  font-weight: 300;
}

.magazine-deco {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 1;
}

.deco-quote {
  position: absolute;
  top: 40px;
  left: 40px;
  font-family: var(--font-display);
  font-size: 120px;
  opacity: 0.1;
  color: #fff;
  line-height: 1;
}

.deco-vertical {
  position: absolute;
  top: 50%;
  right: 48px;
  transform: translateY(-50%);
  writing-mode: vertical-rl;
  font-family: var(--font-display);
  font-size: 18px;
  letter-spacing: 0.4em;
  color: rgba(255,255,255,0.25);
  font-weight: 500;
}

.deco-page {
  position: absolute;
  bottom: 40px;
  right: 48px;
  font-family: var(--font-mono);
  font-size: 14px;
  color: rgba(255,255,255,0.3);
  letter-spacing: 0.1em;
}

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #F9F8F4 0%, #F2F0EB 100%);
  padding: var(--space-xl);
  overflow-y: auto;
}

.register-card {
  width: 100%;
  max-width: 440px;
  padding: var(--space-2xl);
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  position: relative;
}

.card-header {
  text-align: center;
  margin-bottom: var(--space-xl);
}

.card-header h2 {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: var(--space-xs);
  transition: all 0.3s ease;
}

.card-header p {
  font-size: 14px;
  color: var(--text-secondary);
}

.register-form :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--border-light) inset !important;
  border-radius: var(--radius-md) !important;
  background: var(--bg-secondary) !important;
  padding: 4px 12px;
}

.register-form :deep(.el-input__inner) {
  font-size: 15px;
}

.register-btn {
  width: 100%;
  border-radius: var(--radius-full);
  font-size: 16px;
  height: 48px;
  font-weight: 600;
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
}
.register-btn:hover {
  background: var(--accent-terracotta);
}

.login-link {
  text-align: center;
  margin-top: var(--space-lg);
  font-size: 14px;
  color: var(--text-muted);
}

.login-link a {
  color: var(--accent-terracotta);
  font-weight: 600;
  cursor: pointer;
  margin-left: 4px;
}
.login-link a:hover {
  text-decoration: underline;
}

.login-brand-line { position: absolute; right: -40px; top: 24px; display: none; }
@media (min-width: 768px) { .login-brand-line { display: block; } }
.brand-text { writing-mode: vertical-rl; font-size: 10px; letter-spacing: 0.3em; color: var(--text-muted); font-weight: 500; }

@media (max-width: 768px) {
  .register-left { display: none; }
  .register-right { padding: var(--space-lg); }
  .register-card { padding: var(--space-xl); }
  .el-row { display: flex; flex-direction: column; }
  .el-col { width: 100% !important; max-width: 100% !important; flex: none !important; }
  h1 { font-size: 1.75rem !important; }
  h2 { font-size: 1.5rem !important; }
  img { width: 100%; height: auto; }
  .el-card { margin-bottom: 16px; }
  .el-table { overflow-x: auto; }
}
</style>
