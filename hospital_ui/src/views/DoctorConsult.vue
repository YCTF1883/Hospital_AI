<template>
  <div class="consult-management-container">
    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="header-wrapper">
          <div class="title-group">
            <el-icon :size="20" color="#409EFF"><ChatDotSquare /></el-icon>
            <span class="header-title">在线咨询与问诊管理</span>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="custom-tabs">
        <!-- 1. 待处理咨询 -->
        <el-tab-pane name="pending">
          <template #label>
            <span class="tab-label">
              <el-icon><Bell /></el-icon> 待处理咨询
              <el-badge v-if="pendingConsults.length" :value="pendingConsults.length" class="tab-badge" />
            </span>
          </template>

          <el-table :data="pendingConsults" class="consult-table">
            <el-table-column label="患者资料" width="180">
              <template #default="scope">
                <div class="patient-info">
                  <el-avatar :size="32" class="p-avatar">{{ scope.row.patientName.charAt(0) }}</el-avatar>
                  <span class="p-name">{{ scope.row.patientName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="病情描述" min-width="300">
              <template #default="scope">
                <div class="symptom-preview">{{ scope.row.symptoms }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="咨询发起时间" width="180" />
            <el-table-column label="操作" width="150" align="center">
              <template #default="scope">
                <el-button type="primary" size="small" icon="EditPen" @click="handleConsult(scope.row)">处理问诊</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 2. 实时聊天 (重构为侧边栏布局) -->
        <el-tab-pane name="chat">
          <template #label>
            <span class="tab-label"><el-icon><Service /></el-icon> 实时图文咨询</span>
          </template>

          <div class="im-layout">
            <!-- 左侧患者列表 -->
            <div class="im-sidebar">
              <div class="sidebar-header">在线咨询列表</div>
              <el-scrollbar>
                <div
                    v-for="patient in patients"
                    :key="patient.id"
                    class="patient-list-item"
                    :class="{ active: selectedPatientId === patient.id }"
                    @click="selectPatient(patient.id)"
                >
                  <el-avatar :size="40" class="list-avatar">{{ patient.realName?.charAt(0) || '患' }}</el-avatar>
                  <div class="item-meta">
                    <div class="name-row">
                      <span class="name">{{ patient.realName || patient.username }}</span>
                      <span class="time">10:24</span>
                    </div>
                    <div class="last-msg">点击开始实时问诊交流...</div>
                  </div>
                </div>
              </el-scrollbar>
            </div>

            <!-- 右侧聊天区 -->
            <div class="im-main">
              <template v-if="selectedPatientId">
                <div class="im-header">
                  <span class="active-p-name">正在与 {{ getPatientName(selectedPatientId) }} 交流中</span>
                  <el-tag size="small" type="success">实时在线</el-tag>
                </div>

                <el-scrollbar ref="scrollbarRef" class="im-messages">
                  <div class="msg-list" ref="innerRef">
                    <div
                        v-for="(msg, index) in chatMessages"
                        :key="index"
                        :class="['msg-wrapper', msg.senderId === userInfo.id ? 'is-me' : 'is-other']"
                    >
                      <el-avatar :size="32" class="msg-avatar">{{ msg.senderType === 'DOCTOR' ? '医' : '患' }}</el-avatar>
                      <div class="msg-bubble-box">
                        <div class="msg-bubble">{{ msg.content }}</div>
                        <div class="msg-time">{{ msg.createTime }}</div>
                      </div>
                    </div>
                  </div>
                </el-scrollbar>

                <div class="im-footer">
                  <el-input
                      v-model="chatInputMessage"
                      type="textarea"
                      :rows="3"
                      placeholder="请输入专业医学指导建议..."
                      resize="none"
                      @keyup.enter.native="sendChatMessage"
                  />
                  <div class="footer-ops">
                    <span class="tip">Enter 发送，Shift + Enter 换行</span>
                    <el-button type="primary" icon="Promotion" @click="sendChatMessage">发送回复</el-button>
                  </div>
                </div>
              </template>
              <el-empty v-else description="请在左侧选择一位患者开始问诊" />
            </div>
          </div>
        </el-tab-pane>

        <!-- 3. 历史咨询 -->
        <el-tab-pane name="history" label="历史咨询记录">
          <template #label>
            <span class="tab-label"><el-icon><Collection /></el-icon> 历史咨询记录</span>
          </template>
          <el-table :data="historyConsults" class="consult-table">
            <el-table-column prop="patientName" label="患者姓名" width="120" />
            <el-table-column prop="symptoms" label="主诉症状" show-overflow-tooltip />
            <el-table-column label="诊断结论" min-width="200">
              <template #default="scope">
                <el-tag type="success" effect="plain" class="diag-tag">{{ scope.row.diagnosis }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="结诊时间" width="180" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 处理咨询对话框 (风格统一为医疗报告) -->
    <el-dialog v-model="showConsultForm" title="在线咨询诊断处方" width="600px" class="professional-dialog">
      <div class="report-form">
        <el-descriptions :column="2" border size="small" class="mb-20">
          <el-descriptions-item label="咨询患者">{{ consultForm.patientName }}</el-descriptions-item>
          <el-descriptions-item label="发起时间">{{ consultForm.createTime }}</el-descriptions-item>
          <el-descriptions-item label="主诉症状" :span="2">{{ consultForm.symptoms }}</el-descriptions-item>
        </el-descriptions>

        <el-form :model="consultForm" :rules="consultRules" ref="consultFormRef" label-position="top">
          <el-form-item label="初步诊断 (Preliminary Diagnosis)" prop="diagnosis">
            <el-input v-model="consultForm.diagnosis" type="textarea" :rows="3" placeholder="请输入初步临床诊断..." />
          </el-form-item>
          <el-form-item label="医学指导建议 (Medical Advice)" prop="suggestion">
            <el-input v-model="consultForm.suggestion" type="textarea" :rows="3" placeholder="请输入用药建议或生活指导..." />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showConsultForm = false">取消</el-button>
          <el-button type="primary" @click="submitConsult" :loading="submitting">签发并完成问诊</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { ChatDotSquare, Bell, Service, Collection, Promotion, EditPen } from '@element-plus/icons-vue'

const activeTab = ref('pending')
const pendingConsults = ref([])
const historyConsults = ref([])
const showConsultForm = ref(false)
const submitting = ref(false)
const consultFormRef = ref(null)

const chatMessages = ref([])
const chatInputMessage = ref('')
const selectedPatientId = ref(null)
const patients = ref([])
const scrollbarRef = ref(null)
const innerRef = ref(null)

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const consultForm = ref({ id: null, patientId: null, patientName: '', symptoms: '', diagnosis: '', suggestion: '', createTime: '' })

const consultRules = {
  diagnosis: [{ required: true, message: '请录入诊断结论', trigger: 'blur' }],
  suggestion: [{ required: true, message: '请填写医嘱建议', trigger: 'blur' }]
}

onMounted(() => {
  // 模拟数据
  pendingConsults.value = [
    { id: 1, patientId: 2, patientName: '李四', symptoms: '持续咳嗽一周，伴有轻微发热，早晚咳痰加重。', createTime: '2026-01-04 10:00:00' },
    { id: 2, patientId: 3, patientName: '王五', symptoms: '胃部不适，食欲不振，感觉腹胀难受。', createTime: '2026-01-04 09:30:00' }
  ]
  historyConsults.value = [
    { id: 10, patientId: 1, patientName: '张三', symptoms: '头痛头晕', diagnosis: '感冒初期', suggestion: '多休息，多喝温水', createTime: '2026-01-03 14:30:00' }
  ]
  loadPatients()
})

const loadPatients = async () => {
  try {
    const res = await axios.get('/api/user/list')
    patients.value = res.data.data.filter(user => user.role === 'PATIENT')
  } catch (error) {
    ElMessage.error('无法同步在线患者')
  }
}

const selectPatient = async (patientId) => {
  selectedPatientId.value = patientId
  try {
    const res = await axios.get(`/api/message/chat/${userInfo.id}/DOCTOR/${patientId}/PATIENT`)
    chatMessages.value = res.data.data || []
    scrollToBottom()
  } catch (error) {
    chatMessages.value = []
  }
}

const sendChatMessage = async () => {
  if (!chatInputMessage.value.trim() || !selectedPatientId.value) return

  try {
    const messageData = {
      senderId: userInfo.id, senderType: 'DOCTOR',
      receiverId: selectedPatientId.value, receiverType: 'PATIENT',
      content: chatInputMessage.value.trim()
    }
    const res = await axios.post('/api/message/send', messageData)
    if (res.data.code === 200) {
      chatMessages.value.push({
        ...messageData,
        createTime: new Date().toLocaleTimeString(),
        senderId: userInfo.id
      })
      chatInputMessage.value = ''
      scrollToBottom()
    }
  } catch (error) {
    ElMessage.error('消息发送失败')
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (scrollbarRef.value) {
    scrollbarRef.value.setScrollTop(innerRef.value.scrollHeight)
  }
}

const getPatientName = (id) => patients.value.find(p => p.id === id)?.realName || '未知患者'

const handleConsult = (row) => {
  Object.assign(consultForm.value, row)
  showConsultForm.value = true
}

const submitConsult = async () => {
  consultFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      ElMessage.success('诊断指导已成功签发')
      showConsultForm.value = false
      // 逻辑处理：将待办移至历史...
      const idx = pendingConsults.value.findIndex(i => i.id === consultForm.value.id)
      if (idx !== -1) {
        historyConsults.value.unshift({...pendingConsults.value[idx], diagnosis: consultForm.value.diagnosis})
        pendingConsults.value.splice(idx, 1)
      }
    } catch (error) {
      ElMessage.error('处理失败')
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped>
.consult-management-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.main-card {
  border: none;
  border-radius: 12px;
}

.header-wrapper {
  display: flex;
  align-items: center;
}
.title-group {
  display: flex;
  align-items: center;
  gap: 10px;
}
.header-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

/* Tabs 样式 */
.custom-tabs :deep(.el-tabs__header) {
  margin-bottom: 24px;
}
.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}
.tab-badge { margin-left: 4px; }

/* 表格内样式 */
.patient-info { display: flex; align-items: center; gap: 10px; }
.p-avatar { background-color: #409EFF; font-weight: bold; }
.p-name { font-weight: 600; }
.symptom-preview { color: #606266; font-size: 13.5px; line-height: 1.5; }
.diag-tag { font-weight: 600; }

/* IM 实时咨询布局 */
.im-layout {
  display: flex;
  height: 600px;
  border: 1px solid #f0f2f5;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
}

.im-sidebar {
  width: 280px;
  border-right: 1px solid #f0f2f5;
  background: #fafafa;
  display: flex;
  flex-direction: column;
}
.sidebar-header {
  padding: 15px;
  font-weight: bold;
  font-size: 14px;
  border-bottom: 1px solid #eee;
}

.patient-list-item {
  display: flex;
  padding: 15px;
  gap: 12px;
  cursor: pointer;
  transition: all 0.2s;
}
.patient-list-item:hover { background: #f0f7ff; }
.patient-list-item.active { background: #e6f7ff; border-right: 3px solid #409EFF; }
.list-avatar { background: #909399; }
.item-meta { flex: 1; overflow: hidden; }
.name-row { display: flex; justify-content: space-between; margin-bottom: 4px; }
.name { font-weight: bold; font-size: 14px; }
.time { font-size: 11px; color: #999; }
.last-msg { font-size: 12px; color: #909399; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.im-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
}
.im-header {
  padding: 15px 20px;
  border-bottom: 1px solid #f0f2f5;
  display: flex;
  align-items: center;
  gap: 15px;
}
.active-p-name { font-weight: bold; font-size: 16px; }

.im-messages { flex: 1; padding: 20px; background: #f9fbfd; }
.msg-list { display: flex; flex-direction: column; gap: 20px; }
.msg-wrapper { display: flex; gap: 10px; max-width: 80%; }
.msg-wrapper.is-me { align-self: flex-end; flex-direction: row-reverse; }
.msg-bubble {
  padding: 10px 15px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}
.is-other .msg-bubble { background: #fff; color: #333; border-top-left-radius: 2px; }
.is-me .msg-bubble { background: #409EFF; color: #fff; border-top-right-radius: 2px; }
.msg-time { font-size: 10px; color: #999; margin-top: 5px; text-align: inherit; }
.is-me .msg-time { text-align: right; }

.im-footer { padding: 20px; border-top: 1px solid #f0f2f5; }
.footer-ops { display: flex; justify-content: space-between; align-items: center; margin-top: 10px; }
.tip { font-size: 12px; color: #999; }

/* 弹窗样式 */
.mb-20 { margin-bottom: 20px; }
.professional-dialog :deep(.el-dialog__header) { border-bottom: 1px solid #f0f0f0; }
.report-form :deep(.el-form-item__label) { font-weight: bold; color: #409EFF; }
</style>