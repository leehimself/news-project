<template>
  <div class="daily-briefing" v-if="items.length">
    <div class="briefing-label">今日简报</div>
    <div class="briefing-ticker">
      <div class="ticker-track" :style="trackStyle">
        <span v-for="(item, i) in doubledItems" :key="i" class="ticker-item">
          <span class="dot"></span>
          {{ item }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({
  items: { type: Array, default: () => [] }
})
const doubledItems = computed(() => [...props.items, ...props.items])
const trackStyle = computed(() => ({
  animationDuration: `${props.items.length * 6}s`
}))
</script>

<style scoped>
.daily-briefing {
  display: flex; align-items: center; gap: 16px;
  padding: 12px 24px;
  background: var(--text-primary);
  color: var(--text-inverse);
  margin-bottom: 32px;
  border-radius: var(--radius-md);
}
.briefing-label {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 14px;
  white-space: nowrap;
  padding-right: 16px;
  border-right: 1px solid rgba(255,255,255,0.2);
}
.briefing-ticker {
  overflow: hidden; flex: 1;
  mask-image: linear-gradient(90deg, transparent, black 10%, black 90%, transparent);
}
.ticker-track {
  display: flex; gap: 32px; white-space: nowrap;
  animation: ticker-scroll linear infinite;
}
.ticker-item {
  display: flex; align-items: center; gap: 8px;
  font-size: 13px; opacity: 0.85;
}
.dot {
  width: 4px; height: 4px; border-radius: 50%;
  background: var(--accent-terracotta); flex-shrink: 0;
}
@keyframes ticker-scroll {
  0% { transform: translateX(0); }
  100% { transform: translateX(-50%); }
}
</style>
