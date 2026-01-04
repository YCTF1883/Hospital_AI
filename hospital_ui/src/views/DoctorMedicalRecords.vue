<template>
  <div class="page-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="header-section">
          <div class="title-group">
            <span class="header-title">我开具的病历存根</span>
            <span class="header-desc">记录您过往接诊的所有电子病历档案</span>
          </div>
          <div class="header-ops">
            <el-input
                v-model="searchQuery"
                placeholder="搜索患者ID或诊断关键词"
                prefix-icon="Search"
                clearable
                class="search-input"
            />
            <el-button icon="Refresh" @click="fetchRecords">刷新列表</el-button>
          </div>
        </div>
      </template>

      <!-- 数据统计简报 -->
      <div class="record-stats">
        <div class="stat-item">
          <span class="label">累计接诊</span>
          <span class="value">{{ records.length }}</span>
        </div>
        <el-divider direction="vertical" />
        <div class="stat-item">
          <span class="label">本月开具</span>
          <span class="value">{{ currentMonthCount }}</span>
        </div>
      </div>

      <!-- 病历表格 -->
      <el-table
          v-loading="loading"
          :data="filteredRecords"
          style="width: 100%"
          class="custom-table"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column prop="createTime" label="就诊日期" width="180">
          <template #default="scope">
            <div class="time-cell">
              <el-icon><Clock /></el-icon>
              <span>{{ scope.row.createTime }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="患者档案号" width="140">
          <template #default="scope">
            <el-tag size="small" effect="plain" class="id-tag">
              ID: {{ scope.row.patientId }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="临床诊断结论" min-width="200">
          <template #default="scope">
            <div class="diagnosis-cell">
              <el-tag type="danger" effect="light" class="diag-label">确诊</el-tag>
              <span class="diag-text">{{ scope.row.diagnosis }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="suggestion" label="医嘱建议详情" show-overflow-tooltip>
          <template #default="scope">
            <span class="suggestion-text">{{ scope.row.suggestion }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="scope">
            <el-button type="primary" link icon="View" @click="viewDetail(scope.row)">
              查看档案
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 病历详情对话框（模拟电子病历单样式） -->
    <el-dialog
        v-model="detailVisible"
        title="电子病历详细档案"
        width="650px"
        class="record-detail-dialog"
    >
      <div class="medical-report-paper">
        <div class="report-header">
          <h3>智慧医院电子病历单</h3>
          <p class="report-id">编号：REC-{{ selectedRecord?.id || '0000' }}</p>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="主治医生">{{ user.realName || user.username }}</el-descriptions-item>
          <el-descriptions-item label="患者编号">{{ selectedRecord?.patientId }}</el-descriptions-item>
          <el-descriptions-item label="就诊日期" :span="2">{{ selectedRecord?.createTime }}</el-descriptions-item>
          <el-descriptions-item label="临床诊断" :span="2">
            <div class="report-content-box diagnosis">
              {{ selectedRecord?.diagnosis }}
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="医嘱与处方" :span="2">
            <div class="report-content-box suggestion">
              {{ selectedRecord?.suggestion }}
            </div>
          </el-descriptions-item>
        </el-descriptions>

        <div class="report-footer">
          <p>（电子签章有效）</p>
          <p class="print-time">打印时间：{{ new Date().toLocaleString() }}</p>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" icon="Printer" plain @click="handlePrint">打印病历</el-button>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Clock, Search, View, Printer, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)
const records = ref([])
const searchQuery = ref('')
const detailVisible = ref(false)
const selectedRecord = ref(null)

const user = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 计算本月开具数量
const currentMonthCount = computed(() => {
  const now = new Date()
  const currentMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
  return records.value.filter(r => r.createTime.startsWith(currentMonth)).length
})

// 搜索过滤
const filteredRecords = computed(() => {
  if (!searchQuery.value) return records.value
  const q = searchQuery.value.toLowerCase()
  return records.value.filter(r =>
      r.patientId.toString().includes(q) ||
      r.diagnosis.toLowerCase().includes(q) ||
      r.suggestion.toLowerCase().includes(q)
  )
})

const fetchRecords = async () => {
  loading.value = true
  try {
    const doctorName = user.realName || user.username
    const res = await axios.get(`/api/record/by-doctor/${encodeURIComponent(doctorName)}`)
    if (res.data.code === 200) {
      records.value = res.data.data
    }
  } catch (err) {
    ElMessage.error("获取病历档案失败")
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  selectedRecord.value = row
  detailVisible.value = true
}

const handlePrint = () => {
  ElMessage.info("正在生成打印预览...")
}

onMounted(fetchRecords)
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.table-card {
  border-radius: 12px;
  border: none;
}

/* 头部样式 */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  position: relative;
  padding-left: 14px;
}
.header-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  background-color: #409EFF;
  border-radius: 2px;
}
.header-desc {
  font-size: 13px;
  color: #909399;
  margin-left: 12px;
}
.search-input { width: 260px; }

/* 统计条 */
.record-stats {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 20px;
  background-color: #f8fbff;
  padding: 15px 20px;
  border-radius: 8px;
}
.stat-item .label { font-size: 13px; color: #909399; margin-right: 8px; }
.stat-item .value { font-size: 20px; font-weight: bold; color: #409EFF; }

/* 表格定制 */
.time-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
}
.diagnosis-cell {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}
.diag-label { margin-top: 2px; }
.diag-text { font-weight: 600; color: #303133; line-height: 1.5; }
.suggestion-text { color: #606266; font-size: 13.5px; }

/* 病历单详情样式 */
.medical-report-paper {
  padding: 20px;
  border: 1px solid #dcdfe6;
  background: #fff;
}
.report-header {
  text-align: center;
  border-bottom: 2px solid #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
}
.report-header h3 { margin: 0; font-size: 22px; letter-spacing: 2px; }
.report-id { font-size: 12px; color: #909399; margin-top: 5px; }

.report-content-box {
  min-height: 80px;
  padding: 10px;
  line-height: 1.6;
}
.diagnosis { font-weight: bold; color: #303133; }
.suggestion { color: #606266; }

.report-footer {
  margin-top: 30px;
  text-align: right;
  border-top: 1px dashed #dcdfe6;
  padding-top: 15px;
}
.report-footer p { margin: 4px 0; font-size: 13px; }
.print-time { color: #909399; }
</style>