<template>
  <div class="hospital-portal">
    <!-- 1. 品牌 Banner 区 -->
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hospital-name">智慧医疗科研中心</h1>
        <p class="hospital-slogan">精诚大医 · 仁心惠民 | 科技引领健康未来</p>
        <div class="stat-badges">
          <div class="stat-item">
            <span class="num">30+</span>
            <span class="label">临床科室</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="num">500+</span>
            <span class="label">在职专家</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="num">3A</span>
            <span class="label">三级甲等</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 2. 医院简介 -->
    <div class="section-container">
      <el-card shadow="never" class="info-card">
        <div class="card-title">
          <el-icon><OfficeBuilding /></el-icon> 医院简介
        </div>
        <div class="info-body">
          <p>本医院是一家集<strong>医疗、教学、科研、预防保健</strong>为一体的现代化综合性三级甲等医院。我们始终坚持“以患者为中心”的服务宗旨，致力于为广大市民提供全方位、高品质的医疗健康服务。</p>
          <p>医院建筑面积达 12 万平方米，设有 30 多个重点临床科室和 10 个高端医技科室，拥有全球领先的医疗诊断设备和一支由多名国家级名医领衔的技术精湛团队。</p>
        </div>
      </el-card>
    </div>

    <!-- 3. 科室导览 -->
    <div class="section-container">
      <div class="section-header">
        <h2 class="title">精品科室导览</h2>
        <p class="subtitle">Departments Introduction</p>
      </div>

      <el-row :gutter="20">
        <el-col :span="8" v-for="dept in departments" :key="dept.id" class="mb-20">
          <el-card shadow="hover" class="dept-card">
            <div class="dept-card-header">
              <el-icon class="dept-icon"><FirstAidKit /></el-icon>
              <h3 class="dept-name">{{ dept.deptName }}</h3>
            </div>
            <p class="dept-desc">{{ dept.description || '暂无详细介绍' }}</p>
            <div class="dept-footer">
              <el-icon><Location /></el-icon>
              <span>{{ dept.location || '门诊大楼' }}</span>
            </div>
          </el-card>
        </el-col>
        <!-- 如果没有数据时显示 -->
        <el-col :span="24" v-if="departments.length === 0">
          <el-empty description="暂无科室数据" />
        </el-col>
      </el-row>
    </div>

    <!-- 4. 专家团队 -->
    <div class="section-container">
      <div class="section-header">
        <h2 class="title">专家人才库</h2>
        <p class="subtitle">Expert Team</p>
      </div>

      <el-row :gutter="20">
        <el-col :span="6" v-for="doc in doctors" :key="doc.id" class="mb-20">
          <el-card shadow="hover" class="doctor-card" :body-style="{ padding: '0px' }">
            <div class="doctor-top">
              <el-avatar :size="70" class="doc-avatar">{{ doc.name.charAt(0) }}</el-avatar>
              <div class="doc-main-info">
                <h4 class="name">{{ doc.name }}</h4>
                <el-tag size="small" type="primary" effect="plain">{{ doc.title }}</el-tag>
              </div>
            </div>
            <div class="doctor-mid">
              <div class="doc-dept">
                <el-icon><Memo /></el-icon> {{ doc.deptName }}
              </div>
              <p class="doc-specialty">{{ doc.specialty || '擅长各类全科常见病症诊断' }}</p>
            </div>
            <div class="doctor-bottom">
              <el-button type="primary" class="appt-btn" @click="goToAppt(doc)">立即预约挂号</el-button>
            </div>
          </el-card>
        </el-col>
        <!-- 如果没有数据时显示 -->
        <el-col :span="24" v-if="doctors.length === 0">
          <el-empty description="暂无专家数据" />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { OfficeBuilding, FirstAidKit, Location, Memo } from '@element-plus/icons-vue'

const router = useRouter()
const departments = ref([])
const doctors = ref([])

