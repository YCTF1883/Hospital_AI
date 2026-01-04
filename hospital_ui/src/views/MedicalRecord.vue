<template>
  <div class="page-container">
    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="header-section">
          <div class="title-group">
            <el-icon :size="22" color="#409EFF"><Document /></el-icon>
            <span class="header-title">我的健康档案库</span>
          </div>
          <div class="header-ops">
            <el-input
                v-model="searchQuery"
                placeholder="搜索诊断结果或医生..."
                prefix-icon="Search"
                clearable
                class="search-input"
            />
          </div>
        </div>
      </template>

      <!-- 顶部个人健康小报 -->
      <div class="health-summary">
        <div class="summary-item">
          <div class="label">累计诊疗次数</div>
          <div class="value">{{ records.length }} <span class="unit">次</span></div>
        </div>
        <el-divider direction="vertical" />
        <div class="summary-item">
          <div class="label">最近就诊时间</div>
          <div class="value">{{ latestVisit || '暂无记录' }}</div>
        </div>
        <el-divider direction="vertical" />
        <div class="summary-item">
          <div class="label">档案状态</div>
          <div class="value status-ok">已归档加密</div>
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
        <el-table-column label="就诊日期" width="180">
          <template #default="scope">
            <div class="date-cell">
              <el-icon><Calendar /></el-icon>
              <span>{{ formatDate(scope.row.createTime) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="主诊医生" width="150">
          <template #default="scope">
            <div class="doctor-cell">
              <el-avatar :size="24" class="doc-avatar">{{ scope.row.doctorName.charAt(0) }}</el-avatar>
              <span class="doc-name">{{ scope.row.doctorName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="初步诊断" min-width="200">
          <template #default="scope">
            <el-tag type="info" effect="plain" class="diag-tag">{{ scope.row.diagnosis }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="suggestion" label="医嘱建议摘要" show-overflow-tooltip>
          <template #default="scope">
            <span class="suggestion-text">{{ scope.row.suggestion }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="scope">
            <el-button type="primary" link icon="FolderOpened" @click="viewRecordDetail(scope.row)">
              详情
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="您还没有任何诊疗记录" />
        </template>
      </el-table>
    </el-card>

    <!-- 模拟电子病历单 (EMR) 弹窗 -->
    <el-dialog
        v-model="detailVisible"
        title="智慧医疗电子病历单"
        width="600px"
        class="emr-dialog"
    >
      <div class="emr-paper">
        <div class="emr-header">
          <h2>XX 智慧医院电子病历</h2>
          <div class="emr-meta">
            <span>姓名：{{ user.realName || user.username }}</span>
            <span>档案号：P-{{ user.id }}</span>
            <span>日期：{{ selectedRecord?.createTime }}</span>
          </div>
        </div>

        <div class="emr-section">
          <h4 class="section-title">【临床诊断】</h4>
          <p class="section-content diagnosis">{{ selectedRecord?.diagnosis }}</p>
        </div>

        <div class="emr-section">
          <h4 class="section-title">【医嘱与治疗方案】</h4>
          <p class="section-content">{{ selectedRecord?.suggestion }}</p>
        </div>

        <div class="emr-footer">
          <div class="footer-sign">
            <p>主诊医生：{{ selectedRecord?.doctorName }}</p>
            <div class="seal">已签署电子章</div>
          </div>
          <p class="disclaimer">* 本病历仅限本人查阅，复印件需加盖本院公章方可生效 *</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭窗口</el-button>
        <el-button type="primary" icon="Printer" plain @click="handlePrint">导出/打印</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Document, Search, Calendar, FolderOpened, Printer } from '@element-plus/icons-vue'

const records = ref([])
const loading = ref(false)
const searchQuery = ref('')
const detailVisible = ref(false)
const selectedRecord = ref(null)

const user = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 格式化日期显示
const formatDate = (dateStr) => dateStr.split(' ')[0]

// 最近一次就诊时间
const latestVisit = computed(() => {
  if (records.value.length === 0) return null
  return records.value[0].createTime
})

// 搜索过滤
const filteredRecords = computed(() => {
  if (!searchQuery.value) return records.value
  const q = searchQuery.value.toLowerCase()
  return records.value.filter(r =>
      r.doctorName.includes(q) ||
      r.diagnosis.toLowerCase().includes(q)
  )
})

const fetchRecords = async () => {
  loading.value = true
  try {
    const res = await axios.get(`/api/record/my/${user.id}`)
    if (res.data.code === 200) {
      records.value = res.data.data
    }
  } catch (error) {
    ElMessage.error("同步健康档案失败")
  } finally {
    loading.value = false
  }
}

const viewRecordDetail = (row) => {
  selectedRecord.value = row
  detailVisible.value = true
}

const handlePrint = () => {
  ElMessage.success("正在生成高清电子病历 PDF...")
}

onMounted(fetchRecords)
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.main-card {
  border: none;
  border-radius: 12px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title-group {
  display: flex;
  align-items: center;
  gap: 10px;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.search-input { width: 240px; }

/* 概览统计 */
.health-summary {
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: linear-gradient(to right, #ffffff, #f0f7ff);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid #e6f1fe;
}
.summary-item { text-align: center; }
.summary-item .label { font-size: 12px; color: #909399; margin-bottom: 6px; }
.summary-item .value { font-size: 18px; font-weight: bold; color: #303133; }
.summary-item .unit { font-size: 12px; font-weight: normal; margin-left: 2px; }
.status-ok { color: #67C23A; }

/* 表格定制 */
.date-cell, .doctor-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}
.doc-avatar { background-color: #409EFF; font-weight: bold; }
.diag-tag { border-radius: 4px; font-weight: 500; }
.suggestion-text { color: #606266; font-size: 13px; }

/* 电子病历单样式 */
.emr-dialog :deep(.el-dialog__body) { padding: 10px 20px 30px; }
.emr-paper {
  padding: 30px;
  border: 1px solid #eee;
  background-color: #fff;
  box-shadow: 0 0 10px rgba(0,0,0,0.02);
  position: relative;
}
.emr-header {
  text-align: center;
  border-bottom: 2px solid #333;
  padding-bottom: 15px;
  margin-bottom: 20px;
}
.emr-header h2 { margin: 0 0 10px; font-size: 22px; color: #000; letter-spacing: 2px; }
.emr-meta { display: flex; justify-content: space-between; font-size: 13px; color: #666; }

.emr-section { margin-bottom: 20px; }
.section-title { margin: 0 0 10px; font-size: 15px; color: #000; }
.section-content {
  margin: 0;
  padding: 0 10px;
  line-height: 1.8;
  color: #333;
  font-size: 14px;
  white-space: pre-wrap;
}
.diagnosis { font-weight: bold; font-size: 16px; color: #409EFF; }

.emr-footer {
  margin-top: 40px;
  border-top: 1px dashed #ccc;
  padding-top: 20px;
}
.footer-sign { display: flex; justify-content: space-between; align-items: flex-end; }
.seal {
  width: 100px;
  height: 40px;
  border: 2px solid #ff4d4f;
  color: #ff4d4f;
  text-align: center;
  line-height: 38px;
  font-weight: bold;
  border-radius: 4px;
  transform: rotate(-5deg);
  font-size: 12px;
  opacity: 0.8;
}
.disclaimer { font-size: 11px; color: #999; margin-top: 20px; text-align: center; }
</style>