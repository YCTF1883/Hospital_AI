<template>
  <div class="page-container">
    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="header-section">
          <div class="title-group">
            <el-icon :size="20" color="#409EFF"><Notebook /></el-icon>
            <span class="header-title">医院运营周报管理</span>
          </div>
          <div class="header-ops">
            <el-input
                v-model="searchQuery"
                placeholder="搜索周报标题或作者..."
                prefix-icon="Search"
                clearable
                class="search-input"
            />
            <el-button v-if="role === 'ADMIN'" type="primary" icon="Plus" @click="handleAdd">
              撰写新周报
            </el-button>
          </div>
        </div>
      </template>

      <!-- 列表表格 -->
      <el-table
          :data="filteredReports"
          v-loading="loading"
          style="width: 100%"
          class="custom-table"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column label="周报标题" min-width="300">
          <template #default="scope">
            <div class="report-title-cell">
              <el-icon class="doc-icon"><Document /></el-icon>
              <span class="title-text">{{ scope.row.title }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="发布作者" width="150">
          <template #default="scope">
            <div class="author-cell">
              <el-avatar :size="24" class="author-avatar">{{ scope.row.author?.charAt(0) }}</el-avatar>
              <span>{{ scope.row.author }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" width="200">
          <template #default="scope">
            <div class="time-cell">
              <el-icon><Clock /></el-icon>
              <span>{{ scope.row.createTime }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="管理操作" width="180" v-if="role === 'ADMIN'" fixed="right" align="center">
          <template #default="scope">
            <div class="action-btns">
              <el-button type="primary" link icon="Edit" @click="editReport(scope.row)">编辑</el-button>
              <el-divider direction="vertical" />
              <el-button type="danger" link icon="Delete" @click="deleteReport(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="暂无历史周报数据" :image-size="100" />
        </template>
      </el-table>
    </el-card>

    <!-- 添加/编辑周报对话框 -->
    <el-dialog
        v-model="showAddForm"
        :title="isEdit ? '编辑周报内容' : '拟定本周工作报告'"
        width="750px"
        class="custom-dialog"
    >
      <el-form :model="reportForm" :rules="reportRules" ref="reportFormRef" label-position="top">
        <el-form-item label="报告标题" prop="title">
          <el-input
              v-model="reportForm.title"
              placeholder="例如：2026年第1周医疗质量监控总结"
              maxlength="100"
              show-word-limit
          />
        </el-form-item>
        <el-form-item label="详细内容" prop="content">
          <el-input
              v-model="reportForm.content"
              type="textarea"
              :rows="12"
              placeholder="请详细描述本周各科室运行情况、门诊量统计及重大事项..."
              show-word-limit
              maxlength="3000"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddForm = false">放弃并返回</el-button>
          <el-button type="primary" @click="submitReportForm" :loading="submitting" class="submit-btn">
            发布报告
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Notebook, Search, Plus, Document, Clock, Edit, Delete } from '@element-plus/icons-vue'

const reports = ref([])
const loading = ref(false)
const searchQuery = ref('')
const showAddForm = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const reportFormRef = ref(null)

const reportForm = ref({ id: null, title: '', content: '', author: '' })

const reportRules = {
  title: [{ required: true, message: '请拟定周报标题', trigger: 'blur' }, { min: 2, max: 100, message: '2-100个字符', trigger: 'blur' }],
  content: [{ required: true, message: '请输入详细工作内容', trigger: 'blur' }, { min: 10, message: '周报内容需详实，不少于10个字', trigger: 'blur' }]
}

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const role = userInfo.role

// 计算属性：前端模糊搜索
const filteredReports = computed(() => {
  if (!searchQuery.value) return reports.value
  const q = searchQuery.value.toLowerCase()
  return reports.value.filter(r =>
      r.title.toLowerCase().includes(q) || r.author.toLowerCase().includes(q)
  )
})

const getReports = async () => {
  loading.value = true
  try {
    // 模拟延迟加载
    setTimeout(() => {
      reports.value = [
        { id: 1, title: '2026年第一周医疗质量与安全工作总结', content: '本周医院各项工作运行平稳，门诊接待量稳步提升...', author: '张主任', createTime: '2026-01-04 10:30:00' },
        { id: 2, title: '一月份第二周科室人才发展与培训报告', content: '各科室积极落实继续教育措施，本周开展学术讲座3场...', author: '人力资源处', createTime: '2026-01-11 10:30:00' }
      ]
      loading.value = false
    }, 400)
  } catch (err) { loading.value = false }
}

const handleAdd = () => {
  resetForm()
  showAddForm.value = true
}

const editReport = (row) => {
  reportForm.value = { ...row }
  isEdit.value = true
  showAddForm.value = true
}

const deleteReport = async (id) => {
  try {
    await ElMessageBox.confirm('档案一旦删除将无法恢复，确定要永久移除此周报吗？', '重要档案提醒', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消'
    })
    reports.value = reports.value.filter(item => item.id !== id)
    ElMessage.success('周报已归档删除')
  } catch (err) {}
}

const submitReportForm = async () => {
  reportFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    setTimeout(() => {
      if (isEdit.value) {
        const index = reports.value.findIndex(item => item.id === reportForm.value.id)
        if (index !== -1) reports.value[index] = {...reportForm.value}
        ElMessage.success('周报资料已更新')
      } else {
        reports.value.unshift({
          ...reportForm.value,
          id: reports.value.length + 1,
          author: userInfo.realName || userInfo.username,
          createTime: new Date().toLocaleString().replace(/\//g, '-')
        })
        ElMessage.success('新周报发布成功')
      }
      showAddForm.value = false
      submitting.value = false
      resetForm()
    }, 600)
  })
}

const resetForm = () => {
  reportForm.value = { id: null, title: '', content: '', author: '' }
  isEdit.value = false
}

onMounted(getReports)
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
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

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

.search-input { width: 260px; }

/* 表格内样式 */
.report-title-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.doc-icon {
  font-size: 20px;
  color: #409EFF;
}
.title-text {
  font-weight: 600;
  color: #303133;
  cursor: pointer;
}
.title-text:hover {
  color: #409EFF;
}

.author-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
}
.author-avatar {
  background-color: #ecf5ff;
  color: #409EFF;
  font-weight: bold;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
  font-size: 13.5px;
}

.action-btns {
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 弹窗样式 */
.custom-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f2f5;
  padding-bottom: 15px;
  margin-right: 0;
}
.submit-btn {
  padding: 10px 24px;
  font-weight: 600;
}
</style>