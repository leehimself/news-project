<template>
  <svg viewBox="0 0 200 12" class="wavy-divider" :style="{ color: color }">
    <path 
      d="M0,6 Q25,0 50,6 T100,6 T150,6 T200,6" 
      fill="none" 
      stroke="currentColor" 
      stroke-width="1.5"
      stroke-linecap="round"
    />
  </svg>
</template>

<script setup>
defineProps({
  color: { type: String, default: 'currentColor' }
})
</script>

<style scoped>
.wavy-divider {
  width: 100%;
  height: 12px;
  display: block;
}
</style>
