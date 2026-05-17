<template>
  <div id="app">
    <NavBar v-if="showNavBar" />
    <div class="main-content" :class="{ 'with-nav': showNavBar }">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { onErrorCaptured } from 'vue'
import { ElMessage } from 'element-plus'
import NavBar from './components/NavBar.vue'

const route = useRoute()

const showNavBar = computed(() => {
  return route.path !== '/login' && route.path !== '/register'
})

onErrorCaptured((err) => {
  console.error('Application error:', err)
  ElMessage.error('页面发生错误，请刷新重试')
  return false
})
</script>

<style>
@import './styles/design-system.css';

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: var(--font-body);
  background: var(--bg-primary);
  color: var(--text-primary);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  line-height: 1.6;
}

.main-content.with-nav {
  padding-top: var(--navbar-height);
}

.main-content {
  min-height: 100vh;
}
</style>