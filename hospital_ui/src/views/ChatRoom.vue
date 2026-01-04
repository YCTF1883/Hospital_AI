<template>
  <div class="chat-page-wrapper">
    <el-card class="chat-main-card" shadow="never">
      <!-- 聊天室头部 -->
      <template #header>
        <div class="chat-room-header">
          <div class="room-info">
            <el-badge is-dot type="success" class="status-badge">
              <el-icon :size="20" class="header-icon"><ChatLineRound /></el-icon>
            </el-badge>
            <div class="room-text">
              <span class="room-name">医患在线交流厅</span>
              <span class="room-online">当前 4 人在线</span>
            </div>
          </div>
          <div class="room-actions">
            <el-button link icon="Setting">设置</el-button>
          </div>
        </div>
      </template>

      <!-- 消息显示区 -->
      <div class="chat-body">
        <el-scrollbar ref="scrollbarRef" class="chat-scroll">
          <div ref="innerRef" class="messages-list">
            <div v-for="(msg, index) in messages" :key="index"
                 :class="['message-item', { 'is-me': msg.username === currentUser.name, 'is-system': msg.isSystem }]">

              <!-- 系统消息样式 -->
              <div v-if="msg.isSystem" class="system-msg">
                <span>{{ msg.content }}</span>
              </div>

              <!-- 普通消息样式 -->
              <template v-else>
                <el-avatar :size="38" class="user-avatar" :style="{ backgroundColor: getAvatarColor(msg.username) }">
                  {{ msg.username.charAt(0) }}
                </el-avatar>

                <div class="msg-content-wrapper">
                  <div class="msg-meta">
                    <span class="user-name">{{ msg.username }}</span>
                    <el-tag v-if="getRoleTag(msg.username)" size="small" :type="getRoleTag(msg.username).type" effect="plain" class="role-tag">
                      {{ getRoleTag(msg.username).label }}
                    </el-tag>
                    <span class="msg-time">{{ formatTime(msg.time) }}</span>
                  </div>
                  <div class="msg-bubble">
                    {{ msg.content }}
                  </div>
                </div>
              </template>
            </div>
          </div>
        </el-scrollbar>
      </div>

      <!-- 底部输入区 -->
      <div class="chat-input-section">
        <div class="input-toolbar">
          <el-button link icon="FolderAdd"></el-button>
          <el-button link icon="Picture"></el-button>
          <el-button link icon="CircleCheck"></el-button>
        </div>
        <div class="input-box-wrapper">
          <el-input
              v-model="inputMessage"
              placeholder="在此输入您的消息，按回车发送..."
              @keyup.enter="sendMessage"
              resize="none"
              class="main-input"
          >
            <template #append>
              <el-button type="primary" @click="sendMessage">
                <el-icon><Promotion /></el-icon> 发送
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import { ChatLineRound, Promotion, FolderAdd, Picture, CircleCheck, Setting } from '@element-plus/icons-vue'

const scrollbarRef = ref(null)
const innerRef = ref(null)
const inputMessage = ref('')
const messages = ref([])

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const currentUser = {
  name: userInfo.realName || userInfo.username || '我',
  role: userInfo.role
}

// 初始化模拟数据
onMounted(() => {
  messages.value = [
    { id: 1, username: '系统通知', content: '欢迎来到医院聊天室，请文明交流。', time: '2026-01-04 09:00', isSystem: true },
    { id: 2, username: '张医生', content: '大家早上好，今天有新的诊疗规范需要大家注意。', time: '2026-01-04 09:15', isSystem: false },
    { id: 3, username: '李护士', content: '收到，张医生，具体是什么内容？', time: '2026-01-04 09:20', isSystem: false },
    { id: 4, username: '管理员', content: '公告已发布在工作台，请查收。', time: '2026-01-04 09:30', isSystem: false }
  ]
  scrollToBottom()
})

