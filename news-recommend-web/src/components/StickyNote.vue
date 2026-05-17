<template>
  <div class="sticky-note" :class="[`rotate-${rotation}`]">
    <div class="tape"></div>
    <div class="note-content">
      <slot />
    </div>
  </div>
</template>

<script setup>
defineProps({
  rotation: { type: Number, default: 1, validator: v => [1, 2, 3, 4].includes(v) }
})
</script>

<style scoped>
.sticky-note {
  background: #FFFEF0;
  padding: 24px 28px;
  position: relative;
  box-shadow: 2px 3px 12px rgba(0,0,0,0.06);
}
.tape {
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%) rotate(-2deg);
  width: 90px;
  height: 22px;
  background: rgba(255,255,255,0.55);
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.rotate-1 { transform: rotate(-0.5deg); }
.rotate-2 { transform: rotate(0.8deg); }
.rotate-3 { transform: rotate(-1.2deg); }
.rotate-4 { transform: rotate(0.5deg); }
.note-content {
  font-family: var(--font-display);
  font-style: italic;
  color: var(--text-secondary);
  line-height: 1.7;
}
</style>
