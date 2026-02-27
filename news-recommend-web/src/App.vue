<template>
  <div id="app">
    <el-container>
      <el-header>
        <NavBar />
      </el-header>
      <el-main>
        <router-view />
      </el-main>
      <el-footer>
        <p>&copy;  新闻热点推荐系统 - 基于SpringBoot与Redis缓存</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
</script>

<style>
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.el-header {
  padding: 0;
  height: auto !important;
}

.el-main {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}

.el-footer {
  background-color: #2c3e50;
  color: #fff;
  text-align: center;
  padding: 20px;
}
</style>
