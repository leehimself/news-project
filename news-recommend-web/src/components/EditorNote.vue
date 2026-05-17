<template>
  <div class="editor-note-wrapper">
    <StickyNote :rotation="rotation">
      <div class="editor-note">
        <span class="note-quote">"</span>
        <p class="note-text">{{ text }}</p>
        <span class="note-author">— {{ author }}</span>
      </div>
    </StickyNote>
  </div>
</template>

<script setup>
import StickyNote from './StickyNote.vue'
defineProps({
  text: { type: String, required: true },
  author: { type: String, default: '编辑团队' },
  rotation: { type: Number, default: 1 }
})
</script>

<style scoped>
.editor-note-wrapper { max-width: 480px; margin: 0 auto; }
.editor-note { position: relative; }
.note-quote {
  font-family: var(--font-display); font-size: 48px; line-height: 1;
  color: var(--accent-terracotta); opacity: 0.3;
  position: absolute; top: -8px; left: -8px;
}
.note-text {
  font-family: var(--font-display); font-style: italic;
  font-size: 16px; line-height: 1.7; color: var(--text-secondary);
  padding-left: 16px;
}
.note-author {
  display: block; text-align: right; font-size: 13px;
  color: var(--text-muted); margin-top: 12px;
  font-family: var(--font-body); font-style: normal;
}
</style>
