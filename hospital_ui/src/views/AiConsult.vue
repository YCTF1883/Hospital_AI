<template>
  <div class="ai-consult-container">
    <el-card class="chat-card" shadow="never">
      <!-- 头部：显示助手身份 -->
      <template #header>
        <div class="chat-header">
          <div class="ai-status">
            <div class="status-dot"></div>
            <span class="ai-name">智能导诊助手</span>
          </div>
          <el-button link type="primary" icon="Delete" @click="clearChat">清空记录</el-button>
        </div>
      </template>

      <!-- 聊天内容显示区 -->
      <el-scrollbar ref="scrollbarRef" class="chat-main">
        <div class="message-list" ref="innerRef">
          <div
              v-for="(msg, index) in chatList"
              :key="index"
              :class="['message-wrapper', msg.role]"
          >
            <!-- 头像 -->
            <el-avatar
                :size="36"
                :class="['avatar', msg.role]"
                :icon="msg.role === 'assistant' ? 'Service' : 'User'"
            >
              <template v-if="msg.role === 'assistant'">
                <el-icon><Monitor /></el-icon>
              </template>
            </el-avatar>

            <!-- 消息气泡 -->
            <div class="message-bubble-container">
              <div class="message-bubble">
                <div v-if="msg.role === 'assistant'" class="msg-text assistant-text">
                  {{ msg.content }}
                </div>
                <div v-else class="msg-text user-text">
                  {{ msg.content }}
                </div>
              </div>
              <div class="message-time">{{ currentTime() }}</div>
            </div>
          </div>

          <!-- 加载状态动画 -->
          <div v-if="loading" class="message-wrapper assistant">
            <el-avatar :size="36" class="avatar assistant"><el-icon><Monitor /></el-icon></el-avatar>
            <div class="typing-loader">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </el-scrollbar>

      <!-- 输入区 -->
      <div class="chat-footer">
        <div class="suggestion-tags">
          <el-tag
              v-for="tag in suggestions"
              :key="tag"
              class="tag-item"
              round
              effect="plain"
              @click="useSuggestion(tag)"
          >
            {{ tag }}
          </el-tag>
        </div>

        <div class="input-area">
          <el-input
              v-model="userInput"
              placeholder="请详细描述您的症状，例如：我有轻微的发热和喉咙痛..."
              @keyup.enter="sendMsg"
              :disabled="loading"
              resize="none"
              type="textarea"
              :autosize="{ minRows: 1, maxRows: 4 }"
          >
          </el-input>
          <el-button
              type="primary"
              class="send-btn"
              :loading="loading"
              icon="Promotion"
              @click="sendMsg"
          >
            发送
          </el-button>
        </div>
        <p class="disclaimer">AI 结果仅供参考，不作为诊断依据</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import axios from 'axios'
import { Monitor, User, Promotion, Service, Delete } from '@element-plus/icons-vue'

const userInput = ref('')
const loading = ref(false)
const scrollbarRef = ref(null)
const innerRef = ref(null)

const chatList = ref([
  { role: 'assistant', content: '您好！我是您的 AI 导诊助手。为了更好地帮助您，请告诉我您的症状或不舒服的地方，我会为您推荐合适的科室。' }
])

const suggestions = ['头痛发热', '皮肤瘙痒', '胃部隐痛', '最近睡眠不好']

const currentTime = () => new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })

// 自动滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (scrollbarRef.value) {
    scrollbarRef.value.setScrollTop(innerRef.value.scrollHeight)
  }
}

const sendMsg = async () => {
  if (!userInput.value.trim() || loading.value) return

  const userMsg = userInput.value
  chatList.value.push({ role: 'user', content: userMsg })
  userInput.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const res = await axios.get('/api/ai/consult', { params: { message: userMsg } })
    if (res.data.code === 200) {
      chatList.value.push({ role: 'assistant', content: res.data.data })
    }
  } catch (error) {
    chatList.value.push({ role: 'assistant', content: '对不起，系统服务暂时繁忙，请稍后再试或联系导诊台。' })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const useSuggestion = (tag) => {
  userInput.value = tag
  sendMsg()
}

const clearChat = () => {
  chatList.value = [chatList.value[0]]
}

onMounted(() => scrollToBottom())
</script>

<style scoped>
.ai-consult-container {
  height: calc(100vh - 100px);
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}

.chat-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 16px;
  border: none;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05) !important;
}

.chat-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
}

/* 头部样式 */
.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.ai-status {
  display: flex;
  align-items: center;
  gap: 8px;
}
.status-dot {
  width: 8px;
  height: 8px;
  background-color: #67C23A;
  border-radius: 50%;
  box-shadow: 0 0 8px #67C23A;
}
.ai-name {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

/* 聊天主区域 */
.chat-main {
  flex: 1;
  background-color: #f9fbfd;
  padding: 20px;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding-bottom: 20px;
}

.message-wrapper {
  display: flex;
  gap: 12px;
  max-width: 85%;
}

.message-wrapper.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.avatar.assistant {
  background: linear-gradient(135deg, #409EFF, #73c0de);
  color: #fff;
}

.avatar.user {
  background: #E6E8EB;
  color: #606266;
}

/* 气泡样式 */
.message-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.6;
  position: relative;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.assistant .message-bubble {
  background-color: #fff;
  color: #303133;
  border-top-left-radius: 4px;
}

.user .message-bubble {
  background: linear-gradient(135deg, #409EFF, #3a8ee6);
  color: #fff;
  border-top-right-radius: 4px;
}

.message-time {
  font-size: 11px;
  color: #909399;
  margin-top: 5px;
  text-align: inherit;
}

.user .message-time { text-align: right; }

/* 输入区样式 */
.chat-footer {
  padding: 20px;
  background-color: #fff;
  border-top: 1px solid #f0f2f5;
}

.suggestion-tags {
  margin-bottom: 15px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.tag-item {
  cursor: pointer;
  transition: all 0.2s;
}
.tag-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
}

.input-area {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.input-area :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 12px;
  border-color: #e4e7ed;
  background-color: #f5f7fa;
  transition: all 0.3s;
}

.input-area :deep(.el-textarea__inner:focus) {
  background-color: #fff;
  box-shadow: 0 0 0 1px #409eff inset;
}

.send-btn {
  height: 40px;
  border-radius: 10px;
  padding: 0 20px;
}

.disclaimer {
  text-align: center;
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 12px;
}

/* 打字动画 */
.typing-loader {
  display: flex;
  gap: 4px;
  padding: 15px 20px;
  background: #fff;
  border-radius: 16px;
  width: fit-content;
}
.typing-loader span {
  width: 6px;
  height: 6px;
  background-color: #409EFF;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}
.typing-loader span:nth-child(2) { animation-delay: 0.2s; }
.typing-loader span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 80%, 100% { transform: scale(0); opacity: 0.3; }
  40% { transform: scale(1); opacity: 1; }
}
</style>