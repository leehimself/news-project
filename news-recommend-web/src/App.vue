<template>
  <div id="app">
    <NavBar v-if="showNavBar" />
    <div class="main-content" :class="{ 'with-nav': showNavBar }">
      <router-view v-slot="{ Component }">
        <keep-alive>
          <component :is="Component" v-if="$route.meta.keepAlive" />
        </keep-alive>
        <component :is="Component" v-if="!$route.meta.keepAlive" />
      </router-view>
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
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  background: #f5f7fa;
}

.main-content.with-nav {
  padding-top: 64px;
}
</style>
