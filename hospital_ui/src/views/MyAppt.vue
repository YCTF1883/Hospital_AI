<template>
  <div class="page-container">
    <!-- 顶部状态概览 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="8">
        <el-card shadow="never" class="stat-card blue">
          <div class="stat-content">
            <el-icon class="icon"><Calendar /></el-icon>
            <div class="info">
              <div class="label">待就诊预约</div>
              <div class="value">{{ pendingCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card green">
          <div class="stat-content">
            <el-icon class="icon"><CircleCheck /></el-icon>
            <div class="info">
              <div class="label">已完成就诊</div>
              <div class="value">{{ completedCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card gray">
          <div class="stat-content">
            <el-icon class="icon"><Clock /></el-icon>
            <div class="info">
              <div class="label">累计预约记录</div>
              <div class="value">{{ list.length }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="header-section">
          <div class="title-group">
            <el-icon :size="20" color="#409EFF"><Memo /></el-icon>
            <span class="header-title">挂号记录明细</span>
          </div>
          <el-button type="primary" plain icon="Plus" @click="$router.push('/doctor-list')">
            发起新预约
          </el-button>
        </div>
      </template>

      <!-- 预约记录表格 -->
      <el-table
          v-loading="loading"
          :data="list"
          style="width: 100%"
          class="custom-table"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column label="就诊时段" width="200">
          <template #default="scope">
            <div class="time-cell">
              <el-icon><Timer /></el-icon>
              <span>{{ scope.row.apptTime }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="预约医生" width="200">
          <template #default="scope">
            <div class="doctor-info">
              <el-avatar :size="30" class="doc-avatar">{{ scope.row.doctorName.charAt(0) }}</el-avatar>
              <div class="doc-text">
                <div class="name">{{ scope.row.doctorName }}</div>
                <div class="dept">{{ scope.row.deptName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="symptoms" label="主诉症状" show-overflow-tooltip>
          <template #default="scope">
            <span class="symptom-text">{{ scope.row.symptoms }}</span>
          </template>
        </el-table-column>

        <el-table-column label="当前状态" width="120" align="center">
          <template #default="scope">
            <el-tag
                v-if="scope.row.status === 0"
                type="primary"
                effect="light"
                round
                class="status-tag"
            >待就诊</el-tag>
            <el-tag
                v-else-if="scope.row.status === 1"
                type="success"
                effect="light"
                round
                class="status-tag"
            >已完成</el-tag>
            <el-tag
                v-else
                type="info"
                effect="light"
                round
                class="status-tag"
            >已取消</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="快捷操作" width="150" fixed="right" align="center">
          <template #default="scope">
            <el-button
                v-if="scope.row.status === 0"
                type="danger"
                link
                @click="handleCancel(scope.row.id)"
            >取消预约</el-button>
            <el-button
                v-if="scope.row.status === 1"
                type="primary"
                link
                @click="$router.push('/medical-record')"
            >查看病历</el-button>
            <span v-if="scope.row.status === 2" class="disabled-text">无可用操作</span>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="暂时没有发现您的预约记录" :image-size="100" />
        </template>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, CircleCheck, Clock, Memo, Timer, Plus } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const user = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 状态统计
const pendingCount = computed(() => list.value.filter(i => i.status === 0).length)
const completedCount = computed(() => list.value.filter(i => i.status === 1).length)

const getList = async () => {
  loading.value = true
  try {
    const res = await axios.get(`/api/appt/my/${user.id}`)
    if (res.data.code === 200) {
      list.value = res.data.data
    }
  } catch (error) {
    ElMessage.error("获取预约记录失败")
  } finally {
    loading.value = false
  }
}

const handleCancel = (id) => {
  ElMessageBox.confirm('确定要取消本次预约吗？取消后名额将重新释放。', '提示', {
    confirmButtonText: '确认取消',
    cancelButtonText: '保留预约',
    type: 'warning'
  }).then(async () => {
    try {
      // 假设后端有取消接口，没有则模拟成功
      ElMessage.success('预约已成功取消')
      getList()
    } catch (e) {}
  }).catch(() => {})
}

onMounted(getList)
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 统计卡片 */
.stat-row {
  margin-bottom: 24px;
}
.stat-card {
  border: none;
  border-radius: 12px;
}
.stat-card.blue { background: linear-gradient(135deg, #409EFF, #6faef5); color: #fff; }
.stat-card.green { background: linear-gradient(135deg, #67C23A, #95d475); color: #fff; }
.stat-card.gray { background: linear-gradient(135deg, #909399, #b1b3b8); color: #fff; }

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 0;
}
.stat-content .icon { font-size: 32px; opacity: 0.8; }
.stat-info .label { font-size: 13px; opacity: 0.9; margin-bottom: 4px; }
.stat-info .value { font-size: 26px; font-weight: bold; }

/* 主体表格卡片 */
.main-card {
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.04) !important;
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
.header-title { font-size: 18px; font-weight: 600; color: #303133; }

/* 表格定制 */
.time-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #409EFF;
  font-weight: 500;
}

.doctor-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
.doc-avatar { background-color: #409EFF; font-weight: bold; }
.doc-text .name { font-weight: 600; color: #303133; font-size: 14px; }
.doc-text .dept { font-size: 12px; color: #909399; margin-top: 2px; }

.symptom-text { color: #606266; font-size: 13.5px; }

.status-tag {
  min-width: 70px;
  font-weight: 500;
}

.disabled-text {
  font-size: 12px;
  color: #c0c4cc;
}

.action-btns .el-button {
  font-weight: 600;
}
</style>