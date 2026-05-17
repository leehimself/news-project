<template>
  <div class="not-found">
    <div class="not-found-content">
      <h1>404</h1>
      <div class="divider"></div>
      <p>页面未找到</p>
      <span class="hint">您访问的页面可能已被移除或暂时不可用</span>
      <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
    </div>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 64px);
  background: var(--bg-primary);
  padding: var(--space-xl);
}

.not-found-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  max-width: 480px;
}

.not-found h1 {
  font-family: var(--font-display);
  font-size: 120px;
  color: var(--accent-primary);
  margin: 0;
  line-height: 1;
  opacity: 0.9;
}

.divider {
  width: 48px;
  height: 3px;
  background: linear-gradient(90deg, var(--accent-primary), var(--accent-light));
  border-radius: 2px;
  margin: var(--space-md) 0;
}

.not-found p {
  font-family: var(--font-display);
  font-size: 24px;
  color: var(--text-primary);
  margin: 0 0 var(--space-sm);
  font-weight: 600;
}

.hint {
  font-size: 15px;
  color: var(--text-secondary);
  margin: 0 0 var(--space-xl);
  line-height: 1.6;
}

.not-found :deep(.el-button) {
  border-radius: var(--radius-md);
  padding: 12px 32px;
  font-size: 15px;
  background: var(--accent-primary);
  border-color: var(--accent-primary);
}

.not-found :deep(.el-button:hover) {
  background: var(--accent-light);
  border-color: var(--accent-light);
}
</style>
