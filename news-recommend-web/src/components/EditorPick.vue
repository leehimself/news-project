<template>
  <div class="editor-pick" @click="$emit('click', news.id)">
    <div class="push-pin"></div>
    <div class="pick-image-wrapper">
      <img :src="news.coverImage || getDefaultCover(news.id)" class="pick-image" />
    </div>
    <div class="pick-content">
      <span class="pick-label">Editor's Pick</span>
      <h3 class="pick-title">{{ news.title }}</h3>
      <p class="pick-summary">{{ stripHtml(news.summary) }}</p>
    </div>
  </div>
</template>

<script setup>
import { stripHtml } from '../utils/formatters'
import { getDefaultCover } from '../constants/categories'
defineProps({ news: { type: Object, required: true } })
defineEmits(['click'])
</script>

<style scoped>
.editor-pick {
  cursor: pointer; position: relative;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: transform 0.4s ease, box-shadow 0.4s ease;
}
.editor-pick:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
}
.push-pin {
  position: absolute; top: 14px; left: 14px;
  width: 14px; height: 14px; border-radius: 50%;
  background: radial-gradient(circle at 30% 30%, #D4957A, #C27B66);
  box-shadow: 1px 2px 4px rgba(0,0,0,0.2);
  z-index: 5;
}
.pick-image-wrapper { aspect-ratio: 16 / 10; overflow: hidden; }
.pick-image { width: 100%; height: 100%; object-fit: cover; transition: transform 0.7s ease; }
.editor-pick:hover .pick-image { transform: scale(1.06); }
.pick-content { padding: 20px 24px; }
.pick-label {
  font-family: var(--font-display); font-style: italic;
  font-size: 12px; color: var(--accent-terracotta); letter-spacing: 0.05em;
}
.pick-title {
  font-family: var(--font-display); font-size: 18px; font-weight: 600;
  margin: 6px 0 10px; line-height: 1.4; color: var(--text-primary);
}
.pick-summary {
  font-size: 13px; color: var(--text-secondary); line-height: 1.6;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
</style>
