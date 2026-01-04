<template>
  <div class="consult-page-wrapper">
    <el-card class="consult-main-card" shadow="never">
      <div class="im-layout">
        <!-- 左侧：医生列表/选择区 -->
        <aside class="im-sidebar">
          <div class="sidebar-header">
            <span class="title">选择咨询医生</span>
            <el-input
                v-model="doctorSearch"
                placeholder="搜索医生、科室..."
                prefix-icon="Search"
                size="small"
                class="sidebar-search"
                clearable
            />
          </div>
          <el-scrollbar>
            <div
                v-for="doc in filteredDoctors"
                :key="doc.id"
                class="doctor-item"
                :class="{ active: selectedDoctorId === doc.id }"
                @click="selectDoctor(doc.id)"
            >
              <el-avatar :size="40" class="doc-avatar">{{ doc.name.charAt(0) }}</el-avatar>
              <div class="doc-brief">
                <div class="name-row">
                  <span class="name">{{ doc.name }}</span>
                  <el-tag size="small" effect="plain" class="title-tag">{{ doc.title }}</el-tag>
                </div>
                <div class="dept">{{ doc.deptName }}</div>
              </div>
            </div>
            <el-empty v-if="filteredDoctors.length === 0" :image-size="60" description="未找到相关医生" />
          </el-scrollbar>
        </aside>

        <!-- 右侧：对话主窗体 -->
        <main class="im-main">
          <template v-if="selectedDoctorId">
            <!-- 对话头部 -->
            <header class="im-header">
              <div class="active-doc-info">
                <el-icon class="status-icon" color="#67C23A"><CircleCheckFilled /></el-icon>
                <span class="name">正在与 {{ getDoctorName(selectedDoctorId) }} 对话中</span>
              </div>
              <el-button link type="primary" icon="Memo" @click="$router.push('/doctor-list')">医生主页</el-button>
            </header>

            <!-- 聊天记录区 -->
            <el-scrollbar ref="scrollbarRef" class="im-chat-body">
              <div class="msg-list" ref="innerRef">
                <div
                    v-for="(msg, index) in messages"
                    :key="index"
                    :class="['msg-wrapper', msg.senderId === userInfo.id ? 'is-me' : 'is-other']"
                >
                  <el-avatar :size="34" class="msg-avatar" :class="msg.senderType">
                    {{ msg.senderType === 'PATIENT' ? '我' : '医' }}
                  </el-avatar>
                  <div class="msg-bubble-group">
                    <div class="msg-bubble">
                      {{ msg.content }}
                    </div>
                    <div class="msg-time">{{ msg.createTime }}</div>
                  </div>
                </div>
              </div>
            </el-scrollbar>

            <!-- 输入区域 -->
            <footer class="im-footer">
              <div class="footer-toolbar">
                <el-button link icon="Picture"></el-button>
                <el-button link icon="FolderOpened"></el-button>
                <span class="tip-text">请详细描述您的症状和病史</span>
              </div>
              <div class="input-action-box">
                <el-input
                    v-model="inputMessage"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入您要咨询的问题..."
                    resize="none"
                    @keyup.enter.native="sendMessage"
                />
                <div class="btn-row">
                  <el-button
                      type="primary"
                      icon="Promotion"
                      class="send-btn"
                      :disabled="!inputMessage.trim()"
                      @click="sendMessage"
                  >
                    发送咨询
                  </el-button>
                </div>
              </div>
            </footer>
          </template>

          <template v-else>
            <div class="empty-state">
              <el-empty :image-size="200" description="请从左侧列表选择一位专业医生开始在线问诊">
                <el-button type="primary" @click="$router.push('/doctor-list')">去科室看看</el-button>
              </el-empty>
            </div>
          </template>
        </main>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Search, Promotion, CircleCheckFilled, Memo, Picture, FolderOpened } from '@element-plus/icons-vue'

const messages = ref([])
const inputMessage = ref('')
const selectedDoctorId = ref(null)
const doctors = ref([])
const doctorSearch = ref('')
const loading = ref(false)
const scrollbarRef = ref(null)
const innerRef = ref(null)
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 过滤后的医生列表
const filteredDoctors = computed(() => {
  return doctors.value.filter(d =>
      d.name.includes(doctorSearch.value) || d.deptName.includes(doctorSearch.value)
  )
})

const getDoctors = async () => {
  try {
    const res = await axios.get('/api/doctor/search')
    doctors.value = res.data.data
  } catch (error) {
    ElMessage.error('无法同步医生排班信息')
  }
}

