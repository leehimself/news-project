import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'

// Initialize theme before app mount to prevent flash
const savedTheme = localStorage.getItem('dark-mode')
const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
if (savedTheme === '1' || (!savedTheme && prefersDark)) {
  document.documentElement.setAttribute('data-theme', 'dark')
}

const app = createApp(App)
app.use(createPinia())
app.use(ElementPlus)
app.use(router)
app.mount('#app')
