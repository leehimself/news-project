<template>
  <!-- No visible render -->
</template>
<script setup>
import { watch } from 'vue'
const props = defineProps({
  title: String,
  description: String,
})
watch(() => props.title, (t) => { if (t) document.title = t + ' | 新闻推荐系统' }, { immediate: true })
watch(() => props.description, (d) => { 
  if (d) {
    let meta = document.querySelector('meta[name="description"]')
    if (meta) meta.setAttribute('content', d)
  }
}, { immediate: true })
</script>