const selectDoctor = async (doctorId) => {
  selectedDoctorId.value = doctorId
  loading.value = true
  try {
    const res = await axios.get(`/api/message/chat/${userInfo.id}/PATIENT/${doctorId}/DOCTOR`)
    messages.value = res.data.data || []
    scrollToBottom()
  } catch (error) {
    messages.value = []
  } finally {
    loading.value = false
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || !selectedDoctorId.value) return

  try {
    const messageData = {
      senderId: userInfo.id,
      senderType: 'PATIENT',
      receiverId: selectedDoctorId.value,
      receiverType: 'DOCTOR',
      content: inputMessage.value.trim()
    }

    const res = await axios.post('/api/message/send', messageData)
    if (res.data.code === 200) {
      messages.value.push({
        ...messageData,
        createTime: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
        id: Date.now()
      })
      inputMessage.value = ''
      scrollToBottom()
    }
  } catch (error) {
    ElMessage.error('消息发送失败，请检查网络')
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (scrollbarRef.value) {
    scrollbarRef.value.setScrollTop(innerRef.value.scrollHeight)
  }
}

const getDoctorName = (id) => doctors.value.find(d => d.id === id)?.name || '专家医生'

onMounted(getDoctors)
</script>

<style scoped>
.consult-page-wrapper {
  padding: 24px;
  background-color: #f5f7fa;
  height: calc(100vh - 60px);
  display: flex;
  justify-content: center;
}

.consult-main-card {
  width: 100%;
  max-width: 1100px;
  height: 100%;
  border: none;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.05) !important;
}

:deep(.el-card__body) {
  padding: 0;
  height: 100%;
}

.im-layout {
  display: flex;
  height: 100%;
}

/* 左侧边栏 */
.im-sidebar {
  width: 300px;
  background-color: #fff;
  border-right: 1px solid #f0f2f5;
  display: flex;
  flex-direction: column;
}
.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #f0f2f5;
}
.sidebar-header .title {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}
.doctor-item {
  display: flex;
  padding: 16px 20px;
  gap: 14px;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 1px solid #f9f9f9;
}
.doctor-item:hover { background-color: #f0f7ff; }
.doctor-item.active { background-color: #eef5fe; border-right: 3px solid #409EFF; }
.doc-avatar { background: linear-gradient(135deg, #409EFF, #73c0de); font-weight: bold; }
.doc-brief { flex: 1; overflow: hidden; }
.name-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 4px; }
.name { font-weight: 600; font-size: 14px; color: #303133; }
.title-tag { transform: scale(0.85); origin: left center; }
.dept { font-size: 12px; color: #909399; }

/* 右侧聊天窗口 */
.im-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #fff;
}
.im-header {
  padding: 15px 25px;
  background-color: #fff;
  border-bottom: 1px solid #f0f2f5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.active-doc-info { display: flex; align-items: center; gap: 8px; }
.active-doc-info .name { font-weight: 600; font-size: 15px; color: #303133; }

.im-chat-body {
  flex: 1;
  background-color: #f9fbfd;
  padding: 20px;
}
.msg-list { display: flex; flex-direction: column; gap: 24px; padding-bottom: 10px; }

.msg-wrapper { display: flex; gap: 12px; max-width: 85%; }
.msg-wrapper.is-me { align-self: flex-end; flex-direction: row-reverse; }
.msg-avatar.PATIENT { background-color: #e4e7ed; color: #606266; }
.msg-avatar.DOCTOR { background: linear-gradient(135deg, #409EFF, #67c23a); }

.msg-bubble {
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.6;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}
.is-other .msg-bubble { background-color: #fff; color: #303133; border-top-left-radius: 2px; }
.is-me .msg-bubble { background: linear-gradient(135deg, #409EFF, #3a8ee6); color: #fff; border-top-right-radius: 2px; }

.msg-time { font-size: 10px; color: #c0c4cc; margin-top: 6px; text-align: inherit; }
.is-me .msg-time { text-align: right; }

/* 底部输入区 */
.im-footer {
  padding: 15px 25px 25px;
  border-top: 1px solid #f0f2f5;
  background-color: #fff;
}
.footer-toolbar { margin-bottom: 10px; display: flex; align-items: center; gap: 8px; }
.tip-text { margin-left: auto; font-size: 12px; color: #c0c4cc; }

.input-action-box :deep(.el-textarea__inner) {
  border-radius: 8px;
  background-color: #f5f7fa;
  border: none;
  padding: 12px;
  transition: all 0.3s;
}
.input-action-box :deep(.el-textarea__inner:focus) { background-color: #fff; box-shadow: 0 0 0 1px #409eff inset; }

.btn-row { display: flex; justify-content: flex-end; margin-top: 12px; }
.send-btn { border-radius: 8px; padding: 0 24px; font-weight: 600; }

.empty-state {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>