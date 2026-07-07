<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref(null)
let ctx = null
let animationId = null
let particles = []

const props = defineProps({
  particleCount: {
    type: Number,
    default: 60
  },
  particleSize: {
    type: Number,
    default: 3
  },
  lineDistance: {
    type: Number,
    default: 120
  },
  speed: {
    type: Number,
    default: 0.3
  },
  colors: {
    type: Array,
    default: () => ['rgba(102, 126, 234, 0.8)', 'rgba(118, 75, 162, 0.8)', 'rgba(59, 130, 246, 0.8)']
  }
})

function getCanvasDimensions() {
  const asideWidth = 220
  const headerHeight = 60
  const width = window.innerWidth - asideWidth
  const height = window.innerHeight - headerHeight
  return { width, height }
}

function createParticles() {
  particles = []
  const canvas = canvasRef.value
  if (!canvas) return
  
  const { width, height } = getCanvasDimensions()
  
  for (let i = 0; i < props.particleCount; i++) {
    particles.push({
      x: Math.random() * width,
      y: Math.random() * height,
      vx: (Math.random() - 0.5) * props.speed,
      vy: (Math.random() - 0.5) * props.speed,
      radius: Math.random() * props.particleSize + 1,
      color: props.colors[Math.floor(Math.random() * props.colors.length)]
    })
  }
}

function animate() {
  if (!ctx || !canvasRef.value) return
  
  const canvas = canvasRef.value
  const { width, height } = getCanvasDimensions()
  
  ctx.clearRect(0, 0, width, height)
  
  particles.forEach((p, index) => {
    p.x += p.vx
    p.y += p.vy
    
    if (p.x < 0) p.x = width
    if (p.x > width) p.x = 0
    if (p.y < 0) p.y = height
    if (p.y > height) p.y = 0
    
    ctx.beginPath()
    ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
    ctx.fillStyle = p.color
    ctx.fill()
    
    particles.forEach((p2, index2) => {
      if (index === index2) return
      const dx = p.x - p2.x
      const dy = p.y - p2.y
      const distance = Math.sqrt(dx * dx + dy * dy)
      
      if (distance < props.lineDistance) {
        ctx.beginPath()
        ctx.moveTo(p.x, p.y)
        ctx.lineTo(p2.x, p2.y)
        ctx.strokeStyle = p.color
        ctx.globalAlpha = (props.lineDistance - distance) / props.lineDistance * 0.5
        ctx.lineWidth = 1
        ctx.stroke()
      }
    })
  })
  
  ctx.globalAlpha = 1
  animationId = requestAnimationFrame(animate)
}

function handleResize() {
  const canvas = canvasRef.value
  if (canvas) {
    const { width, height } = getCanvasDimensions()
    canvas.width = width
    canvas.height = height
    createParticles()
  }
}

onMounted(() => {
  console.log('ParticleBackground mounted')
  if (!canvasRef.value) {
    console.error('canvasRef is null')
    return
  }
  ctx = canvasRef.value.getContext('2d')
  console.log('ctx:', ctx)
  handleResize()
  console.log('particles count:', particles.length)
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
    class="particle-canvas"
  />
</template>

<style scoped>
.particle-canvas {
  position: fixed;
  top: 60px;
  left: 220px;
  right: 0;
  bottom: 0;
  z-index: 1;
  pointer-events: none;
}
</style>