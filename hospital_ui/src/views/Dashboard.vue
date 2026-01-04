<template>
  <div class="dashboard-wrapper">
    <!-- 顶部欢迎语区域 -->
    <div class="welcome-section">
      <div class="greeting-box">
        <h2 class="greeting-text">{{ getGreeting }}，{{ userInfo.realName || userInfo.username }}</h2>
        <p class="sub-text">欢迎回到智慧医疗管理系统，今天有新的待办事项需要您处理。</p>
      </div>
      <div class="current-date">
        <el-icon><Calendar /></el-icon>
        <span>{{ todayDate }}</span>
      </div>
    </div>

    <!-- 统计指标 row -->
    <el-row :gutter="20" class="stat-container">
      <el-col :span="6" v-for="item in statConfigs" :key="item.label">
        <el-card shadow="hover" class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon-box" :style="{ background: item.bgColor }">
              <el-icon :size="26" :color="item.color"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats[item.key] || 0 }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <!-- 快速导航 - 磁贴布局 -->
      <el-col :span="12">
        <el-card shadow="never" class="nav-card">
          <template #header>
            <div class="card-header">
              <span class="title">快速入口</span>
              <span class="desc">常用功能一键直达</span>
            </div>
          </template>

          <div class="quick-nav-grid">
            <div
                v-for="nav in roleNavs"
                :key="nav.path"
                class="nav-item"
                @click="$router.push(nav.path)"
            >
              <div class="nav-icon-wrapper" :class="nav.type">
                <el-icon :size="24"><component :is="nav.icon" /></el-icon>
              </div>
              <span class="nav-label">{{ nav.name }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 系统公告 - 列表美化 -->
      <el-col :span="12">
        <el-card shadow="never" class="notice-card">
          <template #header>
            <div class="card-header">
              <span class="title">系统公告</span>
              <el-button link type="primary">查看全部</el-button>
            </div>
          </template>

          <div class="notice-list">
            <div v-for="notice in notices" :key="notice.id" class="notice-item">
              <div class="notice-date">
                <span class="day">{{ formatDate(notice.createTime, 'day') }}</span>
                <span class="month">{{ formatDate(notice.createTime, 'month') }}月</span>
              </div>
              <div class="notice-body">
                <h5 class="notice-title">{{ notice.title }}</h5>
                <p class="notice-snippet">{{ notice.content }}</p>
              </div>
              <el-icon class="arrow-icon"><ArrowRight /></el-icon>
            </div>

            <el-empty v-if="!notices.length" :image-size="60" description="暂无最新公告" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import {
  ChatDotRound, User, Document, DataAnalysis,
  Calendar, ArrowRight, UserFilled, HomeFilled,
  List, Setting, Management
} from '@element-plus/icons-vue'

// 1. 获取用户信息
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const role = userInfo.role

// 2. 响应式数据
const stats = ref({ totalUsers: 0, totalDoctors: 0, totalDepartments: 0, totalAppointments: 0 })
const notices = ref([])

// 3. 统计配置
const statConfigs = [
  { label: '总用户数', key: 'totalUsers', icon: 'UserFilled', color: '#409EFF', bgColor: '#ecf5ff' },
  { label: '医生人数', key: 'totalDoctors', icon: 'HomeFilled', color: '#67C23A', bgColor: '#f0f9eb' },
  { label: '科室总数', key: 'totalDepartments', icon: 'Management', color: '#E6A23C', bgColor: '#fdf6ec' },
  { label: '预约总量', key: 'totalAppointments', icon: 'List', color: '#F56C6C', bgColor: '#fef0f0' }
]

// 4. 根据角色生成的导航
const roleNavs = computed(() => {
  const allNavs = {
    PATIENT: [
      { name: '智能导诊', path: '/ai-consult', icon: 'ChatDotRound', type: 'primary' },
      { name: '预约挂号', path: '/doctor-list', icon: 'User', type: 'success' },
      { name: '我的病历', path: '/medical-record', icon: 'Document', type: 'warning' },
      { name: '就诊评价', path: '/my-appt', icon: 'DataAnalysis', type: 'info' }
    ],
    DOCTOR: [
      { name: '患者管理', path: '/doctor-medical-records', icon: 'Document', type: 'warning' },
      { name: '今日预约', path: '/doctor-appointments', icon: 'List', type: 'primary' },
      { name: '药品管理', path: '/drug-management', icon: 'Setting', type: 'info' }
    ],
    ADMIN: [
      { name: '用户管理', path: '/admin-user', icon: 'User', type: 'danger' },
      { name: '数据大屏', path: '/admin-chart', icon: 'DataAnalysis', type: 'primary' },
      { name: '公告发布', path: '/notice-list', icon: 'Document', type: 'success' }
    ]
  }
  return allNavs[role] || []
})

// 5. 工具方法
const getGreeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const todayDate = new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })

