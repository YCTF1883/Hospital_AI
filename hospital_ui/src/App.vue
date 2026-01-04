<template>
  <!-- 如果是登录页或注册页，直接显示内容 -->
  <router-view v-if="isAuthPage" />

  <!-- 否则显示主布局 -->
  <el-container v-else class="layout-container">
    <!-- 1. 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="aside-wrapper">
      <div class="logo-box">
        <el-icon :size="24" color="#409EFF"><HelpFilled /></el-icon>
        <span v-show="!isCollapse" class="logo-text">智慧医疗 AI 系统</span>
      </div>

      <el-scrollbar>
        <el-menu
            :collapse="isCollapse"
            :default-active="$route.path"
            background-color="#001529"
            text-color="#b7bdc3"
            active-text-color="#ffffff"
            router
            class="el-menu-vertical"
        >
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>系统首页</span>
          </el-menu-item>

          <!-- 患者模块 -->
          <el-menu-item-group v-if="userRole === 'PATIENT'" title="医疗服务">
            <el-menu-item index="/hospital-info">
              <el-icon><OfficeBuilding /></el-icon>
              <span>医院概况</span>
            </el-menu-item>
            <el-menu-item index="/ai-consult">
              <el-icon><Cpu /></el-icon>
              <span>AI 智能导诊</span>
            </el-menu-item>
            <el-menu-item index="/doctor-list">
              <el-icon><Calendar /></el-icon>
              <span>预约挂号</span>
            </el-menu-item>
            <el-menu-item index="/patient-consult">
              <el-icon><ChatDotSquare /></el-icon>
              <span>咨询医生</span>
            </el-menu-item>
            <el-menu-item index="/my-appt">
              <el-icon><Memo /></el-icon>
              <span>我的预约</span>
            </el-menu-item>
            <el-menu-item index="/medical-record">
              <el-icon><FolderOpened /></el-icon>
              <span>我的病历</span>
            </el-menu-item>
          </el-menu-item-group>

          <!-- 医生模块 -->
          <el-menu-item-group v-if="userRole === 'DOCTOR'" title="临床工作台">
            <el-menu-item index="/doctor-appointments">
              <el-icon><List /></el-icon>
              <span>今日接诊</span>
            </el-menu-item>
            <el-menu-item index="/doctor-consult">
              <el-icon><ChatLineRound /></el-icon>
              <span>在线问诊</span>
            </el-menu-item>
            <el-menu-item index="/doctor-medical-records">
              <el-icon><Collection /></el-icon>
              <span>病历存根</span>
            </el-menu-item>
          </el-menu-item-group>

          <!-- 管理员模块 -->
          <el-menu-item-group v-if="userRole === 'ADMIN'" title="后台管理">
            <el-menu-item index="/admin-user">
              <el-icon><User /></el-icon>
              <span>用户权限</span>
            </el-menu-item>
            <el-menu-item index="/dept-list">
              <el-icon><Place /></el-icon>
              <span>科室维护</span>
            </el-menu-item>
            <el-menu-item index="/drug-management">
              <el-icon><Box /></el-icon>
              <span>药品库存</span>
            </el-menu-item>
            <el-menu-item index="/weekly-report">
              <el-icon><Notebook /></el-icon>
              <span>周报管理</span>
            </el-menu-item>
            <el-menu-item index="/chat-room">
              <el-icon><Connection /></el-icon>
              <span>实时消息</span>
            </el-menu-item>
            <el-menu-item index="/admin-chart">
              <el-icon><DataAnalysis /></el-icon>
              <span>数据大屏</span>
            </el-menu-item>
          </el-menu-item-group>

          <el-divider border-style="dashed" class="nav-divider" />

          <!-- 公共模块 -->
          <el-menu-item index="/notices">
            <el-icon><Notification /></el-icon>
            <span>医院公告</span>
          </el-menu-item>
          <el-menu-item index="/user-profile">
            <el-icon><Setting /></el-icon>
            <span>个人设置</span>
          </el-menu-item>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 2. 主体区 -->
    <el-container class="main-wrapper">
      <!-- 顶部 Header -->
      <el-header class="top-header">
        <div class="left-box">
          <el-button link @click="isCollapse = !isCollapse">
            <el-icon :size="20"><Expand v-if="isCollapse"/><Fold v-else/></el-icon>
          </el-button>
          <span class="page-title">{{ $route.meta.title || '工作台' }}</span>
        </div>

        <div class="right-box">
          <el-dropdown trigger="click">
            <div class="user-dropdown">
              <el-avatar :size="32" class="header-avatar">{{ userInitial }}</el-avatar>
              <span class="user-name">{{ userName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item icon="User" @click="router.push('/user-profile')">个人中心</el-dropdown-item>
                <el-dropdown-item icon="SwitchButton" divided @click="handleLogout" class="logout-item">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 路由内容区 -->
      <el-main class="content-body">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import {
  HomeFilled, OfficeBuilding, Cpu, Calendar, ChatDotSquare, Memo, FolderOpened,
  List, ChatLineRound, Collection, User, Place, Box, Notebook, Connection,
  DataAnalysis, Notification, Setting, ArrowDown, HelpFilled, Expand, Fold
} from '@element-plus/icons-vue';

const router = useRouter();
const route = useRoute();

const isCollapse = ref(false);
const userRole = ref('');
const userName = ref('');
const userInitial = computed(() => userName.value.charAt(0) || 'U');

const isAuthPage = computed(() => ['/login', '/register'].includes(route.path));

// 监听路由变化，同步用户信息
watch(() => route.path, () => {
  const user = JSON.parse(localStorage.getItem('userInfo') || '{}');
  userRole.value = user.role || '';
  userName.value = user.realName || user.username || '';
}, { immediate: true });

const handleLogout = () => {
  localStorage.clear();
  router.push('/login');
};
</script>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* 侧边栏样式 */
.aside-wrapper {
  background-color: #001529;
  transition: width 0.3s cubic-bezier(0.2, 0, 0, 1);
  display: flex;
  flex-direction: column;
}

.logo-box {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 0 15px;
  background-color: #002140;
}
.logo-text {
  color: #fff;
  font-weight: bold;
  font-size: 16px;
  white-space: nowrap;
}

.nav-divider {
  margin: 15px 20px;
  opacity: 0.1;
}

:deep(.el-menu) {
  border-right: none;
}
:deep(.el-menu-item-group__title) {
  padding: 15px 20px 8px;
  color: #595959;
  font-size: 12px;
  text-transform: uppercase;
}
:deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
  border-radius: 4px;
  margin: 0 10px;
  width: calc(100% - 20px);
}
:deep(.el-menu-item:not(.is-active)) {
  margin: 0 10px;
  width: calc(100% - 20px);
  border-radius: 4px;
}

/* 顶部 Header */
.top-header {
  background-color: #fff;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 10;
}

.left-box {
  display: flex;
  align-items: center;
  gap: 15px;
}
.page-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-dropdown:hover {
  background-color: #f5f5f5;
}
.header-avatar {
  background-color: #409EFF;
  font-weight: bold;
}
.user-name {
  font-size: 14px;
  color: #666;
}
.logout-item {
  color: #f56c6c;
}

/* 内容体 */
.content-body {
  background-color: #f5f7fa;
  padding: 24px;
  overflow-y: auto;
}

/* 切换动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>