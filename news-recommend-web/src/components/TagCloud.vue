<template>
  <div class="tag-cloud">
    <span
      v-for="(tag, index) in tags"
      :key="tag"
      class="tag-item"
      :class="`rotate-${(index % 4) + 1}`"
      @click="$emit('click', tag)"
    >
      {{ tag }}
    </span>
  </div>
</template>

<script setup>
defineProps({
  tags: { type: Array, required: true }
})
defineEmits(['click'])
</script>

<style scoped>
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 8px;
}
.tag-item {
  font-family: var(--font-display);
  font-style: italic;
  font-size: 14px;
  padding: 6px 16px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  cursor: pointer;
  transition: all 0.25s ease;
  color: var(--text-secondary);
}
.tag-item:hover {
  background: var(--bg-secondary);
  border-color: var(--accent-terracotta);
  color: var(--accent-terracotta);
  transform: scale(1.05) rotate(0deg) !important;
}
.rotate-1 { transform: rotate(-1.5deg); }
.rotate-2 { transform: rotate(1.2deg); }
.rotate-3 { transform: rotate(-0.8deg); }
.rotate-4 { transform: rotate(1.5deg); }
</style>
