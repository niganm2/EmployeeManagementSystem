<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref(null)
let ctx = null
let animationId = null
let particles = []

const props = defineProps({
  colors: {
    type: Array,
    default: () => ['#667eea', '#764ba2', '#f093fb', '#f5576c']
  },
  particleCount: {
    type: Number,
    default: 50
  }
})

function createParticles() {
  particles = []
  for (let i = 0; i < props.particleCount; i++) {
    particles.push({
      x: Math.random() * window.innerWidth,
      y: Math.random() * window.innerHeight,
      vx: (Math.random() - 0.5) * 0.5,
      vy: (Math.random() - 0.5) * 0.5,
      radius: Math.random() * 3 + 1,
      color: props.colors[Math.floor(Math.random() * props.colors.length)],
      alpha: Math.random() * 0.5 + 0.2
    })
  }
}

function animate() {
  if (!ctx) return
  
  ctx.fillStyle = 'rgba(0, 0, 0, 0.05)'
  ctx.fillRect(0, 0, window.innerWidth, window.innerHeight)
  
  particles.forEach((p, index) => {
    p.x += p.vx
    p.y += p.vy
    
    if (p.x < 0 || p.x > window.innerWidth) p.vx *= -1
    if (p.y < 0 || p.y > window.innerHeight) p.vy *= -1
    
    ctx.beginPath()
    ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
    ctx.fillStyle = p.color
    ctx.globalAlpha = p.alpha
    ctx.fill()
    
    particles.forEach((p2, index2) => {
      if (index === index2) return
      const dx = p.x - p2.x
      const dy = p.y - p2.y
      const distance = Math.sqrt(dx * dx + dy * dy)
      
      if (distance < 150) {
        ctx.beginPath()
        ctx.moveTo(p.x, p.y)
        ctx.lineTo(p2.x, p2.y)
        ctx.strokeStyle = p.color
        ctx.globalAlpha = (150 - distance) / 150 * 0.2
        ctx.stroke()
      }
    })
  })
  
  ctx.globalAlpha = 1
  animationId = requestAnimationFrame(animate)
}

function handleResize() {
  if (canvasRef.value) {
    canvasRef.value.width = window.innerWidth
    canvasRef.value.height = window.innerHeight
    createParticles()
  }
}

onMounted(() => {
  ctx = canvasRef.value.getContext('2d')
  handleResize()
  animate()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<template>
  <canvas 
    ref="canvasRef" 
    class="aurora-canvas"
    :style="{ position: 'absolute', top: 0, left: 0, zIndex: -1 }"
  />
</template>

<style scoped>
.aurora-canvas {
  width: 100%;
  height: 100%;
}
</style>