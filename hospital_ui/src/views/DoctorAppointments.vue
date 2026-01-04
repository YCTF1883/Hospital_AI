<template>
  <div class="appointment-work-container">
    <!-- 顶部工作量概览 -->
    <el-row :gutter="20" class="stat-overview">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card blue">
          <div class="stat-content">
            <el-icon class="icon"><List /></el-icon>
            <div class="info">
              <div class="label">今日预约总数</div>
              <div class="value">{{ appointmentList.length }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card green">
          <div class="stat-content">
            <el-icon class="icon"><UserFilled /></el-icon>
            <div class="info">
              <div class="label">当前候诊人数</div>
              <div class="value">{{ appointmentList.length }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <div class="time-box">
          <div class="current-time">{{ currentTime }}</div>
          <div class="current-date">{{ todayDate }}</div>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="never" class="main-table-card">
      <template #header>
        <div class="card-header">
          <div class="title-wrapper">
            <span class="title">待诊患者列表</span>
            <el-badge :value="appointmentList.length" type="danger" class="count-badge" />
          </div>
          <el-button icon="Refresh" circle @click="getAppointmentList" :loading="loading" />
        </div>
      </template>

      <!-- 预约列表表格 -->
      <el-table
          v-loading="loading"
          :data="appointmentList"
          style="width: 100%"
          class="professional-table"
      >
        <el-table-column label="就诊序号" width="100" align="center">
          <template #default="scope">
            <span class="queue-number">{{ scope.$index + 1 }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="apptTime" label="预约时间" width="200">
          <template #default="scope">
            <div class="time-cell">
              <el-icon><Clock /></el-icon>
              <span>{{ scope.row.apptTime }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="患者姓名" width="150">
          <template #default="scope">
            <div class="patient-cell">
              <el-avatar :size="28" class="patient-avatar">{{ scope.row.patientName.charAt(0) }}</el-avatar>
              <span class="patient-name">{{ scope.row.patientName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="symptoms" label="主诉症状" show-overflow-tooltip>
          <template #default="scope">
            <el-tag size="small" type="info" effect="plain" class="symptom-tag">
              {{ scope.row.symptoms }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button
                type="primary"
                size="default"
                icon="EditPen"
                @click="handlePatient(scope.row)"
            >
              接诊处理
            </el-button>
            <el-button
                type="success"
                size="default"
                plain
                icon="Select"
                @click="completeAppt(scope.row.id)"
            >
              已到诊
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="当前暂无待诊患者" :image-size="100" />
        </template>
      </el-table>
    </el-card>

    <!-- 诊疗处理对话框 - 高级病历模板风格 -->
    <el-dialog
        v-model="showTreatmentForm"
        title="门诊诊疗记录"
        width="700px"
        class="treatment-dialog"
        destroy-on-close
    >
      <div class="diagnosis-workflow">
        <!-- 患者信息卡片区 (替代原来的禁用Input) -->
        <div class="patient-summary">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="就诊人">{{ treatmentForm.patientName }}</el-descriptions-item>
            <el-descriptions-item label="预约时段">{{ treatmentForm.apptTime }}</el-descriptions-item>
            <el-descriptions-item label="主诉症状" :span="2">
              <span class="highlight-text">{{ treatmentForm.symptoms }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-divider content-position="left">临床诊断与处置</el-divider>

        <el-form :model="treatmentForm" :rules="treatmentRules" ref="treatmentFormRef" label-position="top">
          <el-form-item label="临床诊断 (Diagnosis)" prop="diagnosis">
            <el-input
                v-model="treatmentForm.diagnosis"
                type="textarea"
                :rows="4"
                placeholder="请详细录入诊断结论..."
                show-word-limit
                maxlength="500"
            />
          </el-form-item>
          <el-form-item label="医嘱建议 (Advice)" prop="suggestion">
            <el-input
                v-model="treatmentForm.suggestion"
                type="textarea"
                :rows="4"
                placeholder="请输入用药建议、生活嘱托或复诊要求..."
                show-word-limit
                maxlength="500"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showTreatmentForm = false">暂存草稿</el-button>
          <el-button type="primary" @click="submitTreatment" :loading="submitting" class="submit-btn">
            签署并提交病历
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { List, UserFilled, Clock, EditPen, Select, Refresh } from '@element-plus/icons-vue'

const appointmentList = ref([])
const loading = ref(false)
const showTreatmentForm = ref(false)
const submitting = ref(false)
const treatmentFormRef = ref(null)

// 头部实时时间
const currentTime = ref('')
const todayDate = ref('')
let timer = null

const updateClock = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
  todayDate.value = now.toLocaleDateString('zh-CN', { weekday: 'long', month: 'long', day: 'numeric' })
}

// 治疗表单
const treatmentForm = ref({
  id: null, patientId: null, patientName: '', apptTime: '', symptoms: '', diagnosis: '', suggestion: '', doctorName: ''
})

const treatmentRules = {
  diagnosis: [{ required: true, message: '临床诊断不能为空', trigger: 'blur' }],
  suggestion: [{ required: true, message: '医嘱建议不能为空', trigger: 'blur' }]
}

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userId = userInfo.id
const doctorName = userInfo.realName || userInfo.username

const getDoctorId = async () => {
  try {
    const res = await axios.get(`/api/doctor/by-user/${userId}`)
    return res.data.code === 200 ? res.data.data.id : null
  } catch (err) { return null }
}

const getAppointmentList = async () => {
  loading.value = true
  try {
    const doctorId = await getDoctorId()
    if (!doctorId) return
    const res = await axios.get(`/api/appt/doctor/${doctorId}`)
    appointmentList.value = res.data.data
  } catch (err) {
    ElMessage.error("获取任务列表失败")
  } finally {
    loading.value = false
  }
}

const handlePatient = (row) => {
  treatmentForm.value = {
    id: row.id,
    patientId: row.patientId,
    patientName: row.patientName,
    apptTime: row.apptTime,
    symptoms: row.symptoms,
    doctorName: doctorName,
    diagnosis: '',
    suggestion: ''
  }
  showTreatmentForm.value = true
}

const submitTreatment = async () => {
  treatmentFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const recordData = {
        patientId: treatmentForm.value.patientId,
        doctorName: treatmentForm.value.doctorName,
        diagnosis: treatmentForm.value.diagnosis,
        suggestion: treatmentForm.value.suggestion
      }
      const res = await axios.post('/api/record/add', recordData)
      if (res.data.code === 200) {
        ElMessage.success('电子病历已归档')
        showTreatmentForm.value = false
        await completeAppt(treatmentForm.value.id)
      }
    } catch (error) {
      ElMessage.error('提交失败，请检查网络')
    } finally {
      submitting.value = false
    }
  })
}

const completeAppt = async (apptId) => {
  try {
    const res = await axios.put(`/api/appt/complete/${apptId}`)
    if (res.data.code === 200) {
      getAppointmentList()
    }
  } catch (error) {
    ElMessage.error('确认状态更新失败')
  }
}

onMounted(() => {
  getAppointmentList()
  updateClock()
  timer = setInterval(updateClock, 1000)
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped>
.appointment-work-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 顶部概览卡片 */
.stat-overview {
  margin-bottom: 24px;
}
.stat-card {
  border: none;
  border-radius: 12px;
}
.stat-card.blue { background: linear-gradient(135deg, #409EFF, #6faef5); color: #fff; }
.stat-card.green { background: linear-gradient(135deg, #67C23A, #95d475); color: #fff; }

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}
.stat-content .icon { font-size: 32px; opacity: 0.8; }
.stat-content .label { font-size: 14px; opacity: 0.9; }
.stat-content .value { font-size: 28px; font-weight: bold; margin-top: 4px; }

.time-box {
  text-align: right;
  padding-top: 10px;
}
.current-time { font-size: 32px; font-weight: bold; color: #303133; font-family: monospace; }
.current-date { color: #909399; margin-top: 5px; }

/* 表格样式优化 */
.main-table-card {
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05) !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}
.title { font-size: 18px; font-weight: bold; color: #303133; }

.queue-number {
  background: #f0f2f5;
  color: #606266;
  padding: 4px 10px;
  border-radius: 4px;
  font-weight: bold;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #409EFF;
  font-weight: 500;
}

.patient-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.patient-avatar {
  background-color: #409EFF;
  font-weight: bold;
}
.patient-name { font-weight: 600; color: #303133; }

/* 对话框工作流样式 */
.treatment-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.patient-summary {
  background-color: #f8f9fb;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.highlight-text {
  color: #E6A23C;
  font-weight: bold;
}

.diagnosis-workflow :deep(.el-form-item__label) {
  font-weight: 600;
  color: #409EFF;
}

.submit-btn {
  padding: 10px 30px;
  font-weight: 600;
  letter-spacing: 1px;
}
</style>