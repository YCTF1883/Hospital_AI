<template>
  <div class="notice-detail-wrapper">
    <!-- 顶部阅读进度条 -->
    <div class="reading-progress" :style="{ width: scrollProgress + '%' }"></div>

    <div class="detail-container">
      <!-- 侧边辅助操作 -->
      <div class="side-actions">
        <el-tooltip content="返回列表" placement="right">
          <el-button circle icon="ArrowLeft" @click="$router.back()"></el-button>
        </el-tooltip>
        <el-tooltip content="打印公告" placement="right">
          <el-button circle icon="Printer" @click="handlePrint"></el-button>
        </el-tooltip>
        <el-tooltip content="收藏内容" placement="right">
          <el-button circle icon="Star"></el-button>
        </el-tooltip>
      </div>

      <el-card v-if="notice" shadow="never" class="notice-paper">
        <!-- 公告头部 -->
        <header class="notice-header">
          <div class="category-tag">
            <el-tag size="small" effect="dark">系统通知</el-tag>
          </div>
          <h1 class="notice-title">{{ notice.title }}</h1>
          <div class="notice-meta">
            <div class="meta-item">
              <el-icon><Calendar /></el-icon>
              <span>发布日期：{{ notice.createTime }}</span>
            </div>
            <div class="meta-item">
              <el-icon><User /></el-icon>
              <span>发布人：行政管理处</span>
            </div>
            <div class="meta-item">
              <el-icon><View /></el-icon>
              <span>阅读量：1.2k+</span>
            </div>
          </div>
        </header>

        <el-divider />

        <!-- 公告正文 -->
        <article class="notice-content">
          {{ notice.content }}
        </article>

        <!-- 落款 -->
        <footer class="notice-footer-signature">
          <div class="signature-box">
            <p>智慧医院医疗科研中心</p>
            <p>{{ notice.createTime?.split(' ')[0] }}</p>
            <div class="official-seal">公告专用章</div>
          </div>
        </footer>

        <el-divider />

        <!-- 底部导航 -->
        <div class="notice-pagination">
          <el-button link icon="ArrowLeft">上一篇：关于国庆假期门诊安排的通知</el-button>
          <el-button link>下一篇：无<el-icon class="el-icon--right"><ArrowRight /></el-icon></el-button>
        </div>
      </el-card>

      <!-- 加载占位 -->
      <el-skeleton v-else :rows="10" animated />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Calendar, User, View, ArrowLeft, ArrowRight, Printer, Star } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const notice = ref(null)
const scrollProgress = ref(0)

// 模拟打印功能
const handlePrint = () => {
  window.print()
}

// 监听滚动进度
const handleScroll = () => {
  const winScroll = document.documentElement.scrollTop || document.body.scrollTop
  const height = document.documentElement.scrollHeight - document.documentElement.clientHeight
  scrollProgress.value = (winScroll / height) * 100
}

onMounted(async () => {
  window.addEventListener('scroll', handleScroll)
  try {
    const res = await axios.get(`/api/notice/${route.params.id}`)
    if (res.data.code === 200) {
      notice.value = res.data.data
    } else {
      ElMessage.error("公告已过期或不存在")
      router.push('/notice-list')
    }
  } catch (error) {
    // 模拟 fallback
    notice.value = {
      title: '关于2026年春节期间门诊排班调整的正式通知',
      createTime: '2026-01-04 09:00:00',
      content: '各位患者及家属：\n\n根据国家节假日放假安排，结合我院实际工作情况，现将2026年春节期间门诊排班调整如下：\n\n一、急诊科：24小时全天候接诊，绿色通道保持畅通。\n二、专家门诊：1月25日至1月28日停诊，1月29日（正月初五）起恢复正常。详情请关注各科室公告或通过APP提前预约。\n三、核酸检测与体检中心：春节期间暂停服务。\n\n请广大患者朋友根据排班情况合理安排就诊时间。祝大家新春快乐，身体健康！'
    }
  }
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.notice-detail-wrapper {
  background-color: #f5f7fa;
  min-height: 100vh;
  padding: 40px 20px;
  position: relative;
}

/* 进度条 */
.reading-progress {
  position: fixed;
  top: 0;
  left: 0;
  height: 3px;
  background: linear-gradient(to right, #409EFF, #67C23A);
  z-index: 1000;
  transition: width 0.1s;
}

.detail-container {
  max-width: 900px;
  margin: 0 auto;
  display: flex;
  gap: 20px;
}

/* 侧边操作栏 */
.side-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
  position: sticky;
  top: 100px;
  height: fit-content;
}

/* 公告纸张样式 */
.notice-paper {
  flex: 1;
  border-radius: 4px;
  border: none;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05) !important;
  padding: 40px 50px;
  background-color: #fff;
  position: relative;
}

.notice-header {
  text-align: center;
}
.category-tag { margin-bottom: 15px; }
.notice-title {
  font-size: 28px;
  color: #303133;
  margin: 0 0 20px;
  line-height: 1.4;
  font-weight: 600;
}
.notice-meta {
  display: flex;
  justify-content: center;
  gap: 24px;
  color: #909399;
  font-size: 14px;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 正文样式 */
.notice-content {
  margin: 40px 0;
  line-height: 2;
  font-size: 17px;
  color: #444;
  white-space: pre-wrap;
  text-align: justify;
}

/* 落款签章 */
.notice-footer-signature {
  display: flex;
  justify-content: flex-end;
  margin: 60px 0 30px;
}
.signature-box {
  text-align: center;
  position: relative;
  padding-right: 20px;
}
.signature-box p { margin: 5px 0; font-weight: 600; color: #333; }
.official-seal {
  position: absolute;
  top: -20px;
  right: -20px;
  width: 100px;
  height: 100px;
  border: 3px solid rgba(245, 108, 108, 0.3);
  border-radius: 50%;
  color: rgba(245, 108, 108, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
  transform: rotate(-15deg);
  pointer-events: none;
  user-select: none;
}

.notice-pagination {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

/* 打印适配 */
@media print {
  .side-actions, .reading-progress, .notice-pagination { display: none; }
  .notice-detail-wrapper { padding: 0; background: #fff; }
  .notice-paper { box-shadow: none !important; }
}
</style>