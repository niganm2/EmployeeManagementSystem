<script setup>
defineProps({
  color: {
    type: String,
    default: 'purple'
  },
  hover: {
    type: Boolean,
    default: true
  }
})

const colorMap = {
  purple: {
    glow: 'rgba(102, 126, 234, 0.4)',
    border: 'rgba(102, 126, 234, 0.3)'
  },
  pink: {
    glow: 'rgba(245, 87, 108, 0.4)',
    border: 'rgba(245, 87, 108, 0.3)'
  },
  blue: {
    glow: 'rgba(59, 130, 246, 0.4)',
    border: 'rgba(59, 130, 246, 0.3)'
  },
  green: {
    glow: 'rgba(34, 197, 94, 0.4)',
    border: 'rgba(34, 197, 94, 0.3)'
  },
  orange: {
    glow: 'rgba(249, 115, 22, 0.4)',
    border: 'rgba(249, 115, 22, 0.3)'
  }
}
</script>

<template>
  <div 
    :class="[
      'glow-card',
      { 'glow-card--hover': hover }
    ]"
    :style="{
      '--glow-color': colorMap[color]?.glow || colorMap.purple.glow,
      '--border-color': colorMap[color]?.border || colorMap.purple.border
    }"
  >
    <slot />
  </div>
</template>

<style scoped>
.glow-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 20px var(--glow-color);
  transition: all 0.3s ease;
}

.glow-card--hover:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px var(--glow-color);
}
</style>