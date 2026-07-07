<script setup>
import { ref, onMounted, nextTick } from 'vue'
import axios from 'axios'

const visible = ref(false)
const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const messagesContainer = ref(null)

const quickCommands = [
  { label: '查询员工', icon: 'Search', action: '查询所有员工' },
  { label: '查询部门', icon: 'OfficeBuilding', action: '查询所有部门' },
  { label: '员工总数', icon: 'User', action: '查询员工总数' },
  { label: '添加部门', icon: 'Plus', action: '添加部门' }
]

const getUserId = () => {
  const token = localStorage.getItem('token')
  if (token) {
    try {
      const payload = token.split('.')[1]
      const decoded = atob(payload)
      const data = JSON.parse(decoded)
      return data.id || 'default'
    } catch (e) {
      return 'default'
    }
  }
  return 'default'
}

const loadMessages = () => {
  const userId = getUserId()
  const saved = localStorage.getItem(`ai_chat_${userId}`)
  if (saved) {
    try {
      const parsed = JSON.parse(saved)
      messages.value = parsed.map(m => ({
        role: m.role || 'user',
        content: String(m.content || '')
      }))
    } catch (e) {
      messages.value = getDefaultMessages()
    }
  } else {
    messages.value = getDefaultMessages()
  }
  nextTick(() => {
    scrollToBottom()
  })
}

const saveMessages = () => {
  const userId = getUserId()
  const cleanMessages = messages.value.map(m => ({
    role: m.role,
    content: String(m.content || '')
  }))
  localStorage.setItem(`ai_chat_${userId}`, JSON.stringify(cleanMessages))
}

const getDefaultMessages = () => {
  return [
    { role: 'assistant', content: '你好！我是您的AI助手，可以帮您查询和管理员工及部门信息。请告诉我您需要什么帮助？' }
  ]
}

const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const sendMessage = async (msg) => {
  const message = msg || inputMessage.value.trim()
  if (!message || loading.value) return

  messages.value.push({ role: 'user', content: String(message) })
  saveMessages()
  if (!msg) inputMessage.value = ''
  loading.value = true

  messages.value.push({ role: 'assistant', content: '', loading: true })
  saveMessages()
  nextTick(() => {
    scrollToBottom()
  })

  try {
    const history = messages.value.slice(0, -2).map(m => ({
      role: m.role,
      content: String(m.content || '')
    }))

    const res = await axios.post('/api/ai/chat', {
      message: String(message),
      history
    })

    let responseContent = ''
    if (res.data && res.data.data) {
      responseContent = String(res.data.data)
    } else {
      responseContent = '抱歉，我暂时无法回答这个问题。'
    }

    messages.value[messages.value.length - 1] = {
      role: 'assistant',
      content: responseContent
    }
  } catch (error) {
    console.error('AI请求失败:', error)
    messages.value[messages.value.length - 1] = {
      role: 'assistant',
      content: '网络错误，请稍后再试。'
    }
  } finally {
    loading.value = false
    saveMessages()
    nextTick(() => {
      scrollToBottom()
    })
  }
}

const handleKeydown = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

const toggle = () => {
  visible.value = !visible.value
  if (visible.value) {
    loadMessages()
  }
}

onMounted(() => {
  loadMessages()
})
</script>