const formatDate = (dateStr, type) => {
  const d = new Date(dateStr)
  return type === 'day' ? d.getDate().toString().padStart(2, '0') : (d.getMonth() + 1)
}

// 6. 数据获取
const fetchData = async () => {
  try {
    const [statRes, noticeRes] = await Promise.all([
      axios.get('/api/stat/dashboard'),
      axios.get('/api/notice/list')
    ])
    if (statRes.data.code === 200) stats.value = statRes.data.data
    if (noticeRes.data.code === 200) notices.value = noticeRes.data.data.slice(0, 5)
  } catch (err) {
    // 模拟数据 fallback
    notices.value = [
      { id: 1, title: '2026年春节门诊排班通知', content: '春节期间我院急诊24小时开放，部分门诊进行调整...', createTime: '2026-01-04' },
      { id: 2, title: '关于系统升级的公告', content: '为了提供更好的服务，系统将于今晚23:00进行热更新...', createTime: '2026-01-03' }
    ]
  }
}

onMounted(fetchData)
</script>

<style scoped>
.dashboard-wrapper {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 欢迎语区域 */
.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 30px;
}
.greeting-text {
  font-size: 26px;
  color: #303133;
  margin: 0 0 8px 0;
  font-weight: 600;
}
.sub-text {
  color: #909399;
  margin: 0;
  font-size: 14px;
}
.current-date {
  background: #fff;
  padding: 8px 16px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

/* 统计卡片 */
.stat-card {
  border: none;
  border-radius: 12px;
  transition: transform 0.3s;
}
.stat-card:hover {
  transform: translateY(-5px);
}
.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-icon-box {
  width: 54px;
  height: 54px;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}
.stat-label {
  font-size: 13px;
  color: #909399;
}

/* 磁贴导航 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-header .title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.card-header .desc {
  font-size: 12px;
  color: #909399;
}

.quick-nav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
  padding: 10px 0;
}
.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  background-color: #fcfcfd;
  border: 1px solid #f0f2f5;
}
.nav-item:hover {
  background-color: #fff;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  border-color: #409EFF;
}
.nav-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 12px;
}
.nav-icon-wrapper.primary { background-color: #ecf5ff; color: #409EFF; }
.nav-icon-wrapper.success { background-color: #f0f9eb; color: #67C23A; }
.nav-icon-wrapper.warning { background-color: #fdf6ec; color: #E6A23C; }
.nav-icon-wrapper.danger { background-color: #fef0f0; color: #F56C6C; }
.nav-icon-wrapper.info { background-color: #f4f4f5; color: #909399; }
.nav-label { font-size: 14px; font-weight: 500; color: #606266; }

/* 公告列表样式 */
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.notice-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}
.notice-item:hover {
  background-color: #f5f7fa;
}
.notice-date {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 50px;
  height: 50px;
  background-color: #f0f2f5;
  border-radius: 8px;
  margin-right: 16px;
  flex-shrink: 0;
}
.notice-date .day { font-size: 18px; font-weight: bold; color: #409EFF; }
.notice-date .month { font-size: 11px; color: #909399; }

.notice-body { flex: 1; overflow: hidden; }
.notice-title { margin: 0 0 4px 0; font-size: 15px; color: #303133; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.notice-snippet { margin: 0; font-size: 13px; color: #909399; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.arrow-icon { color: #C0C4CC; font-size: 14px; }
.mt-20 { margin-top: 20px; }
</style>