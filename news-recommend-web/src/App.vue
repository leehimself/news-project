<template>
  <div class="grid-lines">
    <div class="grid-line" style="left:5%"></div>
    <div class="grid-line" style="left:33.33%"></div>
    <div class="grid-line" style="left:66.66%"></div>
    <div class="grid-line" style="left:95%"></div>
  </div>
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

<style scoped>
.grid-lines { display: none; }
@media (min-width: 1024px) {
  .grid-lines { display: block; }
  .grid-line {
    position: fixed;
    top: 0;
    height: 100vh;
    width: 1px;
    background: rgba(26, 26, 26, 0.10);
    pointer-events: none;
    z-index: 0;
  }
}
</style>