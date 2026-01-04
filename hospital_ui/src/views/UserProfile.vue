<template>
  <div class="profile-wrapper">
    <div class="container-narrow">
      <!-- 1. 顶部个人信息头图 -->
      <div class="profile-hero">
        <div class="hero-bg"></div>
        <div class="user-main">
          <el-avatar :size="80" class="user-avatar">
            {{ form.realName?.charAt(0) || form.username?.charAt(0) }}
          </el-avatar>
          <div class="user-titles">
            <h2 class="user-name">{{ form.realName || form.username }}</h2>
            <div class="user-badge-row">
              <el-tag :type="getRoleType(form.role)" effect="dark" round size="small">
                {{ form.role }}
              </el-tag>
              <span class="uid-text">ID: {{ form.id }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 2. 核心资料卡片 -->
      <el-card shadow="never" class="info-card">
        <template #header>
          <div class="card-header">
            <span class="header-title">基本资料维护</span>
            <el-button link icon="ArrowLeft" @click="$router.back()">返回</el-button>
          </div>
        </template>

        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" size="large">
          <el-row :gutter="20">
            <!-- 账号安全展示（只读） -->
            <el-col :span="12">
              <div class="readonly-item">
                <label><el-icon><Key /></el-icon> 登录账号</label>
                <div class="value-text">{{ form.username }}</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="readonly-item">
                <label><el-icon><Management /></el-icon> 当前身份</label>
                <div class="value-text">{{ form.role }}</div>
              </div>
            </el-col>
          </el-row>

          <el-divider />

          <!-- 可编辑区域 -->
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请填写真实姓名" :prefix-icon="User" />
          </el-form-item>

          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="form.phone" placeholder="11位手机号码" :prefix-icon="Iphone" />
          </el-form-item>

          <el-form-item label="性别设置" prop="gender">
            <el-radio-group v-model="form.gender" class="custom-gender-group">
              <el-radio-button :label="1">男士</el-radio-button>
              <el-radio-button :label="2">女士</el-radio-button>
              <el-radio-button :label="0">保密</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <div class="form-actions">
            <el-button
                type="primary"
                class="update-btn"
                @click="updateProfile"
                :loading="submitting"
                icon="Check"
            >
              保存修改并更新
            </el-button>
          </div>
        </el-form>
      </el-card>

      <!-- 底部安全提示 -->
      <div class="security-tips">
        <el-icon color="#909399"><InfoFilled /></el-icon>
        <span>个人敏感信息已加密，仅用于医院诊疗预约服务。</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { User, Iphone, Key, Management, ArrowLeft, Check, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

// 数据同步
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userId = userInfo.id

const form = reactive({
  id: userId,
  username: userInfo.username,
  realName: userInfo.realName || '',
  role: userInfo.role,
  phone: userInfo.phone || '',
  gender: userInfo.gender !== undefined ? userInfo.gender : 0
})

const rules = {
  realName: [{ required: true, message: '请完善真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '手机号不能为空', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '格式不正确', trigger: 'blur' }
  ]
}

const getRoleType = (role) => {
  const map = { 'ADMIN': 'danger', 'DOCTOR': 'warning', 'PATIENT': 'success' }
  return map[role] || 'info'
}

const updateProfile = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const res = await axios.put('/api/user/update', form)
      if (res.data.code === 200) {
        ElMessage.success({
          message: '您的资料已成功更新',
          type: 'success',
          duration: 3000
        })
        const updatedUserInfo = { ...userInfo, ...form }
        localStorage.setItem('userInfo', JSON.stringify(updatedUserInfo))
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (error) {
      ElMessage.error('服务器更新超时')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  Object.assign(form, {
    id: userId,
    username: userInfo.username,
    realName: userInfo.realName || '',
    role: userInfo.role,
    phone: userInfo.phone || '',
    gender: userInfo.gender !== undefined ? userInfo.gender : 0
  })
})
</script>

<style scoped>
.profile-wrapper {
  background-color: #f5f7fa;
  min-height: 100vh;
  padding: 40px 20px;
}

.container-narrow {
  max-width: 680px;
  margin: 0 auto;
}

/* 顶部名片区 */
.profile-hero {
  background-color: #fff;
  border-radius: 16px 16px 0 0;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.02);
  border: 1px solid #f0f2f5;
  border-bottom: none;
}
.hero-bg {
  height: 100px;
  background: linear-gradient(135deg, #0052D4 0%, #6FB1FC 100%);
}
.user-main {
  padding: 0 30px 25px;
  margin-top: -40px;
  display: flex;
  align-items: flex-end;
  gap: 20px;
}
.user-avatar {
  border: 4px solid #fff;
  background-color: #409EFF;
  font-weight: bold;
  font-size: 28px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}
.user-titles {
  padding-bottom: 5px;
}
.user-name {
  margin: 0 0 8px;
  font-size: 22px;
  color: #303133;
}
.user-badge-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.uid-text {
  font-size: 13px;
  color: #909399;
  font-family: monospace;
}

/* 表单卡片 */
.info-card {
  border-radius: 0 0 16px 16px;
  border: 1px solid #f0f2f5;
  border-top: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #606266;
  position: relative;
  padding-left: 12px;
}
.header-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 16px;
  background-color: #409EFF;
  border-radius: 2px;
}

/* 只读项目样式 */
.readonly-item {
  margin-bottom: 20px;
}
.readonly-item label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}
.readonly-item .value-text {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  padding-left: 20px;
}

/* 按钮组样式 */
.custom-gender-group { width: 100%; }
.custom-gender-group :deep(.el-radio-button) { flex: 1; }
.custom-gender-group :deep(.el-radio-button__inner) {
  width: 100%;
  border-radius: 8px !important;
  background-color: #f5f7fa;
  border: none !important;
}
.custom-gender-group :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background-color: #409eff;
  box-shadow: 0 4px 10px rgba(64,158,255,0.2);
}

.form-actions {
  margin-top: 40px;
  text-align: center;
}
.update-btn {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  font-weight: bold;
  font-size: 16px;
  letter-spacing: 1px;
}

.security-tips {
  margin-top: 30px;
  text-align: center;
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}
</style>