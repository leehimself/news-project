<template>
  <div id="app">
    <ReadingProgress v-if="isNewsDetail" />
    <NavBar v-if="showNavBar" />
    <div class="main-content" :class="{ 'with-nav': showNavBar }">
      <TransitionWrapper>
        <router-view />
      </TransitionWrapper>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { onErrorCaptured } from 'vue'
import NavBar from './components/NavBar.vue'
import TransitionWrapper from './components/TransitionWrapper.vue'
import ReadingProgress from './components/ReadingProgress.vue'

const route = useRoute()

const showNavBar = computed(() => {
  return route.path !== '/login' && route.path !== '/register'
})

const isNewsDetail = computed(() => {
  return route.path.startsWith('/news/')
})

onErrorCaptured((err) => {
  console.error('Application error:', err)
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
  line-height: 1.75;
}

.main-content.with-nav {
  padding-top: var(--navbar-height);
}

.main-content {
  min-height: 100vh;
}
</style>
