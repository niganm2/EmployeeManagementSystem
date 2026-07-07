<script setup>
import { ref, onMounted } from 'vue'

const props = defineProps({
  delay: {
    type: Number,
    default: 0
  },
  duration: {
    type: Number,
    default: 500
  },
  direction: {
    type: String,
    default: 'up'
  }
})

const isVisible = ref(false)

onMounted(() => {
  setTimeout(() => {
    isVisible.value = true
  }, props.delay)
})

const getTransform = () => {
  switch (props.direction) {
    case 'up': return 'translateY(20px)'
    case 'down': return 'translateY(-20px)'
    case 'left': return 'translateX(20px)'
    case 'right': return 'translateX(-20px)'
    default: return 'translateY(20px)'
  }
}
</script>

<template>
  <div 
    class="fade-in"
    :style="{
      '--transform-start': getTransform(),
      '--duration': `${duration}ms`
    }"
    :class="{ 'fade-in--visible': isVisible }"
  >
    <slot />
  </div>
</template>

<style scoped>
.fade-in {
  opacity: 0;
  transform: var(--transform-start);
  transition: opacity var(--duration) ease, transform var(--duration) ease;
}

.fade-in--visible {
  opacity: 1;
  transform: translateY(0);
}
</style>