// 角色标签逻辑
const getRoleTag = (name) => {
  if (name.includes('医生')) return { label: '医生', type: 'primary' }
  if (name.includes('护士')) return { label: '医护', type: 'success' }
  if (name.includes('管理员')) return { label: '管理', type: 'danger' }
  return null
}

// 动态头像颜色
const getAvatarColor = (name) => {
  const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
  let hash = 0
  for (let i = 0; i < name.length; i++) hash = name.charCodeAt(i) + ((hash << 5) - hash)
  return colors[Math.abs(hash) % colors.length]
}

// 时间美化
const formatTime = (timeStr) => {
  return timeStr.split(' ')[1] // 仅显示小时:分钟
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (scrollbarRef.value) {
    scrollbarRef.value.setScrollTop(innerRef.value.scrollHeight)
  }
}

const sendMessage = () => {
  if (!inputMessage.value.trim()) return

  const now = new Date()
  const newMessage = {
    id: Date.now(),
    username: currentUser.name,
    content: inputMessage.value,
    time: now.toLocaleString('zh-CN', { hour: '2-digit', minute: '2-digit', hour12: false }).replace(/\//g, '-'),
    isSystem: false
  }

  messages.value.push(newMessage)
  inputMessage.value = ''
  scrollToBottom()
}
</script>

<style scoped>
.chat-page-wrapper {
  padding: 20px;
  background-color: #f0f2f5;
  height: calc(100vh - 40px);
  display: flex;
  justify-content: center;
}

.chat-main-card {
  width: 100%;
  max-width: 900px;
  display: flex;
  flex-direction: column;
  border-radius: 12px;
  overflow: hidden;
  border: none;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08) !important;
}

:deep(.el-card__header) {
  padding: 15px 20px;
  background-color: #fff;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
}

/* 头部样式 */
.chat-room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.room-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
.room-text {
  display: flex;
  flex-direction: column;
}
.room-name {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}
.room-online {
  font-size: 12px;
  color: #909399;
}
.header-icon {
  color: #409EFF;
}

/* 聊天主体 */
.chat-body {
  flex: 1;
  background-color: #f7f9fc;
  position: relative;
  overflow: hidden;
}
.chat-scroll {
  padding: 20px;
}
.messages-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding-bottom: 20px;
}

/* 消息项基础样式 */
.message-item {
  display: flex;
  gap: 12px;
  max-width: 80%;
  align-self: flex-start;
}

/* 他人的消息背景 */
.msg-bubble {
  background-color: #fff;
  padding: 10px 14px;
  border-radius: 2px 12px 12px 12px;
  font-size: 14px;
  line-height: 1.5;
  color: #303133;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
}

/* 我的消息样式 */
.message-item.is-me {
  align-self: flex-end;
  flex-direction: row-reverse;
}
.message-item.is-me .msg-bubble {
  background-color: #409EFF;
  color: #fff;
  border-radius: 12px 2px 12px 12px;
}
.message-item.is-me .msg-meta {
  text-align: right;
  flex-direction: row-reverse;
}

/* 系统消息 */
.message-item.is-system {
  align-self: center;
  max-width: 100%;
}
.system-msg {
  background-color: rgba(0,0,0,0.05);
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  color: #909399;
}

.msg-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}
.user-name {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
}
.msg-time {
  font-size: 11px;
  color: #c0c4cc;
}
.role-tag {
  height: 18px;
  padding: 0 5px;
  font-size: 10px;
}

/* 输入区域 */
.chat-input-section {
  padding: 15px 20px;
  background-color: #fff;
  border-top: 1px solid #f0f0f0;
}
.input-toolbar {
  margin-bottom: 10px;
  display: flex;
  gap: 10px;
}
.main-input :deep(.el-input-group__append) {
  background-color: #409EFF;
  color: #fff;
  border: none;
}
.main-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background-color: #f5f7fa;
  border-radius: 8px 0 0 8px;
}
</style>