<template>
  <div class="login-wrapper">
    <!-- 背景装饰元素 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
    </div>

    <el-card class="login-card" shadow="always">
      <div class="login-header">
        <div class="logo">
          <el-icon :size="40" color="#409EFF"><HelpFilled /></el-icon>
        </div>
        <h2 class="title">医院智能管理系统</h2>
        <p class="subtitle">Smart Hospital Management System</p>
      </div>

      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              class="custom-input"
          />
        </el-form-item>

        <div class="form-options">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <el-button link type="primary">忘记密码？</el-button>
        </div>

        <el-form-item>
          <el-button
              type="primary"
              class="login-btn"
              @click="handleLogin"
              :loading="loading"
          >
            立即登录
          </el-button>
        </el-form-item>

        <div class="register-link">
          还没有账号？<span @click="goToRegister">立即注册</span>
        </div>
      </el-form>
    </el-card>

    <div class="login-footer">
      <p>© 2024 智慧医疗科研中心 版权所有</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { User, Lock, HelpFilled } from '@element-plus/icons-vue' // 引入图标

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = () => {
  loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await axios.post('/api/user/login', loginForm)
      if (res.data.code === 200) {
        ElMessage.success({
          message: '欢迎回来，登录成功',
          type: 'success',
          duration: 2000
        })
        const userInfo = res.data.data
        localStorage.setItem('userInfo', JSON.stringify(userInfo))

        const userRole = userInfo.role
        if (userRole === 'ADMIN' || userRole === 'DOCTOR') {
          router.push('/dashboard')
        } else {
          router.push('/ai-consult')
        }
      } else {
        ElMessage.error(res.data.msg || '登录失败')
      }
    } catch (error) {
      ElMessage.error('服务器连接失败，请检查网络')
    } finally {
      loading.value = false
    }
  })
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
/* 整体容器背景 */
.login-wrapper {
  height: 100vh;
  width: 100vw;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: linear-gradient(120deg, #e0eafc 0%, #cfdef3 100%);
  position: relative;
  overflow: hidden;
}

/* 装饰性背景球 */
.bg-decoration .circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  z-index: 0;
}
.circle-1 {
  width: 400px;
  height: 400px;
  background: rgba(64, 158, 255, 0.2);
  top: -100px;
  right: -100px;
}
.circle-2 {
  width: 300px;
  height: 300px;
  background: rgba(103, 194, 58, 0.15);
  bottom: -50px;
  left: -50px;
}

/* 登录卡片样式 */
.login-card {
  width: 420px;
  border-radius: 16px;
  border: none;
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.08) !important;
  z-index: 1;
  padding: 20px 10px;
  transition: transform 0.3s ease;
}

.login-card:hover {
  transform: translateY(-5px);
}

/* 头部样式 */
.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo {
  margin-bottom: 15px;
  display: inline-block;
}

.title {
  margin: 0;
  font-size: 24px;
  color: #303133;
  font-weight: 600;
  letter-spacing: 1px;
}

.subtitle {
  margin: 8px 0 0;
  font-size: 13px;
  color: #909399;
  text-transform: uppercase;
  letter-spacing: 2px;
}

/* 输入框定制 */
.custom-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.02) inset;
  background-color: #f5f7fa;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 2px;
}

/* 按钮样式 */
.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
  background: linear-gradient(90deg, #409EFF, #3a8ee6);
  border: none;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transition: all 0.3s;
}

.login-btn:hover {
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
  transform: scale(1.01);
}

/* 注册链接 */
.register-link {
  text-align: center;
  margin-top: 25px;
  font-size: 14px;
  color: #606266;
}

.register-link span {
  color: #409EFF;
  cursor: pointer;
  font-weight: 600;
  margin-left: 5px;
}

.register-link span:hover {
  text-decoration: underline;
}

/* 页脚 */
.login-footer {
  position: absolute;
  bottom: 20px;
  color: #909399;
  font-size: 12px;
  z-index: 1;
}

/* 入场动画 */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.login-card {
  animation: fadeIn 0.8s ease-out;
}
</style>