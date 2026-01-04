<template>
  <div class="dashboard-container">
    <!-- 顶部核心指标概览 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6" v-for="(item, index) in summaryData" :key="index">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: item.bg }">
              <el-icon :size="24" :color="item.color"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-value">{{ item.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">科室预约分布</span>
              <el-tag size="small">实时数据</el-tag>
            </div>
          </template>
          <div id="deptChart" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">用户角色构成</span>
              <el-tag type="success" size="small">全站统计</el-tag>
            </div>
          </template>
          <div id="userChart" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="24">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">月度业务趋势分析</span>
              <div class="header-ops">
                <el-radio-group v-model="trendTime" size="small">
                  <el-radio-button label="year">本年</el-radio-button>
                  <el-radio-button label="half">近半年</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </template>
          <div id="trendChart" class="chart-box trend-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { User, Calendar, Suitcase, Star } from '@element-plus/icons-vue'

let deptChart = null
let userChart = null
let trendChart = null
const trendTime = ref('year')

// 核心指标数据
const summaryData = [
  { label: '累计用户', value: '1,280', icon: 'User', color: '#409EFF', bg: '#ecf5ff' },
  { label: '今日预约', value: '42', icon: 'Calendar', color: '#67C23A', bg: '#f0f9eb' },
  { label: '在职医生', value: '85', icon: 'Suitcase', color: '#E6A23C', bg: '#fdf6ec' },
  { label: '好评率', value: '98.5%', icon: 'Star', color: '#F56C6C', bg: '#fef0f0' }
]

// 定义医疗风格色盘
const medicalColors = ['#409EFF', '#67C23A', '#FAC858', '#EE6666', '#73C0DE', '#3BA272']

// 数据集
const deptData = [
  { name: '内科', value: 120 }, { name: '外科', value: 98 },
  { name: '儿科', value: 75 }, { name: '妇产科', value: 89 },
  { name: '眼科', value: 65 }, { name: '皮肤科', value: 52 }
]

const userData = [
  { name: '普通患者', value: 850 },
  { name: '医护人员', value: 45 },
  { name: '系统管理', value: 5 }
]

const trendData = {
  xAxis: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
  data: [120, 132, 101, 134, 90, 230, 210, 180, 190, 220, 200, 250]
}

onMounted(() => {
  // 1. 科室分布环形图
  deptChart = echarts.init(document.getElementById('deptChart'))
  deptChart.setOption({
    color: medicalColors,
    tooltip: { trigger: 'item' },
    legend: { bottom: '0%', left: 'center', icon: 'circle', itemWidth: 8 },
    series: [{
      name: '预约数量',
      type: 'pie',
      radius: ['45%', '70%'], // 环形
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: deptData
    }]
  })

  // 2. 用户角色环形图
  userChart = echarts.init(document.getElementById('userChart'))
  userChart.setOption({
    color: ['#409EFF', '#67C23A', '#E6A23C'],
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', right: '5%', top: 'center', icon: 'circle' },
    series: [{
      name: '用户数量',
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['40%', '50%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{d}%' },
      data: userData
    }]
  })

  // 3. 趋势面积图
  trendChart = echarts.init(document.getElementById('trendChart'))
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trendData.xAxis,
      axisLine: { lineStyle: { color: '#DCDFE6' } }
    },
    yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed' } } },
    series: [{
      name: '预约量',
      data: trendData.data,
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { width: 4, color: '#409EFF' },
      itemStyle: { color: '#409EFF' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64,158,255,0.3)' },
          { offset: 1, color: 'rgba(64,158,255,0)' }
        ])
      }
    }]
  })

  window.addEventListener('resize', handleResize)
})

const handleResize = () => {
  deptChart && deptChart.resize()
  userChart && userChart.resize()
  trendChart && trendChart.resize()
}

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  deptChart?.dispose()
  userChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.dashboard-container {
  padding: 24px;
  background-color: #f5f7fa; /* 统一的背景底色 */
  min-height: calc(100vh - 60px);
}

/* 统计卡片样式 */
.stat-row {
  margin-bottom: 24px;
}
.stat-card {
  border-radius: 12px;
  border: none;
  transition: all 0.3s;
}
.stat-content {
  display: flex;
  align-items: center;
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 16px;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

/* 图表卡片样式 */
.chart-card {
  border-radius: 12px;
  border: none;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  position: relative;
  padding-left: 12px;
}
.header-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 16px;
  background-color: #409EFF;
  border-radius: 2px;
}

.chart-box {
  height: 350px;
  width: 100%;
}
.trend-box {
  height: 400px;
}
.mt-20 {
  margin-top: 24px;
}
</style>