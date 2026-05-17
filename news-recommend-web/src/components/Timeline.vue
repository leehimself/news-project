<template>
  <div class="timeline">
    <div v-for="(group, index) in groupedItems" :key="index" class="timeline-group">
      <div class="timeline-date">
        <PostStamp :date="group.date" />
        <span class="date-text">{{ formatDate(group.date) }}</span>
      </div>
      <div class="timeline-items">
        <slot :items="group.items" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import PostStamp from './PostStamp.vue'
const props = defineProps({
  items: { type: Array, required: true },
  dateField: { type: String, default: 'publishTime' }
})
const groupedItems = computed(() => {
  const groups = {}
  props.items.forEach(item => {
    const date = new Date(item[props.dateField]).toDateString()
    if (!groups[date]) groups[date] = { date: item[props.dateField], items: [] }
    groups[date].items.push(item)
  })
  return Object.values(groups)
})
const formatDate = (date) => {
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
}
</script>

<style scoped>
.timeline-group { display: flex; gap: 24px; margin-bottom: 32px; }
.timeline-date {
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  width: 80px; flex-shrink: 0; position: sticky; top: 100px; align-self: flex-start;
}
.date-text {
  font-size: 12px; color: var(--text-muted); text-align: center;
  writing-mode: vertical-rl; letter-spacing: 0.1em;
}
.timeline-items { flex: 1; display: flex; flex-direction: column; gap: 16px; }
@media (max-width: 768px) {
  .timeline-group { flex-direction: column; gap: 12px; }
  .timeline-date { position: static; flex-direction: row; width: auto; align-self: auto; }
  .date-text { writing-mode: horizontal-tb; }
}
</style>
