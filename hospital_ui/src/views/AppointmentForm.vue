<template>
  <div class="appointment-page">
    <div class="container-narrow">
      <!-- 顶部返回与标题 -->
      <div class="page-header">
        <el-button link icon="ArrowLeft" @click="$router.back()">返回医生列表</el-button>
        <h2 class="main-title">确认预约申请</h2>
      </div>

      <el-card shadow="never" class="form-card">
        <!-- 医生信息概要展示区（比禁用输入框更高级） -->
        <div class="doctor-summary">
          <el-avatar :size="64" class="doctor-avatar">
            <el-icon :size="30"><UserFilled /></el-icon>
          </el-avatar>
          <div class="doctor-info-text">
            <div class="doc-name">{{ $route.query.doctorName }}</div>
            <div class="doc-tag">
              <el-tag size="small" effect="plain">主治医师</el-tag>
              <el-tag size="small" type="success" effect="plain" class="ml-10">专业接诊</el-tag>
            </div>
            <p class="doc-hint">您正在预约该医生的专家门诊服务</p>
          </div>
        </div>

        <el-divider />

        <el-form
            :model="form"
            :rules="rules"
            ref="formRef"
            label-position="top"
            class="custom-form"
        >
          <!-- 预约时间 -->
          <el-form-item prop="apptTime">
            <template #label>
              <div class="form-label">
                <el-icon><Calendar /></el-icon> 期望就诊时间
              </div>
            </template>
            <el-date-picker
                v-model="form.apptTime"
                type="datetime"
                placeholder="请选择您方便的时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
                :disabled-date="disabledDate"
                class="custom-picker"
            />
          </el-form-item>

          <!-- 症状描述 -->
          <el-form-item prop="symptoms">
            <template #label>
              <div class="form-label">
                <el-icon><ChatDotRound /></el-icon> 症状/病情描述
              </div>
            </template>
            <el-input
                v-model="form.symptoms"
                type="textarea"
                :rows="5"
                maxlength="300"
                show-word-limit
                placeholder="请详细描述您的症状、持续时间以及过敏史，以便医生提前了解您的病情..."
            />
          </el-form-item>

          <!-- 温馨提示区域 -->
          <div class="form-tips">
            <el-icon color="#E6A23C"><InfoFilled /></el-icon>
            <span>温馨提示：提交后请保持手机畅通，医院将通过短信通知您最终预约结果。</span>
          </div>

          <div class="form-actions">
            <el-button
                type="primary"
                @click="submit"
                :loading="submitting"
                class="submit-btn"
            >
              提交预约申请
            </el-button>
          </div>
        </el-form>
      </el-card>

      <!-- 底部辅助说明 -->
      <div class="appointment-footer">
        <p>如有紧急情况，请直接拨打 24 小时急诊电话：<strong>010-88888888</strong></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { ArrowLeft, UserFilled, Calendar, ChatDotRound, InfoFilled } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const form = reactive({
  patientId: userInfo.id || null,
  doctorId: route.query.doctorId ? parseInt(route.query.doctorId) : null,
  apptTime: '',
  symptoms: ''
})

const rules = {
  apptTime: [{ required: true, message: '请选择就诊时间', trigger: 'change' }],
  symptoms: [
    { required: true, message: '请输入症状描述', trigger: 'blur' },
    { min: 10, message: '为了医生更好诊断，请至少输入10个字', trigger: 'blur' }
  ]
}

// 禁止选择过去的时间
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

onMounted(() => {
  if (!userInfo || !userInfo.id) {
    ElMessage.warning('登录已失效，请重新登录')
    router.push('/login')
    return
  }
  if (!route.query.doctorId) {
    ElMessage.error('预约参数缺失，正在返回...')
    router.push('/doctor-list')
  }
})

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const res = await axios.post('/api/appt/add', form)
      if (res.data.code === 200) {
        ElMessage({
          message: '预约申请已成功提交',
          type: 'success',
          duration: 3000
        })
        router.push('/my-appt')
      } else {
        ElMessage.error(res.data.msg || '预约提交失败')
      }
    } catch (error) {
      ElMessage.error('网络请求异常，请稍后再试')
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped>
.appointment-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 40px 20px;
}

.container-narrow {
  max-width: 650px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.main-title {
  font-size: 24px;
  color: #303133;
  margin: 12px 0 0;
  font-weight: 600;
}

.form-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.04) !important;
  padding: 10px;
}

/* 医生简要信息区 */
.doctor-summary {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.doctor-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin-right: 20px;
  flex-shrink: 0;
}

.doc-name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.doc-hint {
  font-size: 13px;
  color: #909399;
  margin: 8px 0 0;
}

.ml-10 { margin-left: 10px; }

/* 表单细节 */
.form-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #606266;
  font-size: 15px;
}

.custom-form :deep(.el-form-item) {
  margin-bottom: 28px;
}

.custom-form :deep(.el-input__wrapper),
.custom-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  padding: 8px 12px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}

.custom-picker :deep(.el-input__wrapper) {
  height: 45px;
}

.form-tips {
  background-color: #fefced;
  border: 1px solid #faecd8;
  padding: 12px 16px;
  border-radius: 8px;
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 30px;
}

.form-tips span {
  font-size: 13px;
  color: #e6a23c;
  line-height: 1.5;
}

.form-actions {
  text-align: center;
}

.submit-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
  letter-spacing: 1px;
}

.appointment-footer {
  margin-top: 30px;
  text-align: center;
  font-size: 13px;
  color: #909399;
}

.appointment-footer strong {
  color: #409EFF;
}
</style>