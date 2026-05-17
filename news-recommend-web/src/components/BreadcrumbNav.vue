<template>
  <nav class="breadcrumb">
    <span
      v-for="(item, index) in items"
      :key="index"
      class="breadcrumb-item"
    >
      <a v-if="item.to" @click="$router.push(item.to)">{{ item.label }}</a>
      <span v-else class="current">{{ item.label }}</span>
      <span v-if="index < items.length - 1" class="separator">/</span>
    </span>
  </nav>
</template>

<script setup>
defineProps({
  items: { type: Array, required: true }
})
</script>

<style scoped>
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 16px;
}
.breadcrumb-item a {
  cursor: pointer;
  transition: color 0.2s;
}
.breadcrumb-item a:hover {
  color: var(--accent-terracotta);
}
.breadcrumb-item .current {
  color: var(--text-primary);
  font-weight: 500;
}
.separator {
  margin: 0 4px;
  opacity: 0.4;
}
</style>