onMounted(async () => {
  try {
    const [deptRes, docRes] = await Promise.all([
      axios.get('/api/department/list'),
      axios.get('/api/doctor/search')
    ])
    departments.value = deptRes.data.data || []
    doctors.value = docRes.data.data || []
  } catch (error) {
    console.error('数据加载失败', error)
  }
})

const goToAppt = (row) => {
  router.push({
    path: '/appt-form',
    query: { doctorId: row.id, doctorName: row.name }
  })
}
</script>

<style scoped>
.hospital-portal {
  background-color: #f8fafc;
  min-height: 100vh;
  padding-bottom: 50px;
}

/* Banner 区 */
.hero-section {
  height: 380px;
  background: linear-gradient(135deg, #0052D4 0%, #4364F7 50%, #6FB1FC 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #fff;
  position: relative;
  margin-bottom: -60px;
}
.hospital-name { font-size: 42px; margin: 0; font-weight: 800; letter-spacing: 2px; }
.hospital-slogan { font-size: 18px; margin: 15px 0 30px; opacity: 0.9; }

.stat-badges {
  display: flex;
  gap: 40px;
  justify-content: center;
}
.stat-item { display: flex; flex-direction: column; }
.stat-item .num { font-size: 28px; font-weight: bold; }
.stat-item .label { font-size: 13px; opacity: 0.8; }
.stat-divider { width: 1px; height: 40px; background: rgba(255,255,255,0.3); }

/* 简介卡片 */
.section-container {
  max-width: 1200px;
  margin: 0 auto 50px;
  padding: 0 20px;
}
.info-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 10px 25px rgba(0,0,0,0.05) !important;
}
.card-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
}
.info-body { line-height: 2; color: #606266; font-size: 16px; }

/* 章节头部 */
.section-header { text-align: center; margin-bottom: 40px; }
.section-header .title { font-size: 28px; color: #303133; margin: 0; }
.section-header .subtitle {
  font-size: 14px; color: #909399; margin: 5px 0 0;
  text-transform: uppercase; letter-spacing: 2px;
}

/* 科室卡片 */
.dept-card {
  height: 100%;
  border-radius: 12px;
  border: 1px solid #edf2f7;
  transition: all 0.3s;
}
.dept-card-header { display: flex; align-items: center; gap: 12px; margin-bottom: 15px; }
.dept-icon { font-size: 24px; color: #409EFF; }
.dept-name { margin: 0; font-size: 18px; color: #2d3748; }
.dept-desc {
  font-size: 14px; color: #718096; line-height: 1.6;
  height: 65px; overflow: hidden; display: -webkit-box;
  -webkit-line-clamp: 3; -webkit-box-orient: vertical;
}
.dept-footer { margin-top: 15px; display: flex; align-items: center; gap: 8px; color: #a0aec0; font-size: 13px; }

/* 专家名片 */
.doctor-card { border-radius: 16px; overflow: hidden; border: none; transition: transform 0.3s; }
.doctor-card:hover { transform: translateY(-8px); }
.doctor-top {
  background: linear-gradient(to bottom, #f0f7ff, #ffffff);
  padding: 25px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.doc-avatar {
  background: #409EFF; font-weight: bold; font-size: 24px;
  box-shadow: 0 4px 10px rgba(64,158,255,0.3);
  margin-bottom: 15px;
}
.doc-main-info .name { margin: 0 0 8px 0; font-size: 18px; color: #2d3748; }

.doctor-mid { padding: 15px 20px; height: 110px; }
.doc-dept { font-size: 13px; color: #409EFF; font-weight: 600; margin-bottom: 8px; display: flex; align-items: center; gap: 5px; }
.doc-specialty { font-size: 13px; color: #718096; line-height: 1.5; margin: 0; }

.doctor-bottom { padding: 0 20px 20px; }
.appt-btn { width: 100%; border-radius: 8px; font-weight: bold; }

.mb-20 { margin-bottom: 24px; }
</style>