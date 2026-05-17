<template>
  <div class="stat-card">
    <div class="stat-icon" :style="{ background: iconBg }">
      <el-icon :size="24"><component :is="icon" /></el-icon>
    </div>
    <div class="stat-info">
      <span class="stat-value">{{ value }}</span>
      <span class="stat-label">{{ label }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, required: true },
  iconBg: { type: String, default: 'var(--accent-sage)' },
  value: { type: [String, Number], required: true },
  label: { type: String, required: true }
})
</script>

<style scoped>
.stat-card {
  display: flex; align-items: center; gap: 16px;
  padding: 24px; background: var(--bg-elevated);
  border: 1px solid var(--border-light); border-radius: var(--radius-lg);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.stat-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-md); }
.stat-icon {
  width: 48px; height: 48px; border-radius: var(--radius-md);
  display: flex; align-items: center; justify-content: center;
  color: white; flex-shrink: 0;
}
.stat-info { display: flex; flex-direction: column; }
.stat-value {
  font-family: var(--font-mono); font-size: 28px; font-weight: 600;
  color: var(--text-primary); line-height: 1.2;
}
.stat-label { font-size: 13px; color: var(--text-muted); margin-top: 2px; }
</style>