<template>
  <div class="ai-assistant-container">
    <div class="ai-trigger" @click="toggle">
      <el-icon class="ai-icon">
        <Bot />
      </el-icon>
      <span class="ai-badge" v-if="!visible">AI</span>
    </div>

    <transition name="ai-slide">
      <div class="ai-panel" v-if="visible">
        <div class="ai-header">
          <div class="ai-title">
            <el-icon class="ai-icon-small">
              <Bot />
            </el-icon>
            <span>AI 智能助手</span>
          </div>
          <el-icon class="ai-close" @click="toggle">
            <Close />
          </el-icon>
        </div>

        <div class="ai-quick-commands">
          <span class="ai-quick-label">快捷操作：</span>
          <el-button v-for="cmd in quickCommands" :key="cmd.label" size="small" plain @click="sendMessage(cmd.action)">
            {{ cmd.label }}
          </el-button>
        </div>

        <div class="ai-messages" ref="messagesContainer">
          <div v-for="(msg, index) in messages" :key="index" :class="['ai-message', msg.role]">
            <div class="ai-avatar">
              <el-icon v-if="msg.role === 'user'">
                <User />
              </el-icon>
              <el-icon v-else>
                <Bot />
              </el-icon>
            </div>
            <div class="ai-content">
              <div v-if="msg.loading" class="ai-loading">
                <span class="ai-dot"></span>
                <span class="ai-dot"></span>
                <span class="ai-dot"></span>
              </div>
              <div v-else class="ai-text-content">
                <template v-for="(line, i) in (msg.content || '').split('\n')" :key="i">
                  <p v-if="line.trim()" :class="{ 'ai-list-item': line.startsWith('- ') }">
                    {{ line }}
                  </p>
                </template>
              </div>
            </div>
          </div>
        </div>

        <div class="ai-input-area">
          <el-input v-model="inputMessage" placeholder="输入命令，如：添加员工张三到财务部..." size="large" :loading="loading"
            @keydown="handleKeydown" />
          <el-button type="primary" :loading="loading" @click="sendMessage()">
            <el-icon>
              <Send />
            </el-icon>
            <span>发送</span>
          </el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.ai-assistant-container {
  position: fixed;
  right: 30px;
  bottom: 30px;
  z-index: 9999;
}

.ai-trigger {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
  position: relative;
}

.ai-trigger:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 30px rgba(102, 126, 234, 0.6);
}

.ai-icon {
  font-size: 28px;
  color: #fff;
}

.ai-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #f5576c;
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 600;
}

.ai-panel {
  width: 520px;
  max-height: 700px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  margin-bottom: 15px;
}

.ai-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ai-title {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
}

.ai-icon-small {
  font-size: 20px;
}

.ai-close {
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  font-size: 20px;
  transition: color 0.3s ease;
}

.ai-close:hover {
  color: #fff;
}

.ai-quick-commands {
  padding: 12px 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.ai-quick-label {
  font-size: 12px;
  color: #888;
}

.ai-quick-commands :deep(.el-button) {
  font-size: 12px;
  padding: 4px 12px;
}

.ai-messages {
  padding: 20px;
  max-height: 450px;
  overflow-y: auto;
}

.ai-message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.ai-message.user {
  flex-direction: row-reverse;
}

.ai-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ai-message.user .ai-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.ai-message.user .ai-avatar el-icon {
  color: #fff;
}

.ai-message.assistant .ai-avatar {
  background: #f5f7fa;
}

.ai-message.assistant .ai-avatar el-icon {
  color: #667eea;
}

.ai-content {
  max-width: 75%;
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.6;
}

.ai-message.user .ai-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-bottom-right-radius: 4px;
}

.ai-message.assistant .ai-content {
  background: #f5f7fa;
  color: #37474f;
  border-bottom-left-radius: 4px;
}

.ai-text-content {
  white-space: pre-wrap;
}

.ai-list-item {
  margin: 4px 0;
  padding-left: 4px;
}

.ai-loading {
  display: flex;
  gap: 6px;
  padding: 8px 0;
}

.ai-dot {
  width: 8px;
  height: 8px;
  background: #667eea;
  border-radius: 50%;
  animation: ai-bounce 1.4s infinite ease-in-out both;
}

.ai-dot:nth-child(1) {
  animation-delay: -0.32s;
}

.ai-dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes ai-bounce {

  0%,
  80%,
  100% {
    transform: scale(0);
  }

  40% {
    transform: scale(1);
  }
}

.ai-input-area {
  padding: 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
}

.ai-input-area :deep(.el-input__wrapper) {
  border-radius: 24px;
  box-shadow: none;
}

.ai-input-area :deep(.el-button) {
  border-radius: 24px;
  padding: 0 20px;
}

.ai-slide-enter-active,
.ai-slide-leave-active {
  transition: all 0.3s ease;
}

.ai-slide-enter-from,
.ai-slide-leave-to {
  opacity: 0;
  transform: translateY(20px);
}
</style>