<script setup>
defineProps({
  variant: {
    type: String,
    default: 'primary'
  },
  size: {
    type: String,
    default: 'md'
  },
  disabled: {
    type: Boolean,
    default: false
  }
})
</script>

<template>
  <button 
    :class="[
      'shimmer-btn',
      `shimmer-btn--${variant}`,
      `shimmer-btn--${size}`,
      { 'shimmer-btn--disabled': disabled }
    ]"
    :disabled="disabled"
  >
    <span class="shimmer-btn__content">
      <slot />
    </span>
    <span class="shimmer-btn__shimmer"></span>
  </button>
</template>

<style scoped>
.shimmer-btn {
  position: relative;
  overflow: hidden;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.shimmer-btn--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.shimmer-btn--secondary {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.shimmer-btn--outline {
  background: transparent;
  border: 2px solid #667eea;
  color: #667eea;
}

.shimmer-btn--sm {
  padding: 8px 16px;
  font-size: 13px;
}

.shimmer-btn--md {
  padding: 12px 24px;
  font-size: 15px;
}

.shimmer-btn--lg {
  padding: 16px 32px;
  font-size: 16px;
}

.shimmer-btn__content {
  position: relative;
  z-index: 2;
}

.shimmer-btn__shimmer {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(255, 255, 255, 0.3),
    transparent
  );
  transition: left 0.5s ease;
}

.shimmer-btn:hover:not(:disabled) .shimmer-btn__shimmer {
  left: 100%;
}

.shimmer-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.shimmer-btn:active:not(:disabled) {
  transform: translateY(0);
}

.shimmer-btn--disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.shimmer-btn--outline:hover:not(:disabled) {
  background: #667eea;
  color: white;
  border-color: #667eea;
}
</style>