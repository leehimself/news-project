<template>
  <div class="post-stamp">
    <div class="stamp-inner">
      <span class="stamp-date">{{ formattedDate }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  date: { type: [String, Date], required: true }
})

const formattedDate = computed(() => {
  const d = new Date(props.date)
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
})
</script>

<style scoped>
.post-stamp {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  border: 2px dashed var(--border-medium);
  background: var(--bg-primary);
}
.stamp-inner {
  text-align: center;
}
.stamp-date {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.2;
}
</style>
