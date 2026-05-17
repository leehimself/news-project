<template>
  <div class="achievement-badge" :class="{ unlocked: unlocked }">
    <div class="badge-icon">{{ icon }}</div>
    <div class="badge-info">
      <span class="badge-name">{{ name }}</span>
      <span class="badge-desc">{{ desc }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, required: true },
  name: { type: String, required: true },
  desc: { type: String, required: true },
  unlocked: { type: Boolean, default: false }
})
</script>

<style scoped>
.achievement-badge {
  display: flex; align-items: center; gap: 12px;
  padding: 16px; background: var(--bg-secondary);
  border: 1px solid var(--border-light); border-radius: var(--radius-lg);
  opacity: 0.5; transition: all 0.3s ease;
}
.achievement-badge.unlocked {
  opacity: 1; background: var(--bg-elevated); box-shadow: var(--shadow-sm);
}
.badge-icon { font-size: 28px; flex-shrink: 0; }
.badge-info { display: flex; flex-direction: column; }
.badge-name { font-weight: 600; font-size: 14px; color: var(--text-primary); }
.badge-desc { font-size: 12px; color: var(--text-muted); margin-top: 2px; }
</style>
