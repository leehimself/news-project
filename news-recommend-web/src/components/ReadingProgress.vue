<template>
  <div class="reading-progress-bar" :style="{ width: progress + '%' }"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const progress = ref(0)
let rafId = null

const updateProgress = () => {
  const scrollTop = window.scrollY || document.documentElement.scrollTop
  const docHeight = document.documentElement.scrollHeight - document.documentElement.clientHeight
  progress.value = docHeight > 0 ? (scrollTop / docHeight) * 100 : 0
  rafId = requestAnimationFrame(updateProgress)
}

onMounted(() => { rafId = requestAnimationFrame(updateProgress) })
onUnmounted(() => { if (rafId) cancelAnimationFrame(rafId) })
</script>

<style scoped>
.reading-progress-bar {
  position: fixed;
  top: 0; left: 0;
  height: 3px;
  background: linear-gradient(90deg, #8C9A84, #C27B66);
  z-index: 1000;
  transition: width 0.1s linear;
}
</style>
