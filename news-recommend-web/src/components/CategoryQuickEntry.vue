<template>
  <div class="category-quick-entry" @click="$emit('click', category.id)">
    <div class="cat-image-wrapper">
      <img :src="category.cover || getDefaultCover(category.id)" class="cat-image" />
      <div class="cat-overlay"></div>
    </div>
    <div class="cat-info">
      <span class="cat-name">{{ category.name }}</span>
      <span class="cat-count">{{ category.count || 0 }} 篇</span>
    </div>
  </div>
</template>

<script setup>
import { getDefaultCover } from '../constants/categories'
defineProps({ category: { type: Object, required: true } })
defineEmits(['click'])
</script>

<style scoped>
.category-quick-entry {
  cursor: pointer; position: relative;
  border-radius: var(--radius-md); overflow: hidden;
  aspect-ratio: 16 / 10; flex-shrink: 0; width: 200px;
}
.cat-image-wrapper { position: relative; width: 100%; height: 100%; }
.cat-image { width: 100%; height: 100%; object-fit: cover; transition: transform 0.6s ease; }
.category-quick-entry:hover .cat-image { transform: scale(1.08); }
.cat-overlay {
  position: absolute; inset: 0;
  background: linear-gradient(to top, rgba(26,36,32,0.8) 0%, transparent 60%);
}
.cat-info {
  position: absolute; bottom: 0; left: 0; right: 0;
  padding: 16px; color: white;
}
.cat-name { font-family: var(--font-display); font-size: 18px; font-weight: 600; display: block; }
.cat-count { font-size: 12px; opacity: 0.7; }
</style>
