<script setup>
import { ref } from 'vue'
import { loginApi } from '@/api/login'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import AuroraBackground from '@/components/animated/AuroraBackground.vue'
import FadeIn from '@/components/animated/FadeIn.vue'

let loginForm = ref({ username: '', password: '' })
const router = useRouter()
const loading = ref(false)

const login = async () => {
  if (!loginForm.value.username) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (!loginForm.value.password) {
    ElMessage.warning('请输入密码')
    return
  }
  loading.value = true
  try {
    const res = await loginApi(loginForm.value)
    if (res.code === 1) {
      ElMessage.success('登录成功')
      localStorage.setItem('user', JSON.stringify(res.data))
      router.push('/')
    } else {
      ElMessage.error(res.message || '用户名或密码错误')
    }
  } finally {
    loading.value = false
  }
}

const clear = () => {
  loginForm.value = { username: '', password: '' }
}
</script>

<template>
  <div class="login-container">
    <AuroraBackground />

    <div class="login-wrapper">
      <FadeIn>
        <div class="login-card">
          <FadeIn :delay="100">
            <div class="login-header">
              <div class="logo-box">
                <el-icon class="logo-icon">
                  <User />
                </el-icon>
              </div>
              <h1 class="login-title">企业员工管理系统</h1>
              <p class="login-subtitle">Enterprise Employee Management System</p>
            </div>
          </FadeIn>

          <FadeIn :delay="200">
            <el-form :model="loginForm" class="login-form" label-width="0">
              <el-form-item>
                <div class="input-group">
                  <el-icon class="input-icon">
                    <User />
                  </el-icon>
                  <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large" />
                </div>
              </el-form-item>

              <el-form-item>
                <div class="input-group">
                  <el-icon class="input-icon">
                    <Lock />
                  </el-icon>
                  <el-input type="password" v-model="loginForm.password" placeholder="请输入密码" size="large" />
                </div>
              </el-form-item>

              <el-form-item>
                <div class="form-actions">
                  <el-button type="primary" :loading="loading" class="login-btn" @click="login">
                    <el-icon>
                      <CircleCheck />
                    </el-icon> 登 录
                  </el-button>
                  <el-button type="default" class="reset-btn" @click="clear">
                    <el-icon>
                      <RefreshLeft />
                    </el-icon> 重 置
                  </el-button>
                </div>
              </el-form-item>
            </el-form>
          </FadeIn>

          <FadeIn :delay="300">
            <div class="login-footer">
              <p>© 2026 企业员工管理系统 | All Rights Reserved</p>
            </div>
          </FadeIn>
        </div>
      </FadeIn>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}



.login-wrapper {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 400px;
  padding: 20px;
}

.login-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 40px 35px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-box {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
}

.logo-icon {
  font-size: 40px;
  color: #fff;
}

.login-title {
  font-size: 28px;
  color: #1a365d;
  margin: 0 0 8px;
  font-weight: 700;
  letter-spacing: 2px;
}

.login-subtitle {
  font-size: 13px;
  color: #90a4ae;
  margin: 0;
  letter-spacing: 4px;
}

.login-form {
  margin-bottom: 20px;
}

.input-group {
  position: relative;
  background: #f5f7fa;
  border-radius: 12px;
  padding: 0 16px;
  transition: all 0.3s ease;
  margin: 0px auto;
}

.input-group:focus-within {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.input-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #90a4ae;
  font-size: 18px;
}

.login-form :deep(.el-input__wrapper) {
  box-shadow: none;
  border: none;
  background: transparent;
  padding-left: 40px;
}

.login-form :deep(.el-input__inner) {
  font-size: 15px;
  color: #37474f;
  height: 50px;
  line-height: 50px;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin: 20px auto;
}

.login-btn {
  flex: 1;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.reset-btn {
  flex: 1;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 12px;
  background: #f5f7fa;
  color: #64748b;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.reset-btn:hover {
  background: #e2e8f0;
  color: #475569;
}

.login-footer {
  text-align: center;
}

.login-footer p {
  font-size: 12px;
  color: #cbd5e1;
  margin: 0;
}
</style>