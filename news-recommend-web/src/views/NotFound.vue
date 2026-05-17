<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面未找到</p>
    <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}
.not-found h1 {
  font-size: 120px;
  color: #409eff;
  margin: 0;
}
.not-found p {
  font-size: 18px;
  color: #909399;
  margin: 16px 0 32px;
}
</style>