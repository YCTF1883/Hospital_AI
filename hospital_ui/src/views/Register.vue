<template>
  <div class="register-wrapper">
    <!-- 背景装饰元素（与登录页保持一致） -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
    </div>

    <el-card class="register-card" shadow="always">
      <div class="register-header">
        <div class="logo">
          <el-icon :size="40" color="#409EFF"><Plus /></el-icon>
        </div>
        <h2 class="title">创建新账号</h2>
        <p class="subtitle">加入智慧医疗系统，开启健康管理</p>
      </div>

      <el-form :model="registerForm" :rules="rules" ref="registerFormRef" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名 (3-15位)"
              :prefix-icon="User"
              class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请设置登录密码 (至少6位)"
              :prefix-icon="Lock"
              show-password
              class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="realName">
          <el-input
              v-model="registerForm.realName"
              placeholder="请输入您的真实姓名"
              :prefix-icon="Postcard"
              class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="phone">
          <el-input
              v-model="registerForm.phone"
              placeholder="请输入11位手机号码"
              :prefix-icon="Iphone"
              class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="gender" class="gender-item">
          <div class="gender-label">性别选择</div>
          <el-radio-group v-model="registerForm.gender" class="custom-radio-group">
            <el-radio-button :label="1">男士</el-radio-button>
            <el-radio-button :label="0">女士</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item class="action-item">
          <el-button
              type="primary"
              class="register-btn"
              @click="handleRegister"
              :loading="loading"
          >
            立即注册
          </el-button>
        </el-form-item>

        <div class="login-link">
          已经有账号了？<span @click="goToLogin">返回登录</span>
        </div>
      </el-form>
    </el-card>

    <div class="register-footer">
      <p>注册即代表您同意《智慧医疗服务协议》与《隐私条款》</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { User, Lock, Postcard, Iphone, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  gender: 1
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 15, message: '用户名长度在3-15个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码不能少于6位', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '真实姓名不能为空', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '手机号不能为空', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的11位手机号格式', trigger: 'blur' }
  ]
}

const handleRegister = () => {
  registerFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await axios.post('/api/user/register', registerForm)
      if (res.data.code === 200) {
        ElMessage.success({
          message: '账号创建成功，请登录',
          type: 'success',
          duration: 3000
        })
        router.push('/login')
      } else {
        ElMessage.error(res.data.msg || '注册失败')
      }
    } catch (error) {
      ElMessage.error('网络连接异常，请重试')
    } finally {
      loading.value = false
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
/* 全局容器背景（同登录页） */
.register-wrapper {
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

/* 装饰性背景球（同登录页） */
.bg-decoration .circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  z-index: 0;
}
.circle-1 {
  width: 400px; height: 400px;
  background: rgba(64, 158, 255, 0.2);
  top: -100px; right: -100px;
}
.circle-2 {
  width: 300px; height: 300px;
  background: rgba(103, 194, 58, 0.15);
  bottom: -50px; left: -50px;
}

/* 注册卡片 */
.register-card {
  width: 440px;
  border-radius: 20px;
  border: none;
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.08) !important;
  z-index: 1;
  padding: 10px;
  animation: fadeIn 0.8s ease-out;
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  margin-bottom: 12px;
  display: inline-block;
  background: #ecf5ff;
  padding: 15px;
  border-radius: 50%;
}

.title {
  margin: 0;
  font-size: 24px;
  color: #303133;
  font-weight: 700;
  letter-spacing: 1px;
}

.subtitle {
  margin: 8px 0 0;
  font-size: 13px;
  color: #909399;
}

/* 表单细节优化 */
.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  background-color: #f5f7fa;
  box-shadow: none !important;
  border: 1px solid transparent;
  transition: all 0.3s;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  background-color: #fff;
  border-color: #409eff;
}

/* 性别选择器定制 */
.gender-item {
  margin-bottom: 25px !important;
}
.gender-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
  padding-left: 4px;
}
.custom-radio-group {
  width: 100%;
}
.custom-radio-group :deep(.el-radio-button) {
  width: 50%;
}
.custom-radio-group :deep(.el-radio-button__inner) {
  width: 100%;
  border-radius: 10px !important;
  border: none !important;
  background-color: #f5f7fa;
  color: #909399;
}
.custom-radio-group :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background-color: #409eff;
  color: #fff;
  box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(90deg, #409EFF, #3a8ee6);
  border: none;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
  margin-top: 10px;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
}

/* 登录链接 */
.login-link {
  text-align: center;
  margin-top: 25px;
  font-size: 14px;
  color: #606266;
}

.login-link span {
  color: #409EFF;
  cursor: pointer;
  font-weight: 600;
  margin-left: 5px;
}

.login-link span:hover {
  text-decoration: underline;
}

/* 页脚协议 */
.register-footer {
  margin-top: 25px;
  color: #909399;
  font-size: 12px;
  text-align: center;
  z-index: 1;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